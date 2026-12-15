package com.myapplication.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.view.Gravity;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
;
import com.myapplication.R;
import com.myapplication.firebase.FirestoreDAO;
import com.myapplication.firebase.FirestoreImageDAO;
import com.myapplication.firebase.IFirestoreCallback;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.ImageUtils;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ImageView ivProfile;
    Button btnInsert, btnSelect, btnSelectAll, btnUpdate, btnDelete, btnLogout;

    EditText category, title, description, likes;
    TextView tvcontent;
    FirestoreDAO fsDAO;

    BottomNavigationView bottomNavigation;
    ScrollView scrollContent, formScroll;

    EditText etSearchCategory;
    Button btnSearch;

    LinearLayout searchLayout;
    TextView formTitle, formSubtitle;

    String selectedDeleteId = "";
    String selectedUpdateId = "";

    FirebaseAuth mAuth;

    FirestoreImageDAO firestoreImageDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button btnImages = findViewById(R.id.btnImages);

        btnImages.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, ImageLabActivity.class);
            startActivity(intent);
        });

        fsDAO = new FirestoreDAO();

        mAuth = FirebaseAuth.getInstance();

        firestoreImageDAO = new FirestoreImageDAO();

        ivProfile = findViewById(R.id.ivProfile);

        bottomNavigation = findViewById(R.id.bottomNavigation);
        scrollContent = findViewById(R.id.scrollContent);
        formScroll = findViewById(R.id.formScroll);

        searchLayout = findViewById(R.id.searchLayout);
        formTitle = findViewById(R.id.formTitle);
        formSubtitle = findViewById(R.id.formSubtitle);

        category = findViewById(R.id.date);
        title = findViewById(R.id.startHour);
        description = findViewById(R.id.finishHour);
        likes = findViewById(R.id.payment);

        btnInsert = findViewById(R.id.btnInsert);
        btnSelect = findViewById(R.id.btnSelect);
        btnSelectAll = findViewById(R.id.btnShowAll);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnLogout = findViewById(R.id.btnLogout);

        tvcontent = findViewById(R.id.tvcontent);

        etSearchCategory = findViewById(R.id.etSearchDate);
        btnSearch = findViewById(R.id.btnSearch);

        // הוספת פוסט
        btnInsert.setOnClickListener(view -> {

            String likesText = likes.getText().toString().trim();

            if (likesText.isEmpty()) {
                likes.setError("יש להזין לייקים");
                return;
            }

            fsDAO.addPost(
                    category.getText().toString(),
                    title.getText().toString(),
                    description.getText().toString(),
                    Integer.parseInt(likesText)
            );

            clearFields();

            bottomNavigation.setSelectedItemId(R.id.nav_shifts);
        });

        // בחירת פוסט
        btnSelect.setOnClickListener(view -> {

            fsDAO.readDocumentById(
                    category.getText().toString(),
                    new IFirestoreCallback() {
                        @Override
                        public void onDataReceived(ArrayList<Post> posts) {

                            if (!posts.isEmpty()) {
                                tvcontent.setText(posts.get(0).toString());
                            }
                        }
                    }
            );
        });

        // הצגת הפוסטים בכרטיסיות
        btnSelectAll.setOnClickListener(view -> {

            fsDAO.readAllDocuments(new IFirestoreCallback() {
                @Override
                public void onDataReceived(ArrayList<Post> posts) {

                    if (bottomNavigation.getSelectedItemId()
                            != R.id.nav_shifts) {
                        return;
                    }

                    showPostCards(posts);
                }
            });
        });

        // עדכון פוסט
        btnUpdate.setOnClickListener(view -> {

            if (selectedUpdateId.isEmpty()) {
                Toast.makeText(
                        MainActivity.this,
                        "יש לבחור פוסט לעדכון",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String likesText = likes.getText().toString().trim();

            if (likesText.isEmpty()) {
                likes.setError("יש להזין לייקים");
                return;
            }

            fsDAO.updateDocument(
                    selectedUpdateId,
                    title.getText().toString(),
                    description.getText().toString(),
                    Integer.parseInt(likesText)
            );

            clearFields();

            category.setEnabled(true);
            selectedUpdateId = "";

            Toast.makeText(
                    MainActivity.this,
                    "בקשת העדכון נשלחה",
                    Toast.LENGTH_SHORT
            ).show();

            showUpdatePage();
        });

        // חיפוש פוסט לעדכון או למחיקה
        btnSearch.setOnClickListener(view -> {

            String searchCategory = etSearchCategory.getText().toString().trim();

            if (searchCategory.isEmpty()) {
                etSearchCategory.setError("יש להזין קטגוריה");
                return;
            }

            selectedDeleteId = "";
            selectedUpdateId = "";

            final int searchPage =
                    bottomNavigation.getSelectedItemId();

            fsDAO.findPostsForDelete(searchCategory, query -> {

                if (bottomNavigation.getSelectedItemId() != searchPage) {
                    return;
                }

                ArrayList<DocumentSnapshot> documents =
                        new ArrayList<>(query.getDocuments());

                if (documents.isEmpty()) {
                    Toast.makeText(
                            MainActivity.this,
                            "לא נמצאו פוסטים בקטגוריה הזאת",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                String[] options = new String[documents.size()];

                for (int i = 0; i < documents.size(); i++) {

                    Post post =
                            documents.get(i).toObject(Post.class);

                    if (post != null) {
                        options[i] =
                                "קטגוריה: " + post.getCategory()
                                        + "\nכותרת: " + post.getTitle()
                                        + "\nתיאור: " + post.getDescription()
                                        + "\nלייקים: " + post.getLikes();
                    } else {
                        options[i] = "פוסט";
                    }
                }

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("בחרי פוסט")
                        .setItems(options, (dialog, which) -> {

                            DocumentSnapshot selectedDoc =
                                    documents.get(which);

                            Post selectedPost =
                                    selectedDoc.toObject(Post.class);

                            if (selectedPost == null) {
                                return;
                            }

                            if (bottomNavigation.getSelectedItemId()
                                    == R.id.nav_update) {

                                selectedUpdateId = selectedDoc.getId();

                                category.setText(selectedPost.getCategory());
                                title.setText(
                                        selectedPost.getTitle()
                                );
                                description.setText(
                                        selectedPost.getDescription()
                                );
                                likes.setText(
                                        String.valueOf(
                                                selectedPost.getLikes()
                                        )
                                );

                                category.setEnabled(false);

                                scrollContent.setVisibility(View.GONE);
                                formScroll.setVisibility(View.VISIBLE);

                                formTitle.setText("עדכון פוסט");
                                formSubtitle.setText(
                                        "ערכי את פרטי הפוסט שבחרת"
                                );

                                btnInsert.setVisibility(View.GONE);
                                btnUpdate.setVisibility(View.VISIBLE);
                                btnSelect.setVisibility(View.GONE);

                            } else if (bottomNavigation.getSelectedItemId()
                                    == R.id.nav_delete) {

                                selectedDeleteId = selectedDoc.getId();

                                Toast.makeText(
                                        MainActivity.this,
                                        "הפוסט נבחר. לחצי על מחיקת פוסט",
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .show();
            });
        });

        // מחיקת פוסט
        btnDelete.setOnClickListener(view -> {

            if (selectedDeleteId.isEmpty()) {
                Toast.makeText(
                        MainActivity.this,
                        "יש לחפש ולבחור פוסט קודם",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("מחיקת פוסט")
                    .setMessage("האם למחוק את הפוסט שבחרת?")
                    .setPositiveButton("מחקי", (dialog, which) -> {

                        fsDAO.deleteDocument(selectedDeleteId);

                        selectedDeleteId = "";
                        etSearchCategory.setText("");

                        Toast.makeText(
                                MainActivity.this,
                                "בקשת המחיקה נשלחה",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .setNegativeButton("ביטול", null)
                    .show();
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        // מעבר בין הלשוניות
        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_add) {
                showAddPage();
            }

            else if (id == R.id.nav_shifts) {
                showPostsPage();
            }

            else if (id == R.id.nav_update) {
                showUpdatePage();
            }

            else if (id == R.id.nav_delete) {
                showDeletePage();
            }

            else if (id == R.id.nav_salary) {
                showLikesPage();
            }

            return true;
        });

        if (mAuth.getCurrentUser() != null)
            setProfilePicture();

        bottomNavigation.setSelectedItemId(R.id.nav_add);
        showAddPage();
    }

    private void setProfilePicture() {

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null)
            return;

        firestoreImageDAO.readUserFromFirestore(
                user.getUid(),
                new IFirestoreImageCallback<String>() {

                    @Override
                    public void onSuccess(String base64) {

                        Bitmap bitmap =
                                ImageUtils.convertBase64ToBitmap(
                                        base64);

                        if (bitmap == null) {

                            Toast.makeText(MainActivity.this, "לא ניתן לפענח את התמונה", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        ivProfile.setImageBitmap(bitmap);

                        Toast.makeText(MainActivity.this, "התמונה נטענה מ-Firestore", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onFailure(Exception error) {

                        Toast.makeText(MainActivity.this, "קריאה נכשלה: "
                                + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void logout() {
        FirebaseAuth.getInstance().signOut();

        Intent intent = new Intent(this, AuthActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        Toast.makeText(this, "התנתקת בהצלחה",
                Toast.LENGTH_SHORT).show();
    }

    // הסתרת כל העמודים
    private void hideAllPages() {

        formScroll.setVisibility(View.GONE);
        scrollContent.setVisibility(View.GONE);

        searchLayout.setVisibility(View.GONE);
        tvcontent.setVisibility(View.GONE);

        findViewById(R.id.shiftListLayout)
                .setVisibility(View.GONE);

        btnSearch.setVisibility(View.GONE);
        btnDelete.setVisibility(View.GONE);
        btnSelectAll.setVisibility(View.GONE);

        btnInsert.setVisibility(View.GONE);
        btnUpdate.setVisibility(View.GONE);
        btnSelect.setVisibility(View.GONE);
    }

    // עמוד הוספה
    private void showAddPage() {

        hideAllPages();

        selectedUpdateId = "";
        selectedDeleteId = "";

        clearFields();
        category.setEnabled(true);

        formTitle.setText("הוספת פוסט");
        formSubtitle.setText("מלאי את פרטי הפוסט");

        formScroll.setVisibility(View.VISIBLE);
        btnInsert.setVisibility(View.VISIBLE);
    }

    // עמוד הפוסטים
    private void showPostsPage() {

        hideAllPages();

        scrollContent.setVisibility(View.VISIBLE);

        findViewById(R.id.shiftListLayout)
                .setVisibility(View.VISIBLE);

        btnSelectAll.setVisibility(View.VISIBLE);

        btnSelectAll.performClick();
    }

    // עמוד עדכון
    private void showUpdatePage() {

        hideAllPages();

        selectedUpdateId = "";
        selectedDeleteId = "";

        category.setEnabled(true);
        etSearchCategory.setText("");

        scrollContent.setVisibility(View.VISIBLE);
        searchLayout.setVisibility(View.VISIBLE);

        btnSearch.setVisibility(View.VISIBLE);
    }

    // עמוד מחיקה
    private void showDeletePage() {

        hideAllPages();

        selectedDeleteId = "";
        selectedUpdateId = "";

        etSearchCategory.setText("");

        scrollContent.setVisibility(View.VISIBLE);
        searchLayout.setVisibility(View.VISIBLE);

        btnSearch.setVisibility(View.VISIBLE);
        btnDelete.setVisibility(View.VISIBLE);
    }

    // עמוד לייקים - מעוצב
    private void showLikesPage() {

        hideAllPages();

        scrollContent.setVisibility(View.VISIBLE);

        findViewById(R.id.shiftListLayout)
                .setVisibility(View.VISIBLE);

        calculateLikes();
    }

    // ניקוי שדות
    private void clearFields() {

        category.setText("");
        title.setText("");
        description.setText("");
        likes.setText("");
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (fsDAO == null) {
            fsDAO = new FirestoreDAO();
        }

        fsDAO.listenToAllDocumentsChange();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (fsDAO != null) {
            fsDAO.stopListening();
        }
    }

    // הצגת פוסטים בכרטיסיות
    private void showPostCards(ArrayList<Post> posts) {

        LinearLayout postListLayout =
                findViewById(R.id.shiftListLayout);

        postListLayout.removeAllViews();

        tvcontent.setText("");
        tvcontent.setVisibility(View.GONE);

        if (posts.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("עדיין אין פוסטים 🩷");
            emptyText.setTextSize(18);
            emptyText.setTextColor(Color.parseColor("#B85483"));
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(20, 40, 20, 40);
            postListLayout.addView(emptyText);
            return;
        }

        int pink = Color.parseColor("#873D61");
        int lightPink = Color.parseColor("#A46D89");
        int accent = Color.parseColor("#B85483");

        for (Post post : posts) {

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);

            int padding = dp(18);
            card.setPadding(padding, padding, padding, padding);

            GradientDrawable cardBackground = new GradientDrawable();
            cardBackground.setColor(Color.WHITE);
            cardBackground.setCornerRadius(dp(20));

            card.setBackground(cardBackground);
            card.setElevation(dp(3));

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, dp(5), 0, dp(14));
            card.setLayoutParams(cardParams);

            TextView dateText = new TextView(this);
            dateText.setText("▦  " + post.getCategory());
            dateText.setTextSize(20);
            dateText.setTypeface(null, Typeface.BOLD);
            dateText.setTextColor(pink);
            dateText.setPadding(0, 0, 0, dp(14));

            card.addView(dateText);

            View divider = new View(this);
            divider.setBackgroundColor(
                    Color.parseColor("#FCE4EF")
            );

            card.addView(divider,
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            dp(1)
                    ));

            TextView hoursText = new TextView(this);
            hoursText.setText(
                    "כותרת: " + post.getTitle() + "\nתיאור: " + post.getDescription()
            );
            hoursText.setTextSize(16);
            hoursText.setTextColor(pink);
            hoursText.setLineSpacing(dp(5), 1);
            hoursText.setPadding(0, dp(14), 0, dp(12));

            card.addView(hoursText);

            TextView postLikesText = new TextView(this);
            postLikesText.setText(
                    "לייקים: "
                            + post.getLikes()
            );
            postLikesText.setTextSize(15);
            postLikesText.setTextColor(lightPink);
            postLikesText.setPadding(0, 0, 0, dp(14));

            card.addView(postLikesText);

            String likesText = String.valueOf(post.getLikes());

            LinearLayout likesBox = new LinearLayout(this);
            likesBox.setOrientation(LinearLayout.HORIZONTAL);
            likesBox.setGravity(Gravity.CENTER_VERTICAL);
            likesBox.setPadding(
                    dp(14), dp(13), dp(14), dp(13)
            );

            GradientDrawable likesBackground =
                    new GradientDrawable();

            likesBackground.setColor(
                    Color.parseColor("#FFF0F6")
            );
            likesBackground.setCornerRadius(dp(14));

            likesBox.setBackground(likesBackground);

            TextView likesLabel = new TextView(this);
            likesLabel.setText("לייקים לפוסט");
            likesLabel.setTextSize(15);
            likesLabel.setTextColor(accent);

            TextView likesValue = new TextView(this);
            likesValue.setText(likesText);
            likesValue.setTextSize(19);
            likesValue.setTypeface(null, Typeface.BOLD);
            likesValue.setTextColor(accent);
            likesValue.setGravity(Gravity.END);

            likesBox.addView(
                    likesLabel,
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    )
            );

            likesBox.addView(likesValue);

            card.addView(likesBox);

            postListLayout.addView(card);
        }
    }

    // המרת dp לפיקסלים
    private int dp(int value) {
        return (int) (
                value * getResources()
                        .getDisplayMetrics().density
                        + 0.5f
        );
    }

    // עיצוב סיכום הלייקים
    private void calculateLikes() {

        fsDAO.readAllDocuments(new IFirestoreCallback() {
            @Override
            public void onDataReceived(ArrayList<Post> posts) {

                if (bottomNavigation.getSelectedItemId()
                        != R.id.nav_salary) {
                    return;
                }

                LinearLayout likesLayout =
                        findViewById(R.id.shiftListLayout);

                likesLayout.removeAllViews();
                tvcontent.setVisibility(View.GONE);

                int pink = Color.parseColor("#873D61");
                int accent = Color.parseColor("#B85483");
                int muted = Color.parseColor("#A46D89");

                long totalLikes = 0;

                for (Post post : posts) {
                    totalLikes += post.getLikes();
                }

                // כותרת
                TextView title = new TextView(MainActivity.this);
                title.setText("סיכום הפוסטים והלייקים");
                title.setTextSize(23);
                title.setTypeface(null, Typeface.BOLD);
                title.setTextColor(pink);
                title.setPadding(0, dp(8), 0, dp(18));

                likesLayout.addView(title);

                // כרטיס סך הלייקים
                LinearLayout totalCard =
                        new LinearLayout(MainActivity.this);

                totalCard.setOrientation(LinearLayout.VERTICAL);
                totalCard.setPadding(
                        dp(22), dp(22), dp(22), dp(22)
                );

                GradientDrawable totalBackground =
                        new GradientDrawable();

                totalBackground.setColor(accent);
                totalBackground.setCornerRadius(dp(22));
                totalCard.setBackground(totalBackground);

                TextView totalLabel =
                        new TextView(MainActivity.this);

                totalLabel.setText("סך כל הלייקים");
                totalLabel.setTextSize(16);
                totalLabel.setTextColor(
                        Color.parseColor("#FFF0F6")
                );

                totalCard.addView(totalLabel);

                TextView totalValue =
                        new TextView(MainActivity.this);

                totalValue.setText(
                        String.format(
                                java.util.Locale.getDefault(),
                                "%,d",
                                totalLikes
                        )
                );

                totalValue.setTextSize(32);
                totalValue.setTypeface(null, Typeface.BOLD);
                totalValue.setTextColor(Color.WHITE);
                totalValue.setPadding(
                        0, dp(12), 0, dp(8)
                );

                totalCard.addView(totalValue);

                TextView totalInfo =
                        new TextView(MainActivity.this);

                totalInfo.setText(
                        posts.size() + " פוסטים בסך הכול"
                );
                totalInfo.setTextSize(14);
                totalInfo.setTextColor(
                        Color.parseColor("#FCE4EF")
                );

                totalCard.addView(totalInfo);

                LinearLayout.LayoutParams totalParams =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                totalParams.setMargins(0, 0, 0, dp(22));

                likesLayout.addView(totalCard, totalParams);

                // כותרת פירוט הפוסטים
                TextView detailsTitle =
                        new TextView(MainActivity.this);

                detailsTitle.setText("פירוט לפי פוסטים");
                detailsTitle.setTextSize(19);
                detailsTitle.setTypeface(null, Typeface.BOLD);
                detailsTitle.setTextColor(pink);
                detailsTitle.setPadding(0, 0, 0, dp(12));

                likesLayout.addView(detailsTitle);

                if (posts.isEmpty()) {

                    TextView empty =
                            new TextView(MainActivity.this);

                    empty.setText("עדיין אין פוסטים להצגת לייקים");
                    empty.setTextSize(16);
                    empty.setTextColor(muted);
                    empty.setPadding(
                            0, dp(12), 0, dp(12)
                    );

                    likesLayout.addView(empty);
                    return;
                }

                // כרטיסייה לכל פוסט
                for (int i = 0; i < posts.size(); i++) {

                    Post post = posts.get(i);
                    int likes = post.getLikes();

                    LinearLayout card =
                            new LinearLayout(MainActivity.this);

                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(
                            dp(18), dp(18), dp(18), dp(18)
                    );

                    GradientDrawable cardBackground =
                            new GradientDrawable();

                    cardBackground.setColor(Color.WHITE);
                    cardBackground.setCornerRadius(dp(20));

                    card.setBackground(cardBackground);
                    card.setElevation(dp(3));

                    LinearLayout.LayoutParams cardParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    cardParams.setMargins(
                            0, 0, 0, dp(14)
                    );

                    // קטגוריה ולייקים
                    LinearLayout topRow =
                            new LinearLayout(MainActivity.this);

                    topRow.setOrientation(
                            LinearLayout.HORIZONTAL
                    );
                    topRow.setGravity(Gravity.CENTER_VERTICAL);

                    TextView dateText =
                            new TextView(MainActivity.this);

                    dateText.setText("▦  " + post.getCategory());
                    dateText.setTextSize(17);
                    dateText.setTypeface(null, Typeface.BOLD);
                    dateText.setTextColor(pink);

                    topRow.addView(
                            dateText,
                            new LinearLayout.LayoutParams(
                                    0,
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    1
                            )
                    );

                    TextView postLikes =
                            new TextView(MainActivity.this);

                    postLikes.setText(
                            String.format(
                                    java.util.Locale.getDefault(),
                                    "%d",
                                    likes
                            )
                    );

                    postLikes.setTextSize(19);
                    postLikes.setTypeface(
                            null, Typeface.BOLD
                    );
                    postLikes.setTextColor(accent);

                    topRow.addView(postLikes);
                    card.addView(topRow);

                    // קו הפרדה
                    View divider = new View(MainActivity.this);

                    divider.setBackgroundColor(
                            Color.parseColor("#FCE4EF")
                    );

                    LinearLayout.LayoutParams dividerParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    dp(1)
                            );

                    dividerParams.setMargins(
                            0, dp(15), 0, dp(15)
                    );

                    card.addView(divider, dividerParams);

                    // כותרת הפוסט
                    TextView timeText =
                            new TextView(MainActivity.this);

                    timeText.setText(
                            "כותרת: " + post.getTitle()
                    );

                    timeText.setTextSize(15);
                    timeText.setTextColor(pink);
                    timeText.setPadding(
                            0, 0, 0, dp(9)
                    );

                    card.addView(timeText);

                    // תיאור הפוסט
                    TextView hoursText =
                            new TextView(MainActivity.this);

                    hoursText.setText("תיאור: " + post.getDescription());

                    hoursText.setTextSize(15);
                    hoursText.setTextColor(muted);
                    hoursText.setPadding(
                            0, 0, 0, dp(9)
                    );

                    card.addView(hoursText);

                    // לייקים
                    TextView likesText =
                            new TextView(MainActivity.this);

                    likesText.setText(
                            "לייקים: "
                                    + post.getLikes()
                    );

                    likesText.setTextSize(15);
                    likesText.setTextColor(muted);

                    card.addView(likesText);

                    likesLayout.addView(card, cardParams);
                }
            }
        });
    }
}