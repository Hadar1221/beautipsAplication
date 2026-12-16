
package com.myapplication.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.myapplication.R;
import com.myapplication.firebase.FirestoreImageDAO;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.ImageUtils;
import com.myapplication.firebase.PostActionsDAO;

public class PostActivity extends AppCompatActivity {

    private ImageView ivFullPost;

    private TextView tvFullTitle;
    private TextView tvFullDescription;
    private TextView tvFullCategory;
    private TextView tvFullLikes;

    private Button btnLike;
    private Button btnSave;
    private Button btnSaveToFolder;

    private BottomNavigationView bottomNavigation;

    private FirestoreImageDAO firestoreImageDAO;
    private PostActionsDAO postActionsDAO;

    private String imageName;
    private String postId;

    private int likesCount;

    private boolean isLiked = false;
    private boolean isSaved = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_post);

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

        firestoreImageDAO = new FirestoreImageDAO();

        postActionsDAO = new PostActionsDAO();

        ivFullPost = findViewById(R.id.ivFullPost);

        tvFullTitle = findViewById(R.id.tvFullTitle);

        tvFullDescription =
                findViewById(R.id.tvFullDescription);

        tvFullCategory =
                findViewById(R.id.tvFullCategory);

        tvFullLikes = findViewById(R.id.tvFullLikes);

        btnLike = findViewById(R.id.btnLike);

        btnSave = findViewById(R.id.btnSave);

        btnSaveToFolder =
                findViewById(R.id.btnSaveToFolder);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // קבלת פרטי הפוסט

        Intent intent = getIntent();

        postId = intent.getStringExtra("postId");

        String title = intent.getStringExtra("title");

        String description =
                intent.getStringExtra("description");

        String category =
                intent.getStringExtra("category");

        imageName = intent.getStringExtra("imageUrl");

        tvFullTitle.setText(title);

        tvFullDescription.setText(description);

        tvFullCategory.setText(category);

        tvFullLikes.setText("טוען לייקים...");

        // עיצוב התמונה

        GradientDrawable background =
                new GradientDrawable();

        background.setColor(
                Color.parseColor("#F5C9DA"));

        background.setCornerRadius(
                20 * getResources()
                        .getDisplayMetrics().density);

        ivFullPost.setBackground(background);

        ivFullPost.setClipToOutline(true);

        loadPostImage();

        btnLike.setEnabled(false);

        btnSave.setEnabled(false);

        btnSaveToFolder.setEnabled(
                postId != null && !postId.isEmpty());

        loadActions();

        btnLike.setOnClickListener(view -> toggleLike());

        btnSave.setOnClickListener(view -> toggleSave());

        // שמירת הפוסט בתיקיית השראה

        btnSaveToFolder.setOnClickListener(view -> {

            openInspirationFolders();
        });

        findViewById(R.id.btnBack)
                .setOnClickListener(view -> finish());

        // תפריט תחתון

        bottomNavigation.setSelectedItemId(
                R.id.nav_shifts);

        bottomNavigation.setOnItemReselectedListener(
                item -> openMainPage(item.getItemId()));

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_add) {

                Intent addIntent = new Intent(
                        PostActivity.this,
                        ImageLabActivity.class);

                startActivity(addIntent);

                finish();

                return false;
            }

            openMainPage(id);

            return false;
        });
    }

    // טעינת תמונת הפוסט

    private void loadPostImage() {

        if (imageName == null || imageName.isEmpty()) {

            return;
        }

        firestoreImageDAO.readFromFirestore(

                imageName,

                new IFirestoreImageCallback<String>() {

                    @Override
                    public void onSuccess(String base64) {

                        Bitmap bitmap =
                                ImageUtils.convertBase64ToBitmap(
                                        base64);

                        if (bitmap != null) {

                            ivFullPost.setImageBitmap(bitmap);
                        }
                    }

                    @Override
                    public void onFailure(Exception error) {

                        Log.e("BEAUTIPS",
                                "Image loading failed", error);
                    }
                });
    }

    // טעינת מצב הלייק והמועדפים

    private void loadActions() {

        if (postId == null || postId.isEmpty()) {

            Toast.makeText(
                    this,
                    "לא נמצא מזהה לפוסט",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        postActionsDAO.isLiked(

                postId,

                new IFirestoreImageCallback<Boolean>() {

                    @Override
                    public void onSuccess(Boolean result) {

                        isLiked = result;

                        updateLikeButton();

                        loadLikesCount();
                    }

                    @Override
                    public void onFailure(Exception error) {

                        tvFullLikes.setText(
                                "לא ניתן לטעון לייקים");

                        showError(error);
                    }
                });

        postActionsDAO.isSaved(

                postId,

                new IFirestoreImageCallback<Boolean>() {

                    @Override
                    public void onSuccess(Boolean result) {

                        isSaved = result;

                        updateSaveButton();

                        btnSave.setEnabled(true);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        showError(error);
                    }
                });
    }

    // טעינת מספר הלייקים האמיתי

    private void loadLikesCount() {

        postActionsDAO.getLikesCount(

                postId,

                new IFirestoreImageCallback<Integer>() {

                    @Override
                    public void onSuccess(Integer count) {

                        likesCount = count;

                        tvFullLikes.setText(
                                (isLiked ? "♥ " : "♡ ")
                                        + likesCount);

                        btnLike.setEnabled(true);
                    }

                    @Override
                    public void onFailure(Exception error) {

                        tvFullLikes.setText(
                                "לא ניתן לטעון לייקים");

                        btnLike.setEnabled(true);

                        showError(error);
                    }
                });
    }

    // הוספה או ביטול לייק

    private void toggleLike() {

        boolean newValue = !isLiked;

        btnLike.setEnabled(false);

        postActionsDAO.setLiked(

                postId,

                newValue,

                new IFirestoreImageCallback<Void>() {

                    @Override
                    public void onSuccess(Void unused) {

                        isLiked = newValue;

                        updateLikeButton();

                        loadLikesCount();
                    }

                    @Override
                    public void onFailure(Exception error) {

                        btnLike.setEnabled(true);

                        showError(error);
                    }
                });
    }

    // שמירה או הסרה מהמועדפים

    private void toggleSave() {

        boolean newValue = !isSaved;

        btnSave.setEnabled(false);

        postActionsDAO.setSaved(

                postId,

                newValue,

                new IFirestoreImageCallback<Void>() {

                    @Override
                    public void onSuccess(Void unused) {

                        isSaved = newValue;

                        updateSaveButton();

                        btnSave.setEnabled(true);

                        Toast.makeText(
                                PostActivity.this,
                                isSaved
                                        ? "הפוסט נשמר במועדפים"
                                        : "הפוסט הוסר מהמועדפים",
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onFailure(Exception error) {

                        btnSave.setEnabled(true);

                        showError(error);
                    }
                });
    }

    // עיצוב כפתור הלייק

    private void updateLikeButton() {

        if (isLiked) {

            btnLike.setText("♥ אהבתי");

            btnLike.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#C75B87")));

            btnLike.setTextColor(Color.WHITE);

        } else {

            btnLike.setText("♡ אהבתי");

            btnLike.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#F5C9DA")));

            btnLike.setTextColor(
                    Color.parseColor("#873D61"));
        }
    }

    // עיצוב כפתור השמירה

    private void updateSaveButton() {

        if (isSaved) {

            btnSave.setText("✓ נשמר במועדפים");

            btnSave.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#C75B87")));

            btnSave.setTextColor(Color.WHITE);

        } else {

            btnSave.setText("שמירה למועדפים");

            btnSave.setBackgroundTintList(
                    ColorStateList.valueOf(
                            Color.parseColor("#F5C9DA")));

            btnSave.setTextColor(
                    Color.parseColor("#873D61"));
        }
    }

    // מעבר לתיקיות ההשראה עם מזהה הפוסט

    private void openInspirationFolders() {

        if (postId == null || postId.isEmpty()) {

            Toast.makeText(
                    this,
                    "לא נמצא מזהה לפוסט",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        Intent intent = new Intent(
                PostActivity.this,
                FoldersActivity.class);

        intent.putExtra("postIdToSave", postId);

        startActivity(intent);
    }

    // טיפול בשגיאות

    private void showError(Exception error) {

        Log.e("BEAUTIPS", "Action failed", error);

        Toast.makeText(
                this,
                "הפעולה נכשלה, נסי שוב",
                Toast.LENGTH_SHORT
        ).show();
    }

    // מעבר בין מסכים

    private void openMainPage(int pageId) {

        Intent intent = new Intent(
                PostActivity.this,
                MainActivity.class);

        intent.putExtra("selectedPage", pageId);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);

        finish();
    }
}
