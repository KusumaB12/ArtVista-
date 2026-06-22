package com.artvista.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.artvista.R;
import com.artvista.SharedPreferencesManager;
import com.artvista.models.User;
import com.artvista.network.ApiService;
import com.artvista.network.RetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone, etBio;
    private MaterialButton btnSaveProfile;
    private Toolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        initializeViews();
        setupToolbar();
        loadCurrentData();

        btnSaveProfile.setOnClickListener(v -> updateProfile());
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etBio = findViewById(R.id.etBio);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Edit Profile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void loadCurrentData() {
        // We can get initial data from intent or fetch fresh
        String name = getIntent().getStringExtra("name");
        String phone = getIntent().getStringExtra("phone");
        String bio = getIntent().getStringExtra("bio");

        etName.setText(name);
        etPhone.setText(phone);
        etBio.setText(bio);
    }

    private void updateProfile() {
        String name = Objects.requireNonNull(etName.getText()).toString().trim();
        String phone = Objects.requireNonNull(etPhone.getText()).toString().trim();
        String bio = Objects.requireNonNull(etBio.getText()).toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("name", name);
        body.put("phone", phone);
        body.put("bio", bio);

        String token = SharedPreferencesManager.getInstance(this).getToken();
        ApiService apiService = RetrofitClient.getApiService();

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("SAVING...");
        
        apiService.updateProfile(body, "Bearer " + token).enqueue(new Callback<ApiService.ApiResponse<User>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Response<ApiService.ApiResponse<User>> response) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("SAVE CHANGES");
                
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Toast.makeText(EditProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    String errorMsg = "Update failed";
                    if (response.body() != null && response.body().message != null) {
                        errorMsg = response.body().message;
                    } else if (response.errorBody() != null) {
                        try {
                            errorMsg = response.errorBody().string();
                        } catch (Exception ignored) {}
                    }
                    Toast.makeText(EditProfileActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Throwable t) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("SAVE CHANGES");
                Toast.makeText(EditProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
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
