package com.artvista.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

public class RetrofitClient {
    
    // FOR EMULATOR USE: "http://10.0.2.2:5000/"
    // FOR PHYSICAL DEVICE USE YOUR IP: e.g., "http://192.168.1.12:5000/"
    private static final String BASE_URL = "http://10.0.2.2:5000/";
    private static Retrofit retrofit;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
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
     * 1. Replaces Windows backslashes with URL forward slashes.
     * 2. Prepends BASE_URL if the path is relative.
     * 3. Fixes 'localhost' issues for emulators.
     */
    public static String getSafeImageUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        
        // Fix Windows-style slashes
        url = url.replace("\\", "/");

        // If it's a relative path (e.g. "uploads/artworks/1.jpg"), prepend BASE_URL
        if (!url.startsWith("http")) {
            String baseUrlStrip = BASE_URL.endsWith("/") ? BASE_URL.substring(0, BASE_URL.length() - 1) : BASE_URL;
            String path = url.startsWith("/") ? url : "/" + url;
            return baseUrlStrip + path;
        }

        // If it's an absolute URL but contains localhost, fix it for the emulator
        if (url.contains("localhost") || url.contains("127.0.0.1")) {
            String targetHost = "10.0.2.2"; // Standard emulator bridge
            return url.replace("localhost", targetHost).replace("127.0.0.1", targetHost);
        }

        return url;
    }
}
