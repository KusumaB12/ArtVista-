package com.artvista.ui.artworks;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.artvista.R;
import com.artvista.models.Artwork;
import com.artvista.network.ApiService;
import com.artvista.SharedPreferencesManager;
import com.artvista.network.RetrofitClient;
import com.artvista.ui.artist.UploadArtworkActivity;
import com.bumptech.glide.Glide;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ArtworkDetailActivity extends AppCompatActivity {

    private static final String TAG = "ArtworkDetail";
    private ImageView ivArtwork;
    private TextView tvTitle, tvDescription, tvPrice, tvCategory, tvArtistName;
    private Button btnAddToCart, btnLike, btnEditArtwork, btnDeleteArtwork;
    private LinearLayout layoutBuyerActions, layoutArtistActions;
    private String artworkId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artwork_detail);

        initializeViews();
        
        artworkId = getIntent().getStringExtra("artwork_id");
        if (artworkId != null) {
            loadArtworkDetails();
        }
    }

    private void initializeViews() {
        ivArtwork = findViewById(R.id.ivArtwork);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvPrice = findViewById(R.id.tvPrice);
        tvCategory = findViewById(R.id.tvCategory);
        tvArtistName = findViewById(R.id.tvArtistName);
        
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnLike = findViewById(R.id.btnLike);
        btnEditArtwork = findViewById(R.id.btnEditArtwork);
        btnDeleteArtwork = findViewById(R.id.btnDeleteArtwork);
        
        layoutBuyerActions = findViewById(R.id.layoutBuyerActions);
        layoutArtistActions = findViewById(R.id.layoutArtistActions);

        btnAddToCart.setOnClickListener(v -> addToCart());
        btnLike.setOnClickListener(v -> likeArtwork());
        btnEditArtwork.setOnClickListener(v -> editArtwork());
        btnDeleteArtwork.setOnClickListener(v -> deleteArtwork());
    }

    private void loadArtworkDetails() {
        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<Artwork>> call = apiService.getArtworkDetail(artworkId);

        call.enqueue(new Callback<ApiService.ApiResponse<Artwork>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<Artwork>> call, @NonNull Response<ApiService.ApiResponse<Artwork>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Artwork artwork = response.body().data;
                    if (artwork != null) {
                        displayArtworkDetails(artwork);
                        checkOwnership(artwork);
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<Artwork>> call, @NonNull Throwable t) {
                Toast.makeText(ArtworkDetailActivity.this, "Error loading artwork", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkOwnership(Artwork artwork) {
        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(this);
        String currentUserId = prefManager.getUserId();
        
        if (currentUserId != null && currentUserId.equals(artwork.getArtist_id())) {
            layoutArtistActions.setVisibility(View.VISIBLE);
            layoutBuyerActions.setVisibility(View.GONE);
        } else {
            layoutArtistActions.setVisibility(View.GONE);
            layoutBuyerActions.setVisibility(View.VISIBLE);
        }
    }

    private void displayArtworkDetails(Artwork artwork) {
        if (artwork == null) return;
        
        tvTitle.setText(artwork.getTitle());
        tvDescription.setText(artwork.getDescription());
        tvPrice.setText(String.format(Locale.US, "₹%.2f", artwork.getPrice()));
        String categoryText = "Category: " + artwork.getCategory();
        tvCategory.setText(categoryText);

        if (artwork.getArtist_info() != null) {
            String artistText = "By: " + artwork.getArtist_info().getName();
            tvArtistName.setText(artistText);
        }

        if (artwork.getImage_urls() != null && artwork.getImage_urls().length > 0) {
            String imageUrl = RetrofitClient.getSafeImageUrl(artwork.getImage_urls()[0]);
            
            Glide.with(this)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_error)
                    .into(ivArtwork);
        }
    }

    private void editArtwork() {
        Intent intent = new Intent(this, UploadArtworkActivity.class);
        intent.putExtra("artwork_id", artworkId);
        intent.putExtra("is_edit", true);
        startActivity(intent);
    }

    private void deleteArtwork() {
        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(this);
        String token = "Bearer " + prefManager.getToken();

        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<Void>> call = apiService.deleteArtwork(artworkId, token);

        call.enqueue(new Callback<ApiService.ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<Void>> call, @NonNull Response<ApiService.ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ArtworkDetailActivity.this, "Artwork deleted", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<Void>> call, @NonNull Throwable t) {
                Toast.makeText(ArtworkDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addToCart() {
        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(this);
        String token = prefManager.getToken();

        if (token == null) {
            Toast.makeText(this, "Please login to add to cart", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("artwork_id", artworkId);
        body.put("quantity", 1);

        btnAddToCart.setEnabled(false);
        ApiService apiService = RetrofitClient.getApiService();
        apiService.addToCart(body, "Bearer " + token).enqueue(new Callback<ApiService.ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<Void>> call, @NonNull Response<ApiService.ApiResponse<Void>> response) {
                btnAddToCart.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(ArtworkDetailActivity.this, "Added to cart!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ArtworkDetailActivity.this, "Failed to add to cart", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<Void>> call, @NonNull Throwable t) {
                btnAddToCart.setEnabled(true);
                Log.e(TAG, "Cart Add Error", t);
                Toast.makeText(ArtworkDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void likeArtwork() {
        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(this);
        String token = "Bearer " + prefManager.getToken();

        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<Artwork>> call = apiService.likeArtwork(artworkId, token);

        call.enqueue(new Callback<ApiService.ApiResponse<Artwork>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<Artwork>> call, @NonNull Response<ApiService.ApiResponse<Artwork>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ArtworkDetailActivity.this, "Liked!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<Artwork>> call, @NonNull Throwable t) {
                Toast.makeText(ArtworkDetailActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
