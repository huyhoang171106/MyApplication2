package com.example.myapplication.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.UserInfo;
import com.example.myapplication.UserManage;
import com.example.myapplication.model.User;
import com.example.myapplication.model.request.UpdateProfileRequest;
import com.example.myapplication.model.response.RegisterResponse;
import com.example.myapplication.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserInfoActivity extends AppCompatActivity {
    private Button saveButton;
    private Button logoutButton;
    private EditText avartarUrl;
    private ImageView avatarImg;
    private EditText name;
    private EditText address;
    private EditText email;
    private EditText description;
    private TextView tiltename;
    private TextView phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.userinfo_page);

        saveButton = findViewById(R.id.savebutton);
        logoutButton = findViewById(R.id.logoutbutton);
        avartarUrl = findViewById(R.id.avatarurl);
        avatarImg = findViewById(R.id.avatarimg);
        name = findViewById(R.id.name);
        address = findViewById(R.id.address);
        description = findViewById(R.id.description);
        email = findViewById(R.id.email);
        tiltename = findViewById(R.id.tiltename);
        phoneNumber = findViewById(R.id.phone_number);

        findViewById(R.id.homebutton).setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> handleSave());
        logoutButton.setOnClickListener(v -> handleLogout());

        User user = (User) getIntent().getSerializableExtra("USER");
        if (user != null) {
            if (UserManage.getCurrentUser() != null && user.getId() == UserManage.getCurrentUser().getId()) {
                showCurrentUser();
            } else {
                showOtherUser(user);
            }
        }
    }

    private void loadAvatar() {
        String url = avartarUrl.getText().toString().trim();
        if (url.isEmpty()) {
            avatarImg.setVisibility(View.GONE);
        } else {
            avatarImg.setVisibility(View.VISIBLE);
            Glide.with(this).load(url).into(avatarImg);
        }
    }

    private void handleSave() {
        String newName = name.getText().toString().trim();
        String newAvatar = avartarUrl.getText().toString().trim();
        String newAddress = address.getText().toString().trim();
        String newDescription = description.getText().toString().trim();
        String newPhone = phoneNumber.getText().toString().trim();

        UserInfo currentUser = UserManage.getCurrentUser();
        if (currentUser == null) return;

        UpdateProfileRequest updateRequest = UpdateProfileRequest.builder()
                .name(newName)
                .avatarUrl(newAvatar)
                .address(newAddress)
                .description(newDescription)
                .phone(newPhone)
                .build();

        RetrofitClient.getAuthService().updateProfile(currentUser.getId(), updateRequest)
                .enqueue(new Callback<RegisterResponse>() {
                    @Override
                    public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            RegisterResponse updateResponse = response.body();
                            if ("success".equalsIgnoreCase(updateResponse.getStatus())) {
                                User apiUser = updateResponse.getUser();
                                currentUser.setUserName(apiUser.getName());
                                currentUser.setAvatarUrl(apiUser.getAvatarUrl());
                                currentUser.setAddress(apiUser.getAddress());
                                currentUser.setDescription(apiUser.getDescription());
                                currentUser.setPhoneNumber(apiUser.getPhone());
                                
                                loadAvatar();
                                tiltename.setText(apiUser.getName());
                                Toast.makeText(UserInfoActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(UserInfoActivity.this, "Lỗi: " + updateResponse.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(UserInfoActivity.this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RegisterResponse> call, Throwable t) {
                        Toast.makeText(UserInfoActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void handleLogout() {
        UserManage.setCurrentUser(null);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showCurrentUser() {
        UserInfo current = UserManage.getCurrentUser();
        if (current == null) return;

        name.setText(current.getUserName());
        address.setText(current.getAddress());
        description.setText(current.getDescription());
        avartarUrl.setText(current.getAvatarUrl());
        email.setText(current.getEmail());
        phoneNumber.setText(current.getPhoneNumber());
        tiltename.setText(current.getUserName());
        loadAvatar();

        saveButton.setVisibility(View.VISIBLE);
        logoutButton.setVisibility(View.VISIBLE);
    }

    private void showOtherUser(User otheruser) {
        if (otheruser != null) {
            name.setText(otheruser.getName());
            email.setText(otheruser.getEmail());
            phoneNumber.setText(otheruser.getPhone());
            address.setText(otheruser.getAddress());
            description.setText(otheruser.getDescription());
            avartarUrl.setText(otheruser.getAvatarUrl());
            tiltename.setText(otheruser.getName());

            name.setEnabled(false);
            address.setEnabled(false);
            description.setEnabled(false);
            avartarUrl.setEnabled(false);
            phoneNumber.setEnabled(false);
            saveButton.setVisibility(View.GONE);
            logoutButton.setVisibility(View.GONE);

            if (otheruser.getAvatarUrl() != null && !otheruser.getAvatarUrl().isEmpty()) {
                avatarImg.setVisibility(View.VISIBLE);
                Glide.with(this).load(otheruser.getAvatarUrl()).into(avatarImg);
            }
        }
    }
}
