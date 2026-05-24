package com.example.myapplication.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.UserInfo;
import com.example.myapplication.UserManage;
import com.example.myapplication.UserRespone;

import java.util.List;

public class FriendSuggestionAdapter extends ArrayAdapter<UserRespone> {
    private final int resource;

    public FriendSuggestionAdapter(@NonNull Context context, int resource, @NonNull List<UserRespone> suggestions) {
        super(context, resource, suggestions);
        this.resource = resource;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(resource, parent, false);
        }

        UserRespone user = getItem(position);
        if (user != null) {
            ImageView ivAvatar = convertView.findViewById(R.id.iv_avatar);
            TextView tvName = convertView.findViewById(R.id.tv_name);
            TextView tvMutualFriends = convertView.findViewById(R.id.tv_mutual_friends);
            AppCompatButton btnAddFriend = convertView.findViewById(R.id.btn_add_friend);

            tvName.setText(user.getName());
            tvMutualFriends.setText("12 bạn chung");

            String avatarUrl = user.getAvatarUrl();
            if (avatarUrl != null && !avatarUrl.isEmpty()) {
                Glide.with(getContext()).load(avatarUrl).placeholder(R.mipmap.ic_launcher_round).into(ivAvatar);
            } else {
                ivAvatar.setImageResource(R.mipmap.ic_launcher_round);
            }

            if (UserManage.getCurrentUser() != null && UserManage.getCurrentUser().getSentRequests().contains(user.getEmail())) {
                btnAddFriend.setText("Đã gửi");
                btnAddFriend.setEnabled(false);
                btnAddFriend.setAlpha(0.6f);
            } else {
                btnAddFriend.setText("Kết bạn");
                btnAddFriend.setEnabled(true);
                btnAddFriend.setAlpha(1.0f);
            }

            btnAddFriend.setOnClickListener(v -> {
                UserInfo currentUser = UserManage.getCurrentUser();
                if (currentUser != null) {
                    Toast.makeText(getContext(), "Đã gửi lời mời kết bạn đến " + user.getName(), Toast.LENGTH_SHORT).show();
                    btnAddFriend.setText("Đã gửi");
                    btnAddFriend.setEnabled(false);
                    btnAddFriend.setAlpha(0.6f);
                }
            });

            convertView.findViewById(R.id.btn_remove_suggestion).setOnClickListener(v -> {
                remove(user);
                notifyDataSetChanged();
                Toast.makeText(getContext(), "Đã gỡ gợi ý", Toast.LENGTH_SHORT).show();
            });
        }
        return convertView;
    }
}
