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
    private String password;
    private List<String> hiddenPostId = new ArrayList<>();
    private List<String> friendsEmails = new ArrayList<>();
    private List<String> hiddenSuggestionEmails = new ArrayList<>();
    private List<String> sentRequests = new ArrayList<>();
    private List<String> incomingRequests = new ArrayList<>();

    public UserInfo(int id, String name, String email, String phoneNumber, String password) {
        this.id = id;
        this.userName = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
    }

    public void UpdateUserInfo(String name, String avatarUrl, String address, String description) {
        this.userName = name;
        this.avatarUrl = avatarUrl;
        this.address = address;
        this.description = description;
    }
    
    public void sendRequest(String targetEmail) { if (!sentRequests.contains(targetEmail)) sentRequests.add(targetEmail); }
    public void receiveRequest(String senderEmail) { if (!incomingRequests.contains(senderEmail)) incomingRequests.add(senderEmail); }
    public void acceptFriend(String senderEmail) { incomingRequests.remove(senderEmail); friendsEmails.add(senderEmail); }
    public void declineRequest(String senderEmail) { incomingRequests.remove(senderEmail); }
    public boolean CheckHiddenPost(String postId) { return hiddenPostId.contains(postId); }
    public boolean isFriend(String email) { return friendsEmails.contains(email); }
    public void AddHiddenPost(String postId) { hiddenPostId.add(postId); }
}
