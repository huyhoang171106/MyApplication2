package com.example.myapplication.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.UserRespone;

import java.util.List;

public class FriendListAdapter extends ArrayAdapter<UserRespone> {
    private final int resource;

    public FriendListAdapter(@NonNull Context context, int resource, @NonNull List<UserRespone> objects) {
        super(context, resource, objects);
        this.resource = resource;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(resource, parent, false);
        }

        UserRespone friend = getItem(position);
        if (friend != null) {
            ImageView imgAvatar = convertView.findViewById(R.id.img_friend_avatar);
            TextView tvName = convertView.findViewById(R.id.tv_friend_name);
            TextView tvStatus = convertView.findViewById(R.id.tv_friend_status);

            tvName.setText(friend.getName());
            tvStatus.setText("Đang hoạt động");

            if (friend.getAvatarUrl() != null && !friend.getAvatarUrl().isEmpty()) {
                Glide.with(getContext()).load(friend.getAvatarUrl()).into(imgAvatar);
            } else {
                imgAvatar.setImageResource(R.mipmap.ic_launcher_round);
            }
        }
        return convertView;
    }
}
