
package com.myapplication.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.myapplication.R;
import com.myapplication.firebase.FirestoreDAO;
import com.myapplication.firebase.FirestoreImageDAO;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.ImageUtils;
import com.myapplication.adapters.PostAdapter;
import com.myapplication.viewmodels.PostsViewModel;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ImageView ivProfile;

    private Button btnLogout;

    private FirestoreDAO fsDAO;

    private FirebaseAuth mAuth;

    private FirestoreImageDAO firestoreImageDAO;

    private BottomNavigationView bottomNavigation;

    private RecyclerView rvPosts;

    private PostAdapter postAdapter;

    private PostsViewModel postsViewModel;

    private LinearLayout homeLayout;

    private LinearLayout categoriesLayout;

    private EditText etHomeSearch;

    private TextView tvEmptyPosts;

    private ArrayList<Post> allPosts = new ArrayList<>();

    private String selectedCategory = "הכל";

    private String searchText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // התאמה לסרגלי המערכת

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

        // חיבור ל-Firebase

        fsDAO = new FirestoreDAO();

        mAuth = FirebaseAuth.getInstance();

        firestoreImageDAO = new FirestoreImageDAO();

        if (mAuth.getCurrentUser() == null) {

            logout();

            return;
        }

        // חיבור רכיבי המסך

        ivProfile = findViewById(R.id.ivProfile);

        btnLogout = findViewById(R.id.btnLogout);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // הסתרת המסכים הישנים

        findViewById(R.id.formScroll)
                .setVisibility(View.GONE);

        findViewById(R.id.scrollContent)
                .setVisibility(View.GONE);

        findViewById(R.id.btnImages)
                .setVisibility(View.GONE);

        // הגדרת מסך הבית

        setupHomePage();

        // התנתקות

        btnLogout.setOnClickListener(view -> {

            logout();
        });

        // מעבר לפרופיל דרך תמונת המשתמשת

        ivProfile.setOnClickListener(view -> {

            showProfilePage();
        });

        // הגדרת התפריט התחתון

        setupBottomNavigation();

        // טעינת תמונת הפרופיל

        setProfilePicture();

        // בחירת המסך הראשוני

        int selectedPage = getIntent().getIntExtra(
                "selectedPage",
                R.id.nav_shifts);

        selectMainPage(selectedPage);
    }

    // הגדרת RecyclerView ו-MVVM

    private void setupHomePage() {

        homeLayout =
                findViewById(R.id.homeLayout);

        categoriesLayout =
                findViewById(R.id.categoriesLayout);

        etHomeSearch =
                findViewById(R.id.etHomeSearch);

        tvEmptyPosts =
                findViewById(R.id.tvEmptyPosts);

        rvPosts =
                findViewById(R.id.rvPosts);

        postAdapter =
                new PostAdapter(new ArrayList<>());

        rvPosts.setLayoutManager(

                new StaggeredGridLayoutManager(
                        2,
                        StaggeredGridLayoutManager.VERTICAL));

        rvPosts.setAdapter(postAdapter);

        postsViewModel =
                new ViewModelProvider(this)
                        .get(PostsViewModel.class);

        postsViewModel.getPosts().observe(

                this,

                new Observer<ArrayList<Post>>() {

                    @Override
                    public void onChanged(
                            ArrayList<Post> posts) {

                        if (posts != null) {

                            allPosts = posts;

                        } else {

                            allPosts = new ArrayList<>();
                        }

                        filterPosts();
                    }
                });

        createCategories();

        // חיפוש מהיר במסך הבית

        findViewById(R.id.btnHomeSearch)
                .setOnClickListener(view -> {

                    searchText =
                            etHomeSearch
                                    .getText()
                                    .toString()
                                    .trim();

                    filterPosts();
                });
    }

    // יצירת כפתורי הקטגוריות

    private void createCategories() {

        categoriesLayout.removeAllViews();

        String[] categories = {

                "הכל",
                "טיפוח",
                "אופנה",
                "אוכל",
                "עיצוב חדר",
                "טיולים",
                "איפור",
                "ציפורניים",
                "אחר"
        };

        for (String categoryName : categories) {

            Button button = new Button(this);

            button.setText(categoryName);

            button.setTextSize(14);

            button.setTextColor(
                    Color.parseColor("#873D61"));

            GradientDrawable background =
                    new GradientDrawable();

            if (categoryName.equals(selectedCategory)) {

                background.setColor(
                        Color.parseColor("#E5A0BA"));

            } else {

                background.setColor(
                        Color.parseColor("#F5C9DA"));
            }

            background.setCornerRadius(dp(25));

            button.setBackground(background);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            -2,
                            dp(45));

            params.setMargins(
                    dp(4),
                    dp(4),
                    dp(4),
                    dp(4));

            categoriesLayout.addView(button, params);

            button.setOnClickListener(view -> {

                selectedCategory = categoryName;

                createCategories();

                filterPosts();
            });
        }
    }

    // סינון וחיפוש פוסטים

    private void filterPosts() {

        ArrayList<Post> filteredPosts =
                new ArrayList<>();

        for (Post post : allPosts) {

            if (post == null) {

                continue;
            }

            boolean categoryMatches =
                    selectedCategory.equals("הכל")

                            || selectedCategory.equals(
                            post.getCategory());

            String postTitle = post.getTitle();

            String postDescription =
                    post.getDescription();

            String postCategory =
                    post.getCategory();

            if (postTitle == null) {

                postTitle = "";
            }

            if (postDescription == null) {

                postDescription = "";
            }

            if (postCategory == null) {

                postCategory = "";
            }

            boolean searchMatches =

                    searchText.isEmpty()

                            || postTitle.toLowerCase().contains(
                            searchText.toLowerCase())

                            || postDescription.toLowerCase().contains(
                            searchText.toLowerCase())

                            || postCategory.toLowerCase().contains(
                            searchText.toLowerCase());

            if (categoryMatches && searchMatches) {

                filteredPosts.add(post);
            }
        }

        postAdapter.setPosts(filteredPosts);

        if (filteredPosts.isEmpty()) {

            tvEmptyPosts.setText(
                    "לא נמצאו פוסטים");

            tvEmptyPosts.setVisibility(View.VISIBLE);

        } else {

            tvEmptyPosts.setVisibility(View.GONE);
        }
    }

    // טעינת תמונת הפרופיל

    private void setProfilePicture() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {

            return;
        }

        firestoreImageDAO.readUserFromFirestore(

                user.getUid(),

                new IFirestoreImageCallback<String>() {

                    @Override
                    public void onSuccess(String base64) {

                        Bitmap bitmap =
                                ImageUtils
                                        .convertBase64ToBitmap(base64);

                        if (bitmap != null) {

                            ivProfile.setImageBitmap(bitmap);
                        }
                    }

                    @Override
                    public void onFailure(Exception error) {

                        android.util.Log.e(
                                "BEAUTIPS",
                                "Profile image loading failed",
                                error);
                    }
                });
    }

    // הגדרת התפריט התחתון

    private void setupBottomNavigation() {

        bottomNavigation.setSelectedItemId(
                R.id.nav_shifts);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_shifts) {

                showPostsPage();

                return true;

            } else if (id == R.id.nav_update) {

                showSearchPage();

                return false;

            } else if (id == R.id.nav_add) {

                showAddPage();

                return false;

            } else if (id == R.id.nav_delete) {

                showMixStudioPage();

                return false;

            } else if (id == R.id.nav_salary) {

                showProfilePage();

                return false;
            }

            return false;
        });
    }

    // מסך הבית

    private void showPostsPage() {

        homeLayout.setVisibility(View.VISIBLE);

        postsViewModel.loadPosts();
    }

    // מעבר למסך החיפוש

    private void showSearchPage() {

        Intent intent = new Intent(
                MainActivity.this,
                SearchActivity.class);

        startActivity(intent);
    }

    // מעבר למסך יצירת פוסט

    private void showAddPage() {

        Intent intent = new Intent(
                MainActivity.this,
                ImageLabActivity.class);

        startActivity(intent);
    }

    // Mix Studio

    private void showMixStudioPage() {

        Toast.makeText(
                MainActivity.this,
                "Mix Studio יתווסף בהמשך",
                Toast.LENGTH_SHORT).show();
    }

    // מעבר למסך הפרופיל

    private void showProfilePage() {

        Intent intent = new Intent(
                MainActivity.this,
                ProfileActivity.class);

        startActivity(intent);
    }

    // התנתקות מהמשתמשת

    private void logout() {

        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(
                this,
                AuthActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);

        finish();
    }

    // המרת dp לפיקסלים

    private int dp(int value) {

        return (int) (

                value * getResources()
                        .getDisplayMetrics().density

                        + 0.5f);
    }

    // בחירת מסך דרך התפריט

    private void selectMainPage(int pageId) {

        if (pageId == R.id.nav_update) {

            showSearchPage();

        } else if (pageId == R.id.nav_add) {

            showAddPage();

        } else if (pageId == R.id.nav_delete) {

            showMixStudioPage();

        } else if (pageId == R.id.nav_salary) {

            showProfilePage();

        } else {

            bottomNavigation.setSelectedItemId(
                    R.id.nav_shifts);

            showPostsPage();
        }
    }

    // האזנה לשינויים ב-Firebase

    @Override
    protected void onStart() {

        super.onStart();

        if (fsDAO != null
                && mAuth != null
                && mAuth.getCurrentUser() != null) {

            fsDAO.listenToAllDocumentsChange();
        }
    }

    @Override
    protected void onStop() {

        super.onStop();

        if (fsDAO != null) {

            fsDAO.stopListening();
        }
    }

    // רענון הפיד לאחר חזרה למסך הבית

    @Override
    protected void onResume() {

        super.onResume();

        if (mAuth == null
                || mAuth.getCurrentUser() == null) {

            return;
        }

        if (postsViewModel != null) {

            showPostsPage();
        }
    }

    // מעבר בין מסכים דרך התפריט

    @Override
    protected void onNewIntent(Intent intent) {

        super.onNewIntent(intent);

        setIntent(intent);

        int selectedPage = intent.getIntExtra(
                "selectedPage",
                R.id.nav_shifts);

        selectMainPage(selectedPage);
    }
}
