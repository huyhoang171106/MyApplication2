package com.example.myapplication.model.response;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostListResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private List<CreatePostResponse.PostData> data;

    @SerializedName("count")
    private int count;
}
