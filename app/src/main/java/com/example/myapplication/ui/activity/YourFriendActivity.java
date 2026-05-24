package com.example.myapplication.ui.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.UserInfo;
import com.example.myapplication.UserManage;
import com.example.myapplication.UserRespone;
import com.example.myapplication.model.User;
import com.example.myapplication.model.response.FriendListResponse;
import com.example.myapplication.network.RetrofitClient;
import com.example.myapplication.ui.adapter.FriendListAdapter;
import com.example.myapplication.ui.adapter.FriendRequestAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class YourFriendActivity extends AppCompatActivity {
    private FriendRequestAdapter requestAdapter;
    private FriendListAdapter friendAdapter;
    private final List<UserRespone> incomingList = new ArrayList<>();
    private final List<UserRespone> friendsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.your_friend_page);

        View topbar = findViewById(R.id.top_bar_container);
        View mainContainer = findViewById(R.id.your_friend_container);
        ViewCompat.setOnApplyWindowInsetsListener(topbar, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), systemBars.top, v.getPaddingRight(), systemBars.bottom);
            mainContainer.setPadding(mainContainer.getPaddingLeft(), mainContainer.getPaddingTop(), mainContainer.getPaddingRight(), systemBars.bottom);
            return insets;
        });

        ListView lvIncomingRequests = findViewById(R.id.lv_incoming_requests);
        ListView lvFriendsList = findViewById(R.id.lv_friends_list);
        TextView tvTitle = findViewById(R.id.top_bar_title);
        tvTitle.setText("Bạn bè");

        findViewById(R.id.top_bar_back_btn).setOnClickListener(v -> finish());

        requestAdapter = new FriendRequestAdapter(this, R.layout.friend_request_item, incomingList, new FriendRequestAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(UserRespone user) {
                Toast.makeText(YourFriendActivity.this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDecline(UserRespone user) {
                Toast.makeText(YourFriendActivity.this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
            }
        });
        lvIncomingRequests.setAdapter(requestAdapter);

        friendAdapter = new FriendListAdapter(this, R.layout.friend_list_item, friendsList);
        lvFriendsList.setAdapter(friendAdapter);

        loadData();
    }

    private void loadData() {
        UserInfo currentUser = UserManage.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getAuthService().getFriends(currentUser.getId()).enqueue(new Callback<FriendListResponse>() {
            @Override
            public void onResponse(Call<FriendListResponse> call, Response<FriendListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    FriendListResponse friendListResponse = response.body();
                    if ("success".equalsIgnoreCase(friendListResponse.getStatus())) {
                        friendsList.clear();
                        if (friendListResponse.getFriends() != null) {
                            for (User user : friendListResponse.getFriends()) {
                                friendsList.add(UserRespone.builder()
                                        .id(user.getId())
                                        .name(user.getName())
                                        .email(user.getEmail())
                                        .phone(user.getPhone())
                                        .avatarUrl(user.getAvatarUrl())
                                        .address(user.getAddress())
                                        .description(user.getDescription())
                                        .createdAt(user.getCreatedAt())
                                        .build());
                            }
                        }
                        friendAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(YourFriendActivity.this, friendListResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(YourFriendActivity.this, "Không thể tải danh sách bạn bè", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<FriendListResponse> call, Throwable t) {
                Toast.makeText(YourFriendActivity.this, "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        incomingList.clear();
        requestAdapter.notifyDataSetChanged();
    }
}
