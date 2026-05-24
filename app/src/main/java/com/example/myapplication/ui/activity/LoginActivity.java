package com.example.myapplication.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.myapplication.R;
import com.example.myapplication.UserInfo;
import com.example.myapplication.UserManage;
import com.example.myapplication.model.User;
import com.example.myapplication.model.request.LoginRequest;
import com.example.myapplication.model.response.LoginResponse;
import com.example.myapplication.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private EditText email;
    private EditText password;
    private TextView message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login_page);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        message = findViewById(R.id.message);

        findViewById(R.id.registerlink).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
        findViewById(R.id.loginbutton).setOnClickListener(v -> handleLogin());
    }

    private void handleLogin() {
        String userEmail = email.getText().toString().trim();
        String userPassword = password.getText().toString().trim();

        if (userEmail.isEmpty() || userPassword.isEmpty()) {
            message.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        RetrofitClient.getAuthService().login(new LoginRequest(userEmail, userPassword))
                .enqueue(new Callback<LoginResponse>() {
                    @Override
                    public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            LoginResponse loginResponse = response.body();
                            if ("success".equalsIgnoreCase(loginResponse.getStatus())) {
                                User apiUser = loginResponse.getUser();
                                UserInfo userInfo = new UserInfo(
                                        apiUser.getId(),
                                        apiUser.getName(),
                                        apiUser.getEmail(),
                                        apiUser.getPhone(),
                                        ""
                                );
                                userInfo.UpdateUserInfo(
                                        apiUser.getName(),
                                        apiUser.getAvatarUrl(),
                                        apiUser.getAddress(),
                                        apiUser.getDescription()
                                );
                                UserManage.setCurrentUser(userInfo);

                                Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                                startActivity(new Intent(LoginActivity.this, HomeActivity.class));
                                finish();
                            } else {
                                message.setText("Thất bại: " + loginResponse.getMessage());
                            }
                        } else {
                            message.setText("Sai tài khoản hoặc mật khẩu!");
                        }
                    }

                    @Override
                    public void onFailure(Call<LoginResponse> call, Throwable t) {
                        message.setText("Lỗi kết nối: " + t.getMessage());
                    }
                });
    }
}
