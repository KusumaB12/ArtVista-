package com.artvista.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    
    // LIVE PRODUCTION URL (Render)
    private static final String BASE_URL = "https://artvista-urs2.onrender.com/";
    private static Retrofit retrofit;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS) // Increased timeout for free tier sleep
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static ApiService getApiService() {
        return getRetrofitInstance().create(ApiService.class);
    }

    /**
     * Advanced Helper for Image URLs.
     * Supports both Cloudinary URLs and local fallback paths.
     */
    public static String getSafeImageUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        
        // If it's already a cloud URL (Cloudinary), return as is
        if (url.startsWith("http")) {
            return url;
        }

        // Fix Windows-style slashes for local paths
        url = url.replace("\\", "/");

        // Prepend BASE_URL if the path is relative
        String baseUrlStrip = BASE_URL.endsWith("/") ? BASE_URL.substring(0, BASE_URL.length() - 1) : BASE_URL;
        String path = url.startsWith("/") ? url : "/" + url;
        return baseUrlStrip + path;
    }
}
