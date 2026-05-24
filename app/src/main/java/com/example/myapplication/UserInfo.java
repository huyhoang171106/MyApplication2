package com.example.myapplication;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserInfo implements Serializable {
    private int id; 
    private String userName;
    private String email;
    private String phoneNumber;
    private String address;
    private String avatarUrl;
    private String description;
    private final List<String> hiddenPostId = new ArrayList<>();
    private final List<String> sentRequests = new ArrayList<>();

    public UserInfo(int id, String name, String email, String phoneNumber, String password) {
        this.id = id;
        this.userName = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public void UpdateUserInfo(String name, String avatarUrl, String address, String description) {
        this.userName = name;
        this.avatarUrl = avatarUrl;
        this.address = address;
        this.description = description;
    }

    public boolean CheckHiddenPost(String postId) {
        return hiddenPostId.contains(postId);
    }

    public void AddHiddenPost(String postId) {
        hiddenPostId.add(postId);
    }
}
