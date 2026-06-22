package com.artvista.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword, etConfirmPassword, etPhone;
    private RadioGroup rgUserType;
    private Button btnRegister;
    private TextView tvLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etPhone = findViewById(R.id.etPhone);
        rgUserType = findViewById(R.id.rgUserType);
        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> registerUser());
        tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        String phone = etPhone.getText().toString().trim();

        // Validate inputs locally first
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 8) {
            etPassword.setError("Password must be at least 8 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        int selectedId = rgUserType.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Please select user type", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRadioButton = findViewById(selectedId);
        Object tag = selectedRadioButton.getTag();
        String userType = tag != null ? tag.toString() : "buyer";

        // Make API call
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", name);
        requestBody.put("email", email);
        requestBody.put("password", password);
        requestBody.put("user_type", userType);
        if (!phone.isEmpty()) {
            requestBody.put("phone", phone);
        }

        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<User>> call = apiService.register(requestBody);

        call.enqueue(new Callback<ApiService.ApiResponse<User>>() {
            @Override
            public void onResponse(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Response<ApiService.ApiResponse<User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    User user = response.body().data;
                    if (user != null) {
                        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(RegisterActivity.this);
                        prefManager.saveToken(user.getToken());
                        prefManager.saveUserData(user.getUser_id(), user.getName(), user.getEmail(), user.getUser_type());

                        Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                        finish();
                    }
                } else {
                    String errorMessage = "Registration failed";
                    try {
                        if (response.errorBody() != null) {
                            String errorJson = response.errorBody().string();
                            ApiService.ApiResponse<?> errorResp = new Gson().fromJson(errorJson, ApiService.ApiResponse.class);
                            if (errorResp != null && errorResp.error != null && !errorResp.error.isEmpty()) {
                                errorMessage = errorResp.error.get(0);
                            } else if (errorResp != null && errorResp.message != null) {
                                errorMessage = errorResp.message;
                            }
                        }
                    } catch (Exception e) {
                        Log.e("RegisterActivity", "Error parsing error body", e);
                    }
                    Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiService.ApiResponse<User>> call, @NonNull Throwable t) {
                Toast.makeText(RegisterActivity.this, "Connection Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
