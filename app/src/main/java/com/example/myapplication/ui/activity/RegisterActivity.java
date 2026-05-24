package com.example.myapplication.ui.activity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.myapplication.R;
import com.example.myapplication.model.request.RegisterRequest;
import com.example.myapplication.model.response.RegisterResponse;
import com.example.myapplication.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    private EditText name;
    private EditText email;
    private EditText password;
    private EditText confirmPassword;
    private TextView message;
    private EditText phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_page);

        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPassword = findViewById(R.id.confirmpassword);
        message = findViewById(R.id.message);
        phoneNumber = findViewById(R.id.phone_number);

        findViewById(R.id.registerbutton).setOnClickListener(v -> handleRegister());
    }

    private void handleRegister() {
        String userName = name.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPhone = phoneNumber.getText().toString().trim();
        String userPassword = password.getText().toString().trim();
        String userConfirmPassword = confirmPassword.getText().toString().trim();

        if (userName.isEmpty() || userEmail.isEmpty() || userPhone.isEmpty() || userPassword.isEmpty() || userConfirmPassword.isEmpty()) {
            message.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        if (!userPassword.equals(userConfirmPassword)) {
            message.setText("Mật khẩu không khớp!");
            return;
        }

        RetrofitClient.getAuthService().register(new RegisterRequest(userName, userEmail, userPhone, userPassword))
                .enqueue(new Callback<RegisterResponse>() {
                    @Override
                    public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            RegisterResponse regResponse = response.body();
                            if ("success".equalsIgnoreCase(regResponse.getStatus())) {
                                Toast.makeText(RegisterActivity.this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                message.setText(regResponse.getMessage());
                            }
                        } else {
                            message.setText("Email hoặc số điện thoại đã tồn tại!");
                        }
                    }

                    @Override
                    public void onFailure(Call<RegisterResponse> call, Throwable t) {
                        message.setText("Lỗi kết nối: " + t.getMessage());
                    }
                });
    }
}