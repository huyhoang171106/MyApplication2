package com.example.myapplication.ui.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.R;
import com.example.myapplication.UserInfo;
import com.example.myapplication.UserManage;
import com.example.myapplication.UserPost;
import com.example.myapplication.model.User;
import com.example.myapplication.model.request.CreatePostRequest;
import com.example.myapplication.model.response.CreatePostResponse;
import com.example.myapplication.model.response.PostListResponse;
import com.example.myapplication.network.RetrofitClient;
import com.example.myapplication.ui.adapter.PostAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {
    private EditText postEdit;
    private PostAdapter adapter;
    private boolean sortDate = true;
    private boolean sortAuthor = true;
    private final List<UserPost> showPosts = new ArrayList<>();
    private final SimpleDateFormat apiDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_page);

        apiDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        setSupportActionBar(findViewById(R.id.toolbar));

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.homepage), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        postEdit = findViewById(R.id.postedit);
        ListView listPost = findViewById(R.id.listPost);

        findViewById(R.id.postbutton).setOnClickListener(v -> handleCreatePost());
        listPost.setOnItemClickListener((parent, view, position, id) -> changeUserPost(position));

        adapter = new PostAdapter(this, R.layout.post_layout, showPosts);
        listPost.setAdapter(adapter);
        registerForContextMenu(listPost);

        findViewById(R.id.addfriendbutton).setOnClickListener(v -> {
            startActivity(new Intent(this, FriendSuggestionActivity.class));
        });
        findViewById(R.id.listfriendbutton).setOnClickListener(v -> {
            startActivity(new Intent(this, YourFriendActivity.class));
        });

        setShowPost();
    }

    private void handleCreatePost() {
        String content = postEdit.getText().toString().trim();
        if (content.isEmpty()) {
            Toast.makeText(this, "Nội dung không được để trống!", Toast.LENGTH_SHORT).show();
            return;
        }

        UserInfo currentUserInfo = UserManage.getCurrentUser();
        if (currentUserInfo == null) return;

        CreatePostRequest request = new CreatePostRequest(currentUserInfo.getId(), content);
        RetrofitClient.getAuthService().createPost(request).enqueue(new Callback<CreatePostResponse>() {
            @Override
            public void onResponse(Call<CreatePostResponse> call, Response<CreatePostResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CreatePostResponse createPostResponse = response.body();
                    if ("success".equalsIgnoreCase(createPostResponse.getStatus())) {
                        CreatePostResponse.PostData data = createPostResponse.getData();
                        User author = data.getAuthor();
                        if (author == null) {
                            author = new User();
                            author.setId(currentUserInfo.getId());
                            author.setName(currentUserInfo.getUserName());
                            author.setEmail(currentUserInfo.getEmail());
                            author.setAvatarUrl(currentUserInfo.getAvatarUrl());
                        }

                        UserPost post = UserPost.builder()
                                .postId(String.valueOf(data.getId()))
                                .author(author)
                                .content(data.getContent())
                                .time(parseDate(data.getCreatedAt()))
                                .build();

                        showPosts.add(0, post);
                        postEdit.setText("");
                        adapter.notifyDataSetChanged();
                        Toast.makeText(HomeActivity.this, "Đăng bài thành công!", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<CreatePostResponse> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Lỗi kết nối!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return new Date();
        try {
            return apiDateFormat.parse(dateStr);
        } catch (Exception e) {
            try {
                SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
                isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
                return isoFormat.parse(dateStr);
            } catch (Exception e2) {
                return new Date();
            }
        }
    }

    private void changeCurrentUserInfo() {
        UserInfo currentUser = UserManage.getCurrentUser();
        if (currentUser == null) return;

        User user = new User();
        user.setId(currentUser.getId());
        user.setName(currentUser.getUserName());
        user.setEmail(currentUser.getEmail());
        user.setPhone(currentUser.getPhoneNumber());
        user.setAddress(currentUser.getAddress());
        user.setAvatarUrl(currentUser.getAvatarUrl());
        user.setDescription(currentUser.getDescription());

        Intent intent = new Intent(this, UserInfoActivity.class);
        intent.putExtra("USER", user);
        startActivity(intent);
    }

    private void changeUserPost(int position) {
        if (showPosts.get(position).getAuthor() == null) return;
        Intent intent = new Intent(this, UserInfoActivity.class);
        intent.putExtra("USER", showPosts.get(position).getAuthor());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.homescreen_option_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.profile_option_item) {
            changeCurrentUserInfo();
        } else if (id == R.id.sort_date_post_option_item) {
            Collections.sort(showPosts, (o1, o2) -> {
                if (o1.getTime() == null || o2.getTime() == null) return 0;
                return sortDate ? o1.getTime().compareTo(o2.getTime()) : o2.getTime().compareTo(o1.getTime());
            });
            adapter.notifyDataSetChanged();
            sortDate = !sortDate;
        } else if (id == R.id.sort_author_option_item) {
            Collections.sort(showPosts, (o1, o2) -> {
                String n1 = (o1.getAuthor() != null) ? o1.getAuthor().getName() : "";
                String n2 = (o2.getAuthor() != null) ? o2.getAuthor().getName() : "";
                return sortAuthor ? n1.compareTo(n2) : n2.compareTo(n1);
            });
            adapter.notifyDataSetChanged();
            sortAuthor = !sortAuthor;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onCreateContextMenu(android.view.ContextMenu menu, android.view.View v, android.view.ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.listPost)
            getMenuInflater().inflate(R.menu.homescreen_context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        int position = info.position;

        int id = item.getItemId();
        if (id == R.id.detail_context_item) {
            changeUserPost(position);
        } else if (id == R.id.hide_context_item) {
            if (UserManage.getCurrentUser() != null) {
                UserManage.getCurrentUser().AddHiddenPost(showPosts.get(position).getPostId());
                showPosts.remove(position);
                adapter.notifyDataSetChanged();
            }
        }
        return super.onContextItemSelected(item);
    }

    private void setShowPost() {
        RetrofitClient.getAuthService().getAllPosts().enqueue(new Callback<PostListResponse>() {
            @Override
            public void onResponse(Call<PostListResponse> call, Response<PostListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PostListResponse postListResponse = response.body();
                    if ("success".equalsIgnoreCase(postListResponse.getStatus())) {
                        List<CreatePostResponse.PostData> data = postListResponse.getData();
                        showPosts.clear();

                        for (CreatePostResponse.PostData postData : data) {
                            UserPost post = new UserPost();
                            post.setPostId(String.valueOf(postData.getId()));
                            post.setAuthor(postData.getAuthor());
                            post.setContent(postData.getContent());
                            post.setTime(parseDate(postData.getCreatedAt()));

                            if (UserManage.getCurrentUser() != null && !UserManage.getCurrentUser().CheckHiddenPost(post.getPostId())) {
                                showPosts.add(post);
                            }
                        }
                        Collections.sort(showPosts, (o1, o2) -> {
                            if (o1.getTime() == null || o2.getTime() == null) return 0;
                            return o2.getTime().compareTo(o1.getTime());
                        });
                        adapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onFailure(Call<PostListResponse> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Lỗi tải bài viết!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
