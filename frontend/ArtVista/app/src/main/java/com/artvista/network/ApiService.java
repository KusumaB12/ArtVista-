package com.artvista.network;

import com.artvista.models.User;
import com.artvista.models.Artwork;
import com.artvista.models.Order;
import com.artvista.models.CartItem;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.Map;
import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public interface ApiService {

    // ==================== Authentication Endpoints ====================
    
    @POST("/api/auth/register")
    Call<ApiResponse<User>> register(@Body Map<String, String> body);

    @POST("/api/auth/login")
    Call<ApiResponse<User>> login(@Body Map<String, String> body);

    @POST("/api/auth/verify-token")
    Call<ApiResponse<Map<String, Object>>> verifyToken(@Header("Authorization") String token);

    // ==================== Artwork Endpoints ====================
    
    @GET("/api/artworks")
    @Headers("Accept: application/json")
    Call<ApiResponse<ArtworksResponse>> getAllArtworks(
            @Query("page") int page,
            @Query("limit") int limit,
            @Query("category") String category,
            @Query("min_price") Double minPrice,
            @Query("max_price") Double maxPrice,
            @Query("search") String search
    );

    @GET("/api/artworks/{artwork_id}")
    Call<ApiResponse<Artwork>> getArtworkDetail(@Path("artwork_id") String artworkId);

    @POST("/api/artworks/{artwork_id}/like")
    Call<ApiResponse<Artwork>> likeArtwork(
            @Path("artwork_id") String artworkId,
            @Header("Authorization") String token
    );

    @Multipart
    @POST("/api/artworks")
    Call<ApiResponse<Artwork>> uploadArtwork(
            @Part("title") RequestBody title,
            @Part("description") RequestBody description,
            @Part("category") RequestBody category,
            @Part("price") RequestBody price,
            @Part("dimensions") RequestBody dimensions,
            @Part("medium") RequestBody medium,
            @Part MultipartBody.Part[] images,
            @Header("Authorization") String token
    );

    @DELETE("/api/artworks/{artwork_id}")
    Call<ApiResponse<Void>> deleteArtwork(
            @Path("artwork_id") String artworkId,
            @Header("Authorization") String token
    );

    // ==================== User Endpoints ====================
    
    @GET("/api/users/profile") 
    Call<ApiResponse<User>> getCurrentUserProfile(@Header("Authorization") String token);

    @Multipart
    @POST("/api/users/profile/image")
    Call<ApiResponse<User>> updateProfileImage(
            @Part MultipartBody.Part profile_image,
            @Header("Authorization") String token
    );

    @PUT("/api/users/profile")
    Call<ApiResponse<User>> updateProfile(
            @Body Map<String, String> body,
            @Header("Authorization") String token
    );

    // ==================== Cart Endpoints ====================
    
    @GET("/api/cart")
    Call<ApiResponse<CartResponse>> getCart(@Header("Authorization") String token);

    @POST("/api/cart/add")
    Call<ApiResponse<Void>> addToCart(@Body Map<String, Object> body, @Header("Authorization") String token);

    // ==================== Order Endpoints ====================
    
    @POST("/api/orders")
    Call<ApiResponse<Order>> createOrder(@Body Map<String, Object> body, @Header("Authorization") String token);

    @GET("/api/orders")
    Call<ApiResponse<List<Order>>> getMyOrders(@Header("Authorization") String token);

    // Response wrappers
    class ApiResponse<T> {
        public boolean success;
        public String message;
        public T data;
        public String token;
        public List<String> error;
    }

    class ArtworksResponse {
        public List<Artwork> artworks;
        public PaginationInfo pagination;
    }

    class CartResponse {
        public List<CartItem> items;
        public double total_price;
        public int total_items;
    }

    class PaginationInfo {
        public int page;
        public int limit;
        public int total_count;
        public int total_pages;
    }
}
