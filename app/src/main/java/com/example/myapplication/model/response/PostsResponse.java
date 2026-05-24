package com.example.myapplication.model.response;

import com.example.myapplication.model.Post;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostsResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private List<Post> data;

    @SerializedName("count")
    private int count;
}
