package com.example.myapplication;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRespone {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("avatar_url")
    private String avatarUrl;

    @SerializedName("address")
    private String address;

    @SerializedName("description")
    private String description;

    @SerializedName("created_at")
    private String createdAt;
}
