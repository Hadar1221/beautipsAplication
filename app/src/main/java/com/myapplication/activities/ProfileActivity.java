
package com.myapplication.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.myapplication.R;
import com.myapplication.adapters.PostAdapter;
import com.myapplication.firebase.ImageUtils;
import com.myapplication.viewmodels.ProfileViewModel;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivUserProfile;

    private TextView tvUserName;
    private TextView tvUserEmail;
    private TextView tvPostsCount;
    private TextView tvSavedCount;
    private TextView tvLikedCount;
    private TextView tvEmptyProfile;

    private Button btnMyPosts;
    private Button btnSavedPosts;
    private Button btnLikedPosts;
    private Button btnInspirationFolders;

    private RecyclerView rvProfilePosts;

    private PostAdapter postAdapter;

    private ProfileViewModel profileViewModel;

    private BottomNavigationView bottomNavigation;

    private ArrayList<Post> myPosts;

    private ArrayList<Post> savedPosts;

    private ArrayList<Post> likedPosts;

    private String selectedTab = "myPosts";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return WindowInsetsCompat.CONSUMED;
                });

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {

            logout();

            return;
        }

        ivUserProfile =
                findViewById(R.id.ivUserProfile);

        tvUserName =
                findViewById(R.id.tvUserName);

        tvUserEmail =
                findViewById(R.id.tvUserEmail);

        tvPostsCount =
                findViewById(R.id.tvPostsCount);

        tvSavedCount =
                findViewById(R.id.tvSavedCount);

        tvLikedCount =
                findViewById(R.id.tvLikedCount);

        tvEmptyProfile =
                findViewById(R.id.tvEmptyProfile);

        btnMyPosts =
                findViewById(R.id.btnMyPosts);

        btnSavedPosts =
                findViewById(R.id.btnSavedPosts);

        btnLikedPosts =
                findViewById(R.id.btnLikedPosts);

        btnInspirationFolders =
                findViewById(R.id.btnInspirationFolders);

        rvProfilePosts =
                findViewById(R.id.rvProfilePosts);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        tvUserEmail.setText(user.getEmail());

        // עיצוב עגול לתמונת הפרופיל

        GradientDrawable background =
                new GradientDrawable();

        background.setShape(GradientDrawable.OVAL);

        background.setColor(
                Color.parseColor("#F5C9DA"));

        ivUserProfile.setBackground(background);

        ivUserProfile.setClipToOutline(true);

        // הגדרת RecyclerView

        postAdapter =
                new PostAdapter(new ArrayList<>());

        rvProfilePosts.setLayoutManager(

                new StaggeredGridLayoutManager(
                        2,
                        StaggeredGridLayoutManager.VERTICAL));

        rvProfilePosts.setAdapter(postAdapter);

        // הגדרת ViewModel

        profileViewModel =
                new ViewModelProvider(this)
                        .get(ProfileViewModel.class);

        observeProfile();

        // מעבר בין לשוניות

        btnMyPosts.setOnClickListener(view -> {

            selectedTab = "myPosts";

            showSelectedPosts();
        });

        btnSavedPosts.setOnClickListener(view -> {

            selectedTab = "savedPosts";

            showSelectedPosts();
        });

        btnLikedPosts.setOnClickListener(view -> {

            selectedTab = "likedPosts";

            showSelectedPosts();
        });

        // מעבר לתיקיות ההשראה

        btnInspirationFolders.setOnClickListener(view -> {

            openInspirationFolders();
        });

        // התנתקות

        findViewById(R.id.btnProfileLogout)
                .setOnClickListener(view -> logout());

        // תפריט תחתון

        bottomNavigation.setSelectedItemId(
                R.id.nav_salary);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_salary) {

                return true;
            }

            if (id == R.id.nav_add) {

                Intent intent = new Intent(
                        ProfileActivity.this,
                        ImageLabActivity.class);

                startActivity(intent);

                return false;
            }

            openMainPage(id);

            return false;
        });

        showSelectedPosts();
    }

    // קבלת הנתונים מה-ViewModel

    private void observeProfile() {

        profileViewModel.getUserDetails().observe(
                this,
                document -> {

                    if (document == null || !document.exists()) {

                        return;
                    }

                    String firstName =
                            document.getString("firstName");

                    String lastName =
                            document.getString("lastName");

                    if (firstName == null) {

                        firstName = "";
                    }

                    if (lastName == null) {

                        lastName = "";
                    }

                    String fullName =
                            (firstName + " " + lastName).trim();

                    if (!fullName.isEmpty()) {

                        tvUserName.setText(fullName);
                    }

                    String base64 =
                            document.getString("profileImage");

                    if (base64 != null && !base64.isEmpty()) {

                        Bitmap bitmap =
                                ImageUtils.convertBase64ToBitmap(
                                        base64);

                        if (bitmap != null) {

                            ivUserProfile.setImageBitmap(bitmap);
                        }
                    }
                });

        profileViewModel.getMyPosts().observe(
                this,
                posts -> {

                    myPosts = posts;

                    tvPostsCount.setText(
                            posts.size() + "\nפוסטים");

                    showSelectedPosts();
                });

        profileViewModel.getSavedPosts().observe(
                this,
                posts -> {

                    savedPosts = posts;

                    tvSavedCount.setText(
                            posts.size() + "\nמועדפים");

                    showSelectedPosts();
                });

        profileViewModel.getLikedPosts().observe(
                this,
                posts -> {

                    likedPosts = posts;

                    tvLikedCount.setText(
                            posts.size() + "\nאהבתי");

                    showSelectedPosts();
                });

        profileViewModel.getErrorMessage().observe(
                this,
                message -> {

                    Toast.makeText(
                            ProfileActivity.this,
                            message,
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    // הצגת הפוסטים לפי הלשונית שנבחרה

    private void showSelectedPosts() {

        ArrayList<Post> selectedPosts;

        String emptyMessage;

        if (selectedTab.equals("savedPosts")) {

            selectedPosts = savedPosts;

            emptyMessage = "עדיין לא שמרת פוסטים";

        } else if (selectedTab.equals("likedPosts")) {

            selectedPosts = likedPosts;

            emptyMessage = "עדיין לא סימנת לייקים";

        } else {

            selectedPosts = myPosts;

            emptyMessage = "עדיין לא פרסמת פוסטים";
        }

        updateTabColors();

        if (selectedPosts == null) {

            postAdapter.setPosts(new ArrayList<>());

            tvEmptyProfile.setText("טוען פוסטים...");

            tvEmptyProfile.setVisibility(View.VISIBLE);

            return;
        }

        postAdapter.setPosts(selectedPosts);

        if (selectedPosts.isEmpty()) {

            tvEmptyProfile.setText(emptyMessage);

            tvEmptyProfile.setVisibility(View.VISIBLE);

        } else {

            tvEmptyProfile.setVisibility(View.GONE);
        }
    }

    // עיצוב הלשונית שנבחרה

    private void updateTabColors() {

        setButtonColor(
                btnMyPosts,
                selectedTab.equals("myPosts"));

        setButtonColor(
                btnSavedPosts,
                selectedTab.equals("savedPosts"));

        setButtonColor(
                btnLikedPosts,
                selectedTab.equals("likedPosts"));
    }

    private void setButtonColor(
            Button button,
            boolean selected) {

        if (selected) {

            button.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#C75B87")));

            button.setTextColor(Color.WHITE);

        } else {

            button.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#F5C9DA")));

            button.setTextColor(
                    Color.parseColor("#873D61"));
        }
    }

    // פתיחת תיקיות ההשראה

    private void openInspirationFolders() {

        Intent intent = new Intent(
                ProfileActivity.this,
                FoldersActivity.class);

        startActivity(intent);
    }

    // רענון הנתונים בחזרה לפרופיל

    @Override
    protected void onResume() {

        super.onResume();

        if (profileViewModel != null) {

            profileViewModel.loadProfile();
        }
    }

    // מעבר למסכים האחרים

    private void openMainPage(int pageId) {

        Intent intent = new Intent(
                ProfileActivity.this,
                MainActivity.class);

        intent.putExtra("selectedPage", pageId);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);

        finish();
    }

    // התנתקות

    private void logout() {

        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(
                ProfileActivity.this,
                AuthActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);

        finish();
    }
}
