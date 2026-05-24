package com.example.myapplication.network;

import com.example.myapplication.model.request.CreatePostRequest;
import com.example.myapplication.model.request.LoginRequest;
import com.example.myapplication.model.request.RegisterRequest;
import com.example.myapplication.model.request.UpdateProfileRequest;
import com.example.myapplication.model.response.CreatePostResponse;
import com.example.myapplication.model.response.FriendListResponse;
import com.example.myapplication.model.response.LoginResponse;
import com.example.myapplication.model.response.PostListResponse;
import com.example.myapplication.model.response.RegisterResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface AuthApiService {
    @POST("/api/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("/api/register")
    Call<RegisterResponse> register(@Body RegisterRequest registerRequest);

    @PATCH("/api/users/{user_id}/profile")
    Call<RegisterResponse> updateProfile(@Path("user_id") int userId, @Body UpdateProfileRequest updateRequest);

    @POST("/api/posts")
    Call<CreatePostResponse> createPost(@Body CreatePostRequest createPostRequest);

    @GET("/api/posts")
    Call<PostListResponse> getAllPosts();

    @GET("/api/users/{user_id}/friends")
    Call<FriendListResponse> getFriends(@Path("user_id") int userId);
}
