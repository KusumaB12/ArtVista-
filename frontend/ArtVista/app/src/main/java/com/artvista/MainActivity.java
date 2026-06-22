package com.artvista;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.artvista.adapter.ArtworkAdapter;
import com.artvista.network.ApiService;
import com.artvista.network.RetrofitClient;
import com.artvista.ui.ProfileActivity;
import com.artvista.ui.artist.UploadArtworkActivity;
import com.artvista.ui.auth.LoginActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvArtworks;
    private ArtworkAdapter adapter;
    private ProgressBar progressBar;
    private FloatingActionButton fabUpload;
    private Toolbar toolbar;
    private BottomNavigationView bottomNavigation;
    private SharedPreferencesManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        prefManager = SharedPreferencesManager.getInstance(this);
        
        if (!prefManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupBottomNavigation();
        loadArtworks();

        // Show upload button only for artists
        if ("artist".equals(prefManager.getUserType())) {
            fabUpload.setVisibility(View.VISIBLE);
        } else {
            fabUpload.setVisibility(View.GONE);
        }

        fabUpload.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, UploadArtworkActivity.class)));
    }

    private void initializeViews() {
        rvArtworks = findViewById(R.id.rvArtworks);
        progressBar = findViewById(R.id.progressBar);
        fabUpload = findViewById(R.id.fabUpload);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottomNavigation);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_explore) {
                // Handle explore
                return true;
            } else if (id == R.id.nav_upload) {
                if ("artist".equals(prefManager.getUserType())) {
                    startActivity(new Intent(this, UploadArtworkActivity.class));
                } else {
                    Toast.makeText(this, "Only artists can upload artworks", Toast.LENGTH_SHORT).show();
                }
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            }
            return false;
        });
        
        // Set default selection
        bottomNavigation.setSelectedItemId(R.id.nav_home);
    }

    private void setupRecyclerView() {
        adapter = new ArtworkAdapter(this);
        rvArtworks.setLayoutManager(new GridLayoutManager(this, 2));
        rvArtworks.setAdapter(adapter);
    }

    private void loadArtworks() {
        progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getApiService();

        Call<ApiService.ApiResponse<ApiService.ArtworksResponse>> call =
                apiService.getAllArtworks(1, 20, null, null, null, null);

        call.enqueue(new Callback<ApiService.ApiResponse<ApiService.ArtworksResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<ApiService.ArtworksResponse>> call,
                                 @NonNull Response<ApiService.ApiResponse<ApiService.ArtworksResponse>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    if (response.body().data != null && response.body().data.artworks != null) {
                        adapter.setArtworks(response.body().data.artworks);
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load artworks", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<ApiService.ArtworksResponse>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        
        // Only show orders button for buyers
        MenuItem ordersItem = menu.findItem(R.id.action_orders);
        if (ordersItem != null) {
            ordersItem.setVisible("buyer".equals(prefManager.getUserType()));
        }
        
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_orders) {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_profile) {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        SharedPreferencesManager.getInstance(this).clearAll();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadArtworks();
    }
}
