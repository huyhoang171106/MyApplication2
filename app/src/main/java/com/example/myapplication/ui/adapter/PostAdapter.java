package com.example.myapplication.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.UserPost;
import com.example.myapplication.model.User;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PostAdapter extends ArrayAdapter<UserPost> {
    private final int resource;

    public PostAdapter(@NonNull Context context, int resource, @NonNull List<UserPost> posts) {
        super(context, resource, posts);
        this.resource = resource;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(resource, parent, false);
        }

        UserPost post = getItem(position);
        if (post != null) {
            ImageView avatarImg = convertView.findViewById(R.id.avatarimg);
            TextView name = convertView.findViewById(R.id.name);
            TextView time = convertView.findViewById(R.id.time);
            TextView content = convertView.findViewById(R.id.content);

            User author = post.getAuthor();
            if (author != null) {
                name.setText(author.getName());
                String url = author.getAvatarUrl();
                if (url == null || url.isEmpty()) {
                    avatarImg.setImageResource(R.drawable.ic_launcher_background);
                } else {
                    Glide.with(getContext()).load(url).into(avatarImg);
                }
            } else {
                name.setText("Unknown");
                avatarImg.setImageResource(R.drawable.ic_launcher_background);
            }

            if (post.getTime() != null) {
                time.setText(new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(post.getTime()));
            }
            content.setText(post.getContent());
        }
        return convertView;
    }
}
