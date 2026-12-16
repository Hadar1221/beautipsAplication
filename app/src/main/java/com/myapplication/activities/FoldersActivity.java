
package com.myapplication.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

import com.myapplication.R;
import com.myapplication.adapters.FoldersAdapter;
import com.myapplication.adapters.PostAdapter;
import com.myapplication.viewmodels.FoldersViewModel;

import java.util.ArrayList;

public class FoldersActivity extends AppCompatActivity {

    private LinearLayout foldersLayout;

    private LinearLayout folderPostsLayout;

    private RecyclerView rvFolders;

    private RecyclerView rvFolderPosts;

    private TextView tvEmptyFolders;

    private TextView tvEmptyFolderPosts;

    private TextView tvSelectedFolderName;

    private Button btnAddFolder;

    private Button btnRenameFolder;

    private Button btnDeleteFolder;

    private Button btnRemovePost;

    private ProgressBar foldersProgress;

    private BottomNavigationView bottomNavigation;

    private FoldersAdapter foldersAdapter;

    private PostAdapter postAdapter;

    private FoldersViewModel foldersViewModel;

    private ArrayList<InspirationFolder> allFolders =
            new ArrayList<>();

    private ArrayList<Post> currentPosts =
            new ArrayList<>();

    private InspirationFolder selectedFolder;

    private String postIdToSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_folders);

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

        // קבלת מזהה פוסט לשמירה, אם נשלח

        postIdToSave =
                getIntent().getStringExtra("postIdToSave");

        // חיבור רכיבי המסך

        foldersLayout =
                findViewById(R.id.foldersLayout);

        folderPostsLayout =
                findViewById(R.id.folderPostsLayout);

        rvFolders =
                findViewById(R.id.rvFolders);

        rvFolderPosts =
                findViewById(R.id.rvFolderPosts);

        tvEmptyFolders =
                findViewById(R.id.tvEmptyFolders);

        tvEmptyFolderPosts =
                findViewById(R.id.tvEmptyFolderPosts);

        tvSelectedFolderName =
                findViewById(R.id.tvSelectedFolderName);

        btnAddFolder =
                findViewById(R.id.btnAddFolder);

        btnRenameFolder =
                findViewById(R.id.btnRenameFolder);

        btnDeleteFolder =
                findViewById(R.id.btnDeleteFolder);

        btnRemovePost =
                findViewById(R.id.btnRemovePost);

        foldersProgress =
                findViewById(R.id.foldersProgress);

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        // יצירת ViewModel

        foldersViewModel =
                new ViewModelProvider(this)
                        .get(FoldersViewModel.class);

        // הגדרת RecyclerView

        setupRecyclerViews();

        // האזנה לנתונים

        observeData();

        // יצירת תיקייה

        btnAddFolder.setOnClickListener(view -> {

            showAddFolderDialog();
        });

        // שינוי שם תיקייה

        btnRenameFolder.setOnClickListener(view -> {

            if (selectedFolder != null) {

                showRenameFolderDialog(selectedFolder);
            }
        });

        // מחיקת תיקייה

        btnDeleteFolder.setOnClickListener(view -> {

            if (selectedFolder != null) {

                showDeleteFolderDialog(selectedFolder);
            }
        });

        // הסרת פוסט מתיקייה

        btnRemovePost.setOnClickListener(view -> {

            showRemovePostDialog();
        });

        // כפתור חזרה

        findViewById(R.id.btnBack)
                .setOnClickListener(view -> {

                    goBack();
                });

        // תפריט תחתון

        setupBottomNavigation();

        if (isSavingPost()) {

            Toast.makeText(
                    this,
                    "בחרי תיקייה לשמירת הפוסט",
                    Toast.LENGTH_LONG).show();
        }
    }

    // הגדרת רשימות התיקיות והפוסטים

    private void setupRecyclerViews() {

        foldersAdapter = new FoldersAdapter(

                new ArrayList<>(),

                new FoldersAdapter.OnFolderClickListener() {

                    @Override
                    public void onFolderClick(
                            InspirationFolder folder) {

                        if (isBusy()) {

                            return;
                        }

                        if (isSavingPost()) {

                            showSavePostDialog(folder);

                        } else {

                            foldersViewModel.openFolder(folder);
                        }
                    }

                    @Override
                    public void onFolderOptionsClick(
                            InspirationFolder folder) {

                        if (!isBusy()) {

                            showFolderOptions(folder);
                        }
                    }
                });

        rvFolders.setLayoutManager(
                new GridLayoutManager(this, 2));

        rvFolders.setAdapter(foldersAdapter);

        // שימוש ב-PostAdapter הקיים

        postAdapter =
                new PostAdapter(new ArrayList<>());

        rvFolderPosts.setLayoutManager(

                new StaggeredGridLayoutManager(
                        2,
                        StaggeredGridLayoutManager.VERTICAL));

        rvFolderPosts.setAdapter(postAdapter);
    }

    // האזנה ל-LiveData

    private void observeData() {

        // רשימת התיקיות

        foldersViewModel.getFolders().observe(

                this,

                new Observer<ArrayList<InspirationFolder>>() {

                    @Override
                    public void onChanged(
                            ArrayList<InspirationFolder> folders) {

                        if (folders != null) {

                            allFolders = folders;

                        } else {

                            allFolders = new ArrayList<>();
                        }

                        foldersAdapter.setFolders(allFolders);

                        updateEmptyMessages();
                    }
                });

        // התיקייה שנבחרה

        foldersViewModel.getSelectedFolder().observe(

                this,

                new Observer<InspirationFolder>() {

                    @Override
                    public void onChanged(
                            InspirationFolder folder) {

                        selectedFolder = folder;

                        if (folder == null) {

                            showFoldersPage();

                        } else {

                            showFolderPostsPage(folder);
                        }

                        updateButtons();
                    }
                });

        // הפוסטים בתוך התיקייה

        foldersViewModel.getFolderPosts().observe(

                this,

                new Observer<ArrayList<Post>>() {

                    @Override
                    public void onChanged(
                            ArrayList<Post> posts) {

                        if (posts != null) {

                            currentPosts = posts;

                        } else {

                            currentPosts = new ArrayList<>();
                        }

                        postAdapter.setPosts(currentPosts);

                        updateEmptyMessages();

                        updateButtons();
                    }
                });

        // מצב טעינה

        foldersViewModel.getIsLoading().observe(

                this,

                new Observer<Boolean>() {

                    @Override
                    public void onChanged(Boolean loading) {

                        foldersProgress.setVisibility(

                                Boolean.TRUE.equals(loading)

                                        ? View.VISIBLE

                                        : View.GONE);

                        updateEmptyMessages();

                        updateButtons();
                    }
                });

        // מצב עדכון

        foldersViewModel.getIsUpdating().observe(

                this,

                new Observer<Boolean>() {

                    @Override
                    public void onChanged(Boolean updating) {

                        updateButtons();
                    }
                });

        // הודעות שגיאה

        foldersViewModel.getErrorMessage().observe(

                this,

                new Observer<String>() {

                    @Override
                    public void onChanged(String message) {

                        if (message != null
                                && !message.isEmpty()) {

                            Toast.makeText(
                                    FoldersActivity.this,
                                    message,
                                    Toast.LENGTH_SHORT).show();

                            foldersViewModel.clearMessages();
                        }
                    }
                });

        // הודעות הצלחה

        foldersViewModel.getSuccessMessage().observe(

                this,

                new Observer<String>() {

                    @Override
                    public void onChanged(String message) {

                        if (message != null
                                && !message.isEmpty()) {

                            Toast.makeText(
                                    FoldersActivity.this,
                                    message,
                                    Toast.LENGTH_SHORT).show();

                            foldersViewModel.clearMessages();
                        }
                    }
                });
    }

    // יצירת תיקייה חדשה

    private void showAddFolderDialog() {

        if (isBusy()) {

            return;
        }

        EditText input = new EditText(this);

        input.setHint("שם התיקייה");

        input.setSingleLine(true);

        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle("יצירת תיקיית השראה")

                        .setView(input)

                        .setPositiveButton("יצירה", null)

                        .setNegativeButton("ביטול", null)

                        .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {

                    String name =
                            input.getText()
                                    .toString()
                                    .trim();

                    if (name.isEmpty()) {

                        input.setError("יש להזין שם לתיקייה");

                        return;
                    }

                    if (isBusy()) {

                        return;
                    }

                    foldersViewModel.addFolder(name);

                    dialog.dismiss();
                });
    }

    // אפשרויות תיקייה

    private void showFolderOptions(
            InspirationFolder folder) {

        String[] options = {

                "פתיחת תיקייה",

                "שינוי שם",

                "מחיקת תיקייה"
        };

        new AlertDialog.Builder(this)

                .setTitle(folder.getName())

                .setItems(options, (dialog, which) -> {

                    if (isBusy()) {

                        return;
                    }

                    if (which == 0) {

                        if (isSavingPost()) {

                            showSavePostDialog(folder);

                        } else {

                            foldersViewModel.openFolder(folder);
                        }

                    } else if (which == 1) {

                        showRenameFolderDialog(folder);

                    } else if (which == 2) {

                        showDeleteFolderDialog(folder);
                    }
                })

                .setNegativeButton("ביטול", null)

                .show();
    }

    // שינוי שם תיקייה

    private void showRenameFolderDialog(
            InspirationFolder folder) {

        if (isBusy()) {

            return;
        }

        EditText input = new EditText(this);

        input.setSingleLine(true);

        input.setText(folder.getName());

        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle("שינוי שם התיקייה")

                        .setView(input)

                        .setPositiveButton("שמירה", null)

                        .setNegativeButton("ביטול", null)

                        .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {

                    String newName =
                            input.getText()
                                    .toString()
                                    .trim();

                    if (newName.isEmpty()) {

                        input.setError("יש להזין שם לתיקייה");

                        return;
                    }

                    if (isBusy()) {

                        return;
                    }

                    foldersViewModel.renameFolder(
                            folder.getFolderId(),
                            newName);

                    dialog.dismiss();
                });
    }

    // מחיקת תיקייה

    private void showDeleteFolderDialog(
            InspirationFolder folder) {

        if (isBusy()) {

            return;
        }

        new AlertDialog.Builder(this)

                .setTitle("מחיקת תיקייה")

                .setMessage(
                        "האם למחוק את התיקייה "
                                + folder.getName()
                                + "?\nהפוסטים המקוריים לא יימחקו.")

                .setPositiveButton(
                        "מחיקה",
                        (dialog, which) -> {

                            if (!isBusy()) {

                                foldersViewModel.deleteFolder(
                                        folder.getFolderId());
                            }
                        })

                .setNegativeButton("ביטול", null)

                .show();
    }

    // שמירת פוסט בתיקייה

    private void showSavePostDialog(
            InspirationFolder folder) {

        if (isBusy() || !isSavingPost()) {

            return;
        }

        if (folder.getPostIds() != null

                && folder.getPostIds()
                .contains(postIdToSave)) {

            Toast.makeText(
                    this,
                    "הפוסט כבר שמור בתיקייה הזאת",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        new AlertDialog.Builder(this)

                .setTitle("שמירת פוסט")

                .setMessage(
                        "לשמור את הפוסט בתיקייה "
                                + folder.getName() + "?")

                .setPositiveButton(
                        "שמירה",
                        (dialog, which) -> {

                            if (!isBusy()) {

                                foldersViewModel.addPostToFolder(
                                        folder.getFolderId(),
                                        postIdToSave);
                            }
                        })

                .setNegativeButton("ביטול", null)

                .show();
    }

    // הסרת פוסט מתיקייה

    private void showRemovePostDialog() {

        if (selectedFolder == null
                || isBusy()) {

            return;
        }

        if (currentPosts.isEmpty()) {

            Toast.makeText(
                    this,
                    "אין פוסטים להסרה",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        final String folderId =
                selectedFolder.getFolderId();

        final ArrayList<Post> posts =
                new ArrayList<>(currentPosts);

        String[] postNames =
                new String[posts.size()];

        for (int i = 0; i < posts.size(); i++) {

            Post post = posts.get(i);

            postNames[i] =
                    post.getTitle() != null

                            ? post.getTitle()

                            : "פוסט " + (i + 1);
        }

        new AlertDialog.Builder(this)

                .setTitle("בחרי פוסט להסרה")

                .setItems(postNames, (dialog, which) -> {

                    Post post = posts.get(which);

                    new AlertDialog.Builder(
                            FoldersActivity.this)

                            .setTitle("הסרת פוסט")

                            .setMessage(
                                    "להסיר את הפוסט מהתיקייה?")

                            .setPositiveButton(
                                    "הסרה",
                                    (confirmation, index) -> {

                                        if (!isBusy()) {

                                            foldersViewModel
                                                    .removePostFromFolder(
                                                            folderId,
                                                            post.getPostId());
                                        }
                                    })

                            .setNegativeButton("ביטול", null)

                            .show();
                })

                .setNegativeButton("ביטול", null)

                .show();
    }

    // הצגת רשימת התיקיות

    private void showFoldersPage() {

        foldersLayout.setVisibility(View.VISIBLE);

        folderPostsLayout.setVisibility(View.GONE);
    }

    // הצגת הפוסטים בתוך תיקייה

    private void showFolderPostsPage(
            InspirationFolder folder) {

        foldersLayout.setVisibility(View.GONE);

        folderPostsLayout.setVisibility(View.VISIBLE);

        tvSelectedFolderName.setText(folder.getName());
    }

    // הצגת הודעות כאשר הרשימות ריקות

    private void updateEmptyMessages() {

        boolean loading = Boolean.TRUE.equals(
                foldersViewModel.getIsLoading().getValue());

        tvEmptyFolders.setVisibility(

                allFolders.isEmpty() && !loading

                        ? View.VISIBLE

                        : View.GONE);

        if (selectedFolder != null
                && selectedFolder.getPostIds() != null
                && !selectedFolder.getPostIds().isEmpty()
                && currentPosts.isEmpty()) {

            tvEmptyFolderPosts.setText(
                    "טוען פוסטים או שהפוסטים אינם זמינים");

        } else {

            tvEmptyFolderPosts.setText(
                    "עדיין אין פוסטים בתיקייה הזאת");
        }

        tvEmptyFolderPosts.setVisibility(

                currentPosts.isEmpty()

                        ? View.VISIBLE

                        : View.GONE);
    }

    // בדיקה אם מתבצעת פעולה

    private boolean isBusy() {

        return Boolean.TRUE.equals(
                foldersViewModel.getIsLoading().getValue())

                || Boolean.TRUE.equals(
                foldersViewModel.getIsUpdating().getValue());
    }

    // מניעת לחיצות כפולות

    private void updateButtons() {

        boolean enabled = !isBusy();

        btnAddFolder.setEnabled(enabled);

        btnRenameFolder.setEnabled(
                enabled && selectedFolder != null);

        btnDeleteFolder.setEnabled(
                enabled && selectedFolder != null);

        btnRemovePost.setEnabled(
                enabled
                        && selectedFolder != null
                        && !currentPosts.isEmpty());
    }

    // בדיקה האם המסך נפתח לצורך שמירת פוסט

    private boolean isSavingPost() {

        return postIdToSave != null
                && !postIdToSave.isEmpty();
    }

    // חזרה למסך הקודם

    private void goBack() {

        if (isBusy()) {

            Toast.makeText(
                    this,
                    "המתיני לסיום הפעולה",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (selectedFolder != null) {

            foldersViewModel.closeFolder();

        } else {

            finish();
        }
    }

    @Override
    public void onBackPressed() {

        goBack();
    }

    // הגדרת התפריט התחתון

    private void setupBottomNavigation() {

        bottomNavigation.setSelectedItemId(
                R.id.nav_salary);

        bottomNavigation.setOnItemReselectedListener(
                item -> {

                    if (!isBusy()) {

                        openMainPage(R.id.nav_salary);
                    }
                });

        bottomNavigation.setOnItemSelectedListener(item -> {

            if (isBusy()) {

                return false;
            }

            int id = item.getItemId();

            if (id == R.id.nav_delete) {

                Toast.makeText(
                        this,
                        "Mix Studio יתווסף בהמשך",
                        Toast.LENGTH_SHORT).show();

                return false;
            }

            openMainPage(id);

            return false;
        });
    }

    // מעבר בין המסכים

    private void openMainPage(int pageId) {

        Intent intent = new Intent(
                this,
                MainActivity.class);

        intent.putExtra("selectedPage", pageId);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);

        finish();
    }

    // רענון התיקיות בעת חזרה למסך

    @Override
    protected void onResume() {

        super.onResume();

        if (foldersViewModel != null

                && FirebaseAuth.getInstance()
                .getCurrentUser() != null

                && !isBusy()) {

            foldersViewModel.loadFolders();
        }
    }
}
