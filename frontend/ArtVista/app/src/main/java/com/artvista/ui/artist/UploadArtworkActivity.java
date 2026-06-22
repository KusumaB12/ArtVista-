package com.artvista.ui.artist;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.artvista.R;
import com.artvista.models.Artwork;
import com.artvista.network.ApiService;
import com.artvista.SharedPreferencesManager;
import com.artvista.network.RetrofitClient;
import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadArtworkActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etPrice, etDimensions, etMedium;
    private Spinner spCategory;
    private ImageView ivPreview;
    private Button btnSelectImage, btnUpload;
    private Uri selectedImageUri;
    private ProgressBar progressBar;

    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload_artwork);

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etDimensions = findViewById(R.id.etDimensions);
        etMedium = findViewById(R.id.etMedium);
        spCategory = findViewById(R.id.spCategory);
        ivPreview = findViewById(R.id.ivPreview);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnUpload = findViewById(R.id.btnUpload);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnSelectImage.setOnClickListener(v -> selectImage());
        btnUpload.setOnClickListener(v -> {
            Log.d("UploadArtwork", "Upload button clicked");
            uploadArtwork();
        });
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            ivPreview.setImageURI(selectedImageUri);
            Log.d("UploadArtwork", "Image selected: " + selectedImageUri.toString());
        }
    }

    private void uploadArtwork() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String dimensions = etDimensions.getText().toString().trim();
        String medium = etMedium.getText().toString().trim();

        // Basic Validation
        if (TextUtils.isEmpty(title)) { etTitle.setError("Title is required"); return; }
        if (TextUtils.isEmpty(description)) { etDescription.setError("Description is required"); return; }
        if (TextUtils.isEmpty(price)) { etPrice.setError("Price is required"); return; }
        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show();
            return;
        }

        File imageFile = getFileFromUri(selectedImageUri);
        if (imageFile == null) {
            Toast.makeText(this, "Failed to process image file", Toast.LENGTH_SHORT).show();
            return;
        }

        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);
        btnUpload.setEnabled(false);
        Toast.makeText(this, "Uploading...", Toast.LENGTH_SHORT).show();

        SharedPreferencesManager prefManager = SharedPreferencesManager.getInstance(this);
        String token = "Bearer " + prefManager.getToken();
        Log.d("UploadArtwork", "Using Token: " + token);

        // Create RequestBody for fields - Using OkHttp 4.x Java API (MediaType first)
        RequestBody titlePart = RequestBody.create(MediaType.parse("text/plain"), title);
        RequestBody descriptionPart = RequestBody.create(MediaType.parse("text/plain"), description);
        RequestBody categoryPart = RequestBody.create(MediaType.parse("text/plain"), category);
        RequestBody pricePart = RequestBody.create(MediaType.parse("text/plain"), price);
        RequestBody dimensionsPart = RequestBody.create(MediaType.parse("text/plain"), dimensions);
        RequestBody mediumPart = RequestBody.create(MediaType.parse("text/plain"), medium);

        // Create MultipartBody.Part for image
        RequestBody imageFileBody = RequestBody.create(MediaType.parse("image/*"), imageFile);
        MultipartBody.Part imagePart = MultipartBody.Part.createFormData("images", imageFile.getName(), imageFileBody);

        ApiService apiService = RetrofitClient.getApiService();
        Call<ApiService.ApiResponse<Artwork>> call = apiService.uploadArtwork(
                titlePart, descriptionPart, categoryPart, pricePart,
                dimensionsPart, mediumPart,
                new MultipartBody.Part[]{imagePart},
                token
        );

        call.enqueue(new Callback<ApiService.ApiResponse<Artwork>>() {
            @Override
            public void onResponse(Call<ApiService.ApiResponse<Artwork>> call, Response<ApiService.ApiResponse<Artwork>> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                btnUpload.setEnabled(true);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    Toast.makeText(UploadArtworkActivity.this, "Artwork uploaded successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    String errorMsg = "Upload failed";
                    try {
                        if (response.errorBody() != null) {
                            String errorJson = response.errorBody().string();
                            Log.e("UploadArtwork", "Error body: " + errorJson);
                            ApiService.ApiResponse errorResp = new Gson().fromJson(errorJson, ApiService.ApiResponse.class);
                            if (errorResp != null && errorResp.message != null) {
                                errorMsg = errorResp.message;
                            }
                        }
                    } catch (Exception e) {
                        Log.e("UploadArtwork", "Error parsing error", e);
                    }
                    Toast.makeText(UploadArtworkActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiService.ApiResponse<Artwork>> call, Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                btnUpload.setEnabled(true);
                Log.e("UploadArtwork", "Network Failure", t);
                Toast.makeText(UploadArtworkActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File getFileFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            File file = new File(getCacheDir(), "upload_" + System.currentTimeMillis() + ".jpg");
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
            Log.e("UploadArtwork", "Error getting file from URI", e);
            return null;
        }
    }
}
