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

public class FriendRequestAdapter extends ArrayAdapter<UserRespone> {
    private final int resource;
    private final OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onAccept(UserRespone user);
        void onDecline(UserRespone user);
    }

    public FriendRequestAdapter(@NonNull Context context, int resource, @NonNull List<UserRespone> objects, OnRequestActionListener listener) {
        super(context, resource, objects);
        this.resource = resource;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(resource, parent, false);
        }

        UserRespone user = getItem(position);
        if (user != null) {
            ImageView imgAvatar = convertView.findViewById(R.id.img_request_avatar);
            TextView tvName = convertView.findViewById(R.id.tv_request_name);
            TextView tvEmail = convertView.findViewById(R.id.tv_request_email);

            tvName.setText(user.getName());
            tvEmail.setText(user.getEmail());

            if (user.getAvatarUrl() != null && !user.getAvatarUrl().isEmpty()) {
                Glide.with(getContext()).load(user.getAvatarUrl()).into(imgAvatar);
            } else {
                imgAvatar.setImageResource(R.mipmap.ic_launcher_round);
            }

            convertView.findViewById(R.id.btn_accept).setOnClickListener(v -> {
                if (listener != null) listener.onAccept(user);
            });

            convertView.findViewById(R.id.btn_decline).setOnClickListener(v -> {
                if (listener != null) listener.onDecline(user);
            });
        }
        return convertView;
    }
}
