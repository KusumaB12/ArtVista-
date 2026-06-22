package com.artvista.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.artvista.R;
import com.artvista.SharedPreferencesManager;
import com.artvista.adapter.CartAdapter;
import com.artvista.models.CartItem;
import com.artvista.models.User;
import com.artvista.network.ApiService;
import com.artvista.network.RetrofitClient;
import com.artvista.ui.auth.LoginActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private static final int PICK_IMAGE_REQUEST = 101;
    private static final int EDIT_PROFILE_REQUEST = 102;
    private static final int CHECKOUT_REQUEST = 104;

    private ImageView ivProfileImage;
    private TextView tvName, tvUserType, tvEmail, tvPhone, tvBio, tvArtworksCount, tvOrdersCount;
    private Button btnEditProfile, btnLogout, btnCheckout;
    private FloatingActionButton fabEditImage;
    private LinearLayout layoutArtworks, layoutOrders, layoutCartList;
    private RecyclerView rvCartItems;
    private CartAdapter cartAdapter;
    private Toolbar toolbar;
    private User currentUser;
    private List<CartItem> currentCartItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();
        setupToolbar();
        setupCartRecyclerView();

        // Show local data as a placeholder
        displayLocalData();

        loadUserProfile();

        btnLogout.setOnClickListener(v -> logout());
        btnEditProfile.setOnClickListener(v -> {
            if (currentUser != null) {
                Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                intent.putExtra("name", currentUser.getName());
                intent.putExtra("phone", currentUser.getPhone());
                intent.putExtra("bio", currentUser.getBio());
                startActivityForResult(intent, EDIT_PROFILE_REQUEST);
            } else {
                Toast.makeText(this, "Profile still loading...", Toast.LENGTH_SHORT).show();
            }
        });
        fabEditImage.setOnClickListener(v -> selectImage());

        layoutArtworks.setOnClickListener(v -> {
            if (currentUser != null && "artist".equals(currentUser.getUser_type())) {
                Toast.makeText(this, "My Artworks feature coming soon", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "You need an artist account to see your artworks", Toast.LENGTH_SHORT).show();
            }
        });

        layoutOrders.setOnClickListener(v -> {
            Toast.makeText(this, "Order History coming soon", Toast.LENGTH_SHORT).show();
        });

        btnCheckout.setOnClickListener(v -> {
            if (currentCartItems == null || currentCartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            // Launch Checkout Activity for the bill summary
            Intent intent = new Intent(ProfileActivity.this, CheckoutActivity.class);
            startActivityForResult(intent, CHECKOUT_REQUEST);
        });
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        ivProfileImage = findViewById(R.id.ivProfileImage);
        tvName = findViewById(R.id.tvName);
        tvUserType = findViewById(R.id.tvUserType);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvBio = findViewById(R.id.tvBio);
        tvArtworksCount = findViewById(R.id.tvArtworksCount);
        tvOrdersCount = findViewById(R.id.tvOrdersCount);
        layoutArtworks = findViewById(R.id.layoutArtworks);
        layoutOrders = findViewById(R.id.layoutOrders);
        layoutCartList = findViewById(R.id.layoutCartList);
        rvCartItems = findViewById(R.id.rvCartItems);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);
        fabEditImage = findViewById(R.id.fabEditImage);
        btnCheckout = findViewById(R.id.btnCheckout);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Profile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupCartRecyclerView() {
        cartAdapter = new CartAdapter(this);
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        rvCartItems.setAdapter(cartAdapter);
    }

    private void displayLocalData() {
        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(this);
        tvName.setText(prefManager.getUserName());
        tvEmail.setText(prefManager.getUserEmail());
        tvUserType.setText(prefManager.getUserType());
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Profile Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            uploadProfileImage(imageUri);
        } else if (requestCode == EDIT_PROFILE_REQUEST && resultCode == RESULT_OK) {
            loadUserProfile();
        } else if (requestCode == CHECKOUT_REQUEST && resultCode == RESULT_OK) {
            // Order placed successfully from CheckoutActivity
            loadUserProfile();
        }
    }

    private void uploadProfileImage(Uri uri) {
        File file = getFileFromUri(uri);
        if (file == null) {
            Toast.makeText(this, "Failed to process image", Toast.LENGTH_SHORT).show();
            return;
        }

        String token = SharedPreferencesManager.getInstance(this).getToken();
        RequestBody requestFile = RequestBody.create(file, MediaType.parse("image/*"));
        MultipartBody.Part body = MultipartBody.Part.createFormData("profile_image", file.getName(), requestFile);

        Toast.makeText(this, "Updating profile picture...", Toast.LENGTH_SHORT).show();

        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<User>> call = apiService.updateProfileImage(body, "Bearer " + token);
        
        Log.d(TAG, "Uploading image to: " + call.request().url());

        call.enqueue(new Callback<ApiService.ApiResponse<User>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Response<ApiService.ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Toast.makeText(ProfileActivity.this, "Profile picture updated", Toast.LENGTH_SHORT).show();
                    displayUserData(response.body().data);
                } else {
                    handleApiError("Image upload", response);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Throwable t) {
                Log.e(TAG, "Image upload failure", t);
                Toast.makeText(ProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File getFileFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            File file = new File(getCacheDir(), "profile_" + System.currentTimeMillis() + ".jpg");
            OutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.flush();
            outputStream.close();
            inputStream.close();
            return file;
        } catch (Exception e) {
            Log.e(TAG, "Error getting file from URI", e);
            return null;
        }
    }

    private void loadUserProfile() {
        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(this);
        String token = prefManager.getToken();

        if (token == null || token.isEmpty()) {
            Log.e(TAG, "No token found, redirecting to login");
            logout();
            return;
        }

        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<User>> call = apiService.getCurrentUserProfile("Bearer " + token);

        call.enqueue(new Callback<ApiService.ApiResponse<User>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Response<ApiService.ApiResponse<User>> response) {
                if (response.code() == 401) {
                    Toast.makeText(ProfileActivity.this, "Session expired, please login again", Toast.LENGTH_LONG).show();
                    logout();
                    return;
                }

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().success) {
                        displayUserData(response.body().data);
                        if ("buyer".equals(response.body().data.getUser_type())) {
                            loadUserCart();
                        }
                    } else {
                        String error = response.body().message != null ? response.body().message : "Unknown error";
                        Toast.makeText(ProfileActivity.this, "Server message: " + error, Toast.LENGTH_LONG).show();
                    }
                } else {
                    handleApiError("Load profile", response);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Throwable t) {
                Log.e(TAG, "Network failure loading profile", t);
                Toast.makeText(ProfileActivity.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadUserCart() {
        String token = SharedPreferencesManager.getInstance(this).getToken();
        ApiService apiService = RetrofitClient.getApiService();
        
        apiService.getCart("Bearer " + token).enqueue(new Callback<ApiService.ApiResponse<ApiService.CartResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<ApiService.CartResponse>> call, @NonNull Response<ApiService.ApiResponse<ApiService.CartResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    ApiService.CartResponse cartData = response.body().data;
                    if (cartData != null && cartData.items != null && !cartData.items.isEmpty()) {
                        layoutCartList.setVisibility(View.VISIBLE);
                        currentCartItems = cartData.items;
                        cartAdapter.setCartItems(cartData.items);
                    } else {
                        layoutCartList.setVisibility(View.GONE);
                        currentCartItems = new ArrayList<>();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<ApiService.CartResponse>> call, @NonNull Throwable t) {
                Log.e(TAG, "Failed to load cart", t);
            }
        });
    }

    private void handleApiError(String action, Response<?> response) {
        int code = response.code();
        String errorMsg = action + " failed (Code: " + code + ")";
        String detailedError = "";
        
        try {
            if (response.errorBody() != null) {
                detailedError = response.errorBody().string();
                Log.e(TAG, "Error Body: " + detailedError);
                
                try {
                    ApiService.ApiResponse<?> errorResp = new Gson().fromJson(detailedError, ApiService.ApiResponse.class);
                    if (errorResp != null && errorResp.message != null) {
                        errorMsg = errorResp.message;
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to read error body", e);
        }

        Log.e(TAG, "API Error: " + errorMsg);
        Toast.makeText(ProfileActivity.this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
    }

    private void displayUserData(User user) {
        if (user == null) return;
        currentUser = user;

        tvName.setText(user.getName());
        tvUserType.setText(user.getUser_type());
        tvEmail.setText(user.getEmail());
        tvPhone.setText(user.getPhone() != null && !user.getPhone().isEmpty() ? user.getPhone() : "Not provided");
        tvBio.setText(user.getBio() != null && !user.getBio().isEmpty() ? user.getBio() : "Tell us something about yourself...");
        tvArtworksCount.setText(String.valueOf(user.getArtworks_count()));
        tvOrdersCount.setText(String.valueOf(user.getOrders_count()));

        if (user.getProfile_image() != null && !user.getProfile_image().isEmpty()) {
            String fullUrl = RetrofitClient.getSafeImageUrl(user.getProfile_image());
            Glide.with(this)
                    .load(fullUrl)
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .circleCrop()
                    .into(ivProfileImage);
        }
    }

    private void logout() {
        SharedPreferencesManager.getInstance(this).clearAll();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
