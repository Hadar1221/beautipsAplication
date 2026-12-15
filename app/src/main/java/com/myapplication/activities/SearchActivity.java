
package com.myapplication.activities;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import com.myapplication.R;
import com.myapplication.adapters.PostAdapter;
import com.myapplication.viewmodels.SearchViewModel;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    private EditText etSearch;

    private ImageButton btnSearch;

    private Button btnClearHistory;

    private LinearLayout searchCategories;
    private LinearLayout searchHistory;
    private LinearLayout historyLayout;

    private TextView tvSearchResults;
    private TextView tvEmptySearch;

    private ProgressBar searchProgress;

    private RecyclerView rvSearchPosts;

    private BottomNavigationView bottomNavigation;

    private SearchViewModel searchViewModel;

    private PostAdapter postAdapter;

    private final String[] categories = {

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_search);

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

        // בדיקה שהמשתמשת מחוברת

        if (FirebaseAuth.getInstance()
                .getCurrentUser() == null) {

            Intent intent = new Intent(
                    this,
                    AuthActivity.class);

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

            finish();

            return;
        }

        // חיבור רכיבי התצוגה

        etSearch = findViewById(R.id.etSearch);

        btnSearch = findViewById(R.id.btnSearch);

        btnClearHistory =
                findViewById(R.id.btnClearHistory);

        searchCategories =
                findViewById(R.id.searchCategories);

        searchHistory =
                findViewById(R.id.searchHistory);

        historyLayout =
                findViewById(R.id.historyLayout);

        tvSearchResults =
                findViewById(R.id.tvSearchResults);

        tvEmptySearch =
                findViewById(R.id.tvEmptySearch);

        searchProgress =
                findViewById(R.id.searchProgress);

        rvSearchPosts =
                findViewById(R.id.rvSearchPosts);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // הגדרת RecyclerView

        postAdapter = new PostAdapter(
                new ArrayList<>());

        rvSearchPosts.setLayoutManager(

                new StaggeredGridLayoutManager(
                        2,
                        StaggeredGridLayoutManager.VERTICAL));

        rvSearchPosts.setAdapter(postAdapter);

        // יצירת ViewModel

        searchViewModel =
                new ViewModelProvider(this)
                        .get(SearchViewModel.class);

        etSearch.setText(
                searchViewModel.getSearchText());

        createCategories();

        observeData();

        // כפתור חיפוש

        btnSearch.setOnClickListener(view -> {

            performSearch();
        });

        // ניקוי היסטוריית החיפושים

        btnClearHistory.setOnClickListener(view -> {

            new androidx.appcompat.app.AlertDialog.Builder(this)

                    .setTitle("ניקוי היסטוריה")

                    .setMessage(
                            "האם למחוק את כל החיפושים האחרונים?")

                    .setPositiveButton("כן",
                            (dialog, which) -> {

                                searchViewModel
                                        .clearSearchHistory();
                            })

                    .setNegativeButton("ביטול", null)

                    .show();
        });

        setupBottomNavigation();
    }

    // האזנה לנתונים מה-ViewModel

    private void observeData() {

        searchViewModel.getSearchResults().observe(

                this,

                new Observer<ArrayList<Post>>() {

                    @Override
                    public void onChanged(
                            ArrayList<Post> posts) {

                        if (posts == null) {

                            posts = new ArrayList<>();
                        }

                        postAdapter.setPosts(posts);

                        updateResultsTitle();

                        updateEmptyMessage();
                    }
                });

        searchViewModel.getSearchHistory().observe(

                this,

                new Observer<ArrayList<String>>() {

                    @Override
                    public void onChanged(
                            ArrayList<String> history) {

                        displayHistory(history);
                    }
                });

        searchViewModel.getIsLoading().observe(

                this,

                new Observer<Boolean>() {

                    @Override
                    public void onChanged(Boolean loading) {

                        searchProgress.setVisibility(

                                Boolean.TRUE.equals(loading)

                                        ? View.VISIBLE
                                        : View.GONE);

                        updateEmptyMessage();
                    }
                });

        searchViewModel.getIsHistoryUpdating().observe(

                this,

                new Observer<Boolean>() {

                    @Override
                    public void onChanged(Boolean updating) {

                        boolean enabled =
                                !Boolean.TRUE.equals(updating);

                        btnClearHistory.setEnabled(enabled);

                        btnSearch.setEnabled(enabled);

                        for (int i = 0;
                             i < searchHistory.getChildCount();
                             i++) {

                            searchHistory.getChildAt(i)
                                    .setEnabled(enabled);
                        }
                    }
                });

        searchViewModel.getErrorMessage().observe(

                this,

                new Observer<String>() {

                    @Override
                    public void onChanged(String message) {

                        if (message != null
                                && !message.isEmpty()) {

                            Toast.makeText(
                                    SearchActivity.this,
                                    message,
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    // ביצוע חיפוש

    private void performSearch() {

        String text =
                etSearch.getText().toString().trim();

        searchViewModel.search(text);

        updateResultsTitle();
    }

    // יצירת כפתורי הקטגוריות

    private void createCategories() {

        searchCategories.removeAllViews();

        for (String category : categories) {

            TextView categoryButton =
                    new TextView(this);

            categoryButton.setText(category);

            categoryButton.setTextSize(15);

            categoryButton.setTextColor(
                    Color.parseColor("#873D61"));

            categoryButton.setPadding(
                    dp(18),
                    dp(10),
                    dp(18),
                    dp(10));

            GradientDrawable background =
                    new GradientDrawable();

            background.setCornerRadius(dp(25));

            if (category.equals(
                    searchViewModel.getSelectedCategory())) {

                background.setColor(
                        Color.parseColor("#E5A0BA"));

            } else {

                background.setColor(
                        Color.parseColor("#F5C9DA"));
            }

            categoryButton.setBackground(background);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(

                            LinearLayout.LayoutParams.WRAP_CONTENT,

                            LinearLayout.LayoutParams.WRAP_CONTENT);

            params.setMargins(
                    dp(4), 0, dp(4), 0);

            categoryButton.setLayoutParams(params);

            categoryButton.setOnClickListener(view -> {

                searchViewModel.selectCategory(category);

                createCategories();

                updateResultsTitle();
            });

            searchCategories.addView(categoryButton);
        }
    }

    // הצגת היסטוריית החיפושים

    private void displayHistory(
            ArrayList<String> history) {

        searchHistory.removeAllViews();

        if (history == null || history.isEmpty()) {

            historyLayout.setVisibility(View.GONE);

            return;
        }

        historyLayout.setVisibility(View.VISIBLE);

        for (String search : history) {

            TextView historyButton =
                    new TextView(this);

            historyButton.setText("↺ " + search);

            historyButton.setTextSize(14);

            historyButton.setTextColor(
                    Color.parseColor("#873D61"));

            historyButton.setPadding(
                    dp(15),
                    dp(10),
                    dp(15),
                    dp(10));

            GradientDrawable background =
                    new GradientDrawable();

            background.setColor(
                    Color.parseColor("#FFFFFF"));

            background.setCornerRadius(dp(25));

            historyButton.setBackground(background);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(

                            LinearLayout.LayoutParams.WRAP_CONTENT,

                            LinearLayout.LayoutParams.WRAP_CONTENT);

            params.setMargins(
                    dp(4), 0, dp(4), 0);

            historyButton.setLayoutParams(params);

            historyButton.setEnabled(

                    !Boolean.TRUE.equals(
                            searchViewModel
                                    .getIsHistoryUpdating()
                                    .getValue()));

            historyButton.setOnClickListener(view -> {

                etSearch.setText(search);

                performSearch();
            });

            searchHistory.addView(historyButton);
        }
    }

    // עדכון כותרת תוצאות החיפוש

    private void updateResultsTitle() {

        String query =
                searchViewModel.getSearchText();

        String category =
                searchViewModel.getSelectedCategory();

        if (!query.isEmpty()) {

            tvSearchResults.setText(
                    "תוצאות עבור: " + query);

        } else if (!category.equals("הכל")) {

            tvSearchResults.setText(category);

        } else {

            tvSearchResults.setText(
                    "גלי רעיונות חדשים");
        }
    }

    // הצגת הודעה כאשר אין תוצאות

    private void updateEmptyMessage() {

        boolean loading = Boolean.TRUE.equals(

                searchViewModel.getIsLoading().getValue());

        if (!loading && postAdapter.getItemCount() == 0) {

            tvEmptySearch.setVisibility(View.VISIBLE);

        } else {

            tvEmptySearch.setVisibility(View.GONE);
        }
    }

    // הגדרת התפריט התחתון

    private void setupBottomNavigation() {

        bottomNavigation.setSelectedItemId(
                R.id.nav_update);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_update) {

                return true;
            }

            if (id == R.id.nav_add) {

                Intent intent = new Intent(
                        SearchActivity.this,
                        ImageLabActivity.class);

                startActivity(intent);

                return false;
            }

            if (id == R.id.nav_salary) {

                Intent intent = new Intent(
                        SearchActivity.this,
                        ProfileActivity.class);

                startActivity(intent);

                finish();

                return false;
            }

            if (id == R.id.nav_delete) {

                Toast.makeText(
                        SearchActivity.this,
                        "Mix Studio יתווסף בהמשך",
                        Toast.LENGTH_SHORT).show();

                return false;
            }

            if (id == R.id.nav_shifts) {

                openMainPage();

                return false;
            }

            return false;
        });
    }

    // חזרה למסך הבית

    private void openMainPage() {

        Intent intent = new Intent(
                this,
                MainActivity.class);

        intent.putExtra(
                "selectedPage",
                R.id.nav_shifts);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);

        finish();
    }

    // המרת dp לפיקסלים

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density + 0.5f);
    }

    // רענון הנתונים בחזרה למסך

    @Override
    protected void onResume() {

        super.onResume();

        if (searchViewModel != null) {

            searchViewModel.loadPosts();

            searchViewModel.loadSearchHistory();
        }
    }
}
