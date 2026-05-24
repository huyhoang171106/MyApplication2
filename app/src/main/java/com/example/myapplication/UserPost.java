package com.example.myapplication;

import com.example.myapplication.model.User;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPost {
    private String postId;
    private User author;
    private Date time;
    private String content;
    public String getEmail() {
        return author != null ? author.getEmail() : "";
    }
}
