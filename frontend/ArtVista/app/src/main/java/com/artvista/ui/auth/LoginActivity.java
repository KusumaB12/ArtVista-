package com.artvista.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.artvista.MainActivity;
import com.artvista.R;
import com.artvista.SharedPreferencesManager;
import com.artvista.models.User;
import com.artvista.network.ApiService;
import com.artvista.network.RetrofitClient;
import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister;
    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> loginUser());
        tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("email", email);
        requestBody.put("password", password);

        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<User>> call = apiService.login(requestBody);

        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        call.enqueue(new Callback<ApiService.ApiResponse<User>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Response<ApiService.ApiResponse<User>> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");

                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    User user = response.body().data;
                    if (user != null) {
                        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(LoginActivity.this);
                        prefManager.saveToken(user.getToken() != null ? user.getToken() : response.body().token);
                        prefManager.saveUserData(user.getUser_id(), user.getName(), user.getEmail(), user.getUser_type());

                        Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    }
                } else {
                    String errorMsg = "Login failed: Invalid credentials";
                    try {
                        if (response.errorBody() != null) {
                            String errorJson = response.errorBody().string();
                            Log.e(TAG, "Error Response: " + errorJson);
                            ApiService.ApiResponse<?> errorResp = new Gson().fromJson(errorJson, ApiService.ApiResponse.class);
                            if (errorResp != null && errorResp.message != null) {
                                errorMsg = errorResp.message;
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing error body", e);
                    }
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                Log.e(TAG, "Network Failure: " + t.getMessage(), t);
                Toast.makeText(LoginActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
