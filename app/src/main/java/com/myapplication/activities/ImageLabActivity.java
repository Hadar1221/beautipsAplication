
package com.myapplication.activities;

import android.os.Bundle;
import android.net.Uri;
import android.content.Intent;
import android.content.ContentValues;
import android.provider.MediaStore;
import android.view.Menu;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.Toast;
import android.widget.ImageView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.myapplication.R;
import com.myapplication.firebase.FirestoreDAO;
import com.myapplication.firebase.FirestoreImageDAO;
import com.myapplication.firebase.IFirestoreImageCallback;
import com.myapplication.firebase.ImageUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.UUID;

public class ImageLabActivity extends AppCompatActivity {

    private Button btnSource, btnPublish;
    private ImageView imagePreview;
    private EditText etPostTitle, etPostDescription;
    private Spinner spinnerCategory;

    private BottomNavigationView bottomNavigation;

    private Uri cameraUri;
    private Bitmap selectedBitmap;

    private ActivityResultLauncher<String[]> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;

    private FirestoreImageDAO firestoreImageDAO;
    private FirestoreDAO fsDAO;

    private boolean isPublishing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_image_lab);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return WindowInsetsCompat.CONSUMED;
                });

        btnSource = findViewById(R.id.btnSource);
        btnPublish = findViewById(R.id.btnPublish);
        imagePreview = findViewById(R.id.imagePreview);

        etPostTitle = findViewById(R.id.etPostTitle);
        etPostDescription = findViewById(R.id.etPostDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        firestoreImageDAO = new FirestoreImageDAO();
        fsDAO = new FirestoreDAO();

        // סרגל ניווט תחתון

        bottomNavigation.setSelectedItemId(R.id.nav_add);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_add) {
                return true;
            }

            if (isPublishing) {
                status("יש להמתין לסיום פרסום הפוסט");
                return false;
            }

            if (id == R.id.nav_shifts ||
                    id == R.id.nav_update ||
                    id == R.id.nav_delete ||
                    id == R.id.nav_salary) {

                openMainPage(id);

                return false;
            }

            return false;
        });

        String[] categories = {
                "טיפוח",
                "אופנה",
                "אוכל",
                "עיצוב חדר",
                "טיולים",
                "איפור",
                "ציפורניים",
                "אחר"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerCategory.setAdapter(adapter);

        // בחירת תמונה מהגלריה

        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {

                    if (uri != null) {
                        loadImage(uri);
                    }
                });

        // צילום תמונה במצלמה

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {

                    if (success && cameraUri != null) {
                        loadImage(cameraUri);
                    } else {
                        status("הצילום בוטל או נכשל");
                    }
                });

        btnSource.setOnClickListener(
                v -> showSourceMenu());

        btnPublish.setOnClickListener(
                v -> publishPost());
    }

    // מעבר למסך הראשי וללשונית שנבחרה

    private void openMainPage(int pageId) {

        Intent intent = new Intent(
                ImageLabActivity.this,
                MainActivity.class);

        intent.putExtra("selectedPage", pageId);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP |
                        Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);

        finish();
    }

    // טעינת תמונה והצגתה

    private void loadImage(Uri uri) {

        try {

            Bitmap bitmap =
                    ImageUtils.convertUriToBitmap(this, uri);

            if (bitmap == null) {
                status("לא ניתן לטעון את התמונה");
                return;
            }

            selectedBitmap = bitmap;

            imagePreview.setImageBitmap(bitmap);

        } catch (IOException | RuntimeException error) {

            status("שגיאה: " + error.getMessage());
        }
    }

    // בחירת מקור תמונה

    private void showSourceMenu() {

        PopupMenu menu = new PopupMenu(this, btnSource);

        menu.getMenu().add(
                Menu.NONE, 1, 1, "בחירה מהגלריה");

        menu.getMenu().add(
                Menu.NONE, 2, 2, "צילום במצלמה");

        menu.getMenu().add(
                Menu.NONE, 3, 3, "הדבקת קישור לתמונה");

        menu.setOnMenuItemClickListener(item -> {

            if (item.getItemId() == 1) {

                galleryLauncher.launch(
                        new String[]{"image/*"});

                return true;
            }

            if (item.getItemId() == 2) {

                try {

                    cameraUri = createGalleryItem(
                            "camera_" +
                                    System.currentTimeMillis() +
                                    ".jpg",
                            "image/jpeg");

                    if (cameraUri != null) {
                        cameraLauncher.launch(cameraUri);
                    }

                } catch (Exception error) {

                    status("לא ניתן לפתוח מצלמה");
                }

                return true;
            }

            if (item.getItemId() == 3) {

                showImageLinkDialog();

                return true;
            }

            return false;
        });

        menu.show();
    }

    // חלונית להדבקת קישור לתמונה

    private void showImageLinkDialog() {

        EditText linkInput = new EditText(this);

        linkInput.setHint("https://...");

        linkInput.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_VARIATION_URI);

        new AlertDialog.Builder(this)
                .setTitle("הדבקת קישור לתמונה")
                .setMessage("יש להדביק כתובת ישירה של תמונה")
                .setView(linkInput)
                .setPositiveButton(
                        "טעינת תמונה", (dialog, which) -> {

                            String link =
                                    linkInput.getText()
                                            .toString().trim();

                            if (!link.startsWith("https://")) {

                                status("יש להזין קישור HTTPS תקין");

                                return;
                            }

                            loadImageFromLink(link);
                        })
                .setNegativeButton("ביטול", null)
                .show();
    }

    // טעינת תמונה מהאינטרנט

    private void loadImageFromLink(String link) {

        btnSource.setEnabled(false);
        btnPublish.setEnabled(false);

        status("טוען תמונה...");

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(link);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setInstanceFollowRedirects(false);

                if (connection.getResponseCode() != 200) {

                    throw new IOException("הקישור אינו זמין");
                }

                String contentType =
                        connection.getContentType();

                if (contentType == null ||
                        !contentType.startsWith("image/")) {

                    throw new IOException(
                            "הקישור אינו מוביל לתמונה");
                }

                Bitmap bitmap;

                try (InputStream input =
                             connection.getInputStream()) {

                    ByteArrayOutputStream output =
                            new ByteArrayOutputStream();

                    byte[] buffer = new byte[8192];

                    int count;

                    while ((count = input.read(buffer)) != -1) {

                        if (output.size() + count > 10000000) {

                            throw new IOException(
                                    "התמונה גדולה מדי");
                        }

                        output.write(buffer, 0, count);
                    }

                    byte[] data = output.toByteArray();

                    BitmapFactory.Options options =
                            new BitmapFactory.Options();

                    options.inJustDecodeBounds = true;

                    BitmapFactory.decodeByteArray(
                            data, 0, data.length, options);

                    if (options.outWidth <= 0 ||
                            options.outHeight <= 0) {

                        throw new IOException(
                                "תמונה לא תקינה");
                    }

                    options.inSampleSize = 1;

                    while (options.outWidth /
                            options.inSampleSize > 1600 ||

                            options.outHeight /
                                    options.inSampleSize > 1600) {

                        options.inSampleSize *= 2;
                    }

                    options.inJustDecodeBounds = false;

                    bitmap = BitmapFactory.decodeByteArray(
                            data, 0, data.length, options);
                }

                if (bitmap == null) {

                    throw new IOException(
                            "לא ניתן לטעון את התמונה");
                }

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    selectedBitmap = bitmap;

                    imagePreview.setImageBitmap(bitmap);

                    btnSource.setEnabled(true);
                    btnPublish.setEnabled(true);

                    status("התמונה נטענה בהצלחה");
                });

            } catch (Exception error) {

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    btnSource.setEnabled(true);
                    btnPublish.setEnabled(true);

                    status("טעינת התמונה נכשלה: "
                            + error.getMessage());
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }
            }

        }).start();
    }

    // יצירת קובץ לתמונה מהמצלמה

    private Uri createGalleryItem(
            String fileName, String mimeType) {

        ContentValues values = new ContentValues();

        values.put(
                MediaStore.Images.Media.DISPLAY_NAME,
                fileName);

        values.put(
                MediaStore.Images.Media.MIME_TYPE,
                mimeType);

        values.put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/Beautips");

        return getContentResolver().insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values);
    }

    // פרסום פוסט

    private void publishPost() {

        FirebaseUser user =
                FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            status("יש להתחבר תחילה");
            return;
        }

        if (selectedBitmap == null) {
            status("יש לבחור תמונה");
            return;
        }

        String title =
                etPostTitle.getText().toString().trim();

        String description =
                etPostDescription.getText().toString().trim();

        String category =
                spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty()) {

            etPostTitle.setError("יש להזין כותרת");

            return;
        }

        String userId = user.getUid();

        String imageName =
                userId + "_" + UUID.randomUUID().toString();

        Bitmap bitmap = selectedBitmap;

        int maxSize = 800;

        // הקטנת התמונה לפני השמירה

        if (bitmap.getWidth() > maxSize ||
                bitmap.getHeight() > maxSize) {

            float ratio = Math.min(
                    (float) maxSize / bitmap.getWidth(),
                    (float) maxSize / bitmap.getHeight());

            bitmap = Bitmap.createScaledBitmap(
                    bitmap,
                    Math.max(1,
                            (int) (bitmap.getWidth() * ratio)),
                    Math.max(1,
                            (int) (bitmap.getHeight() * ratio)),
                    true);
        }

        // המרת התמונה ל-Base64

        String base64 =
                ImageUtils.convertBitmapToBase64(bitmap);

        if (base64 == null || base64.isEmpty()) {

            status("לא ניתן להמיר את התמונה");

            return;
        }

        if (base64.length() > 900000) {

            status("התמונה גדולה מדי, יש לבחור תמונה קטנה יותר");

            return;
        }

        isPublishing = true;

        btnPublish.setEnabled(false);
        btnSource.setEnabled(false);

        // שמירת התמונה ב-Firebase

        firestoreImageDAO.saveToFirestore(
                imageName,
                base64,
                new IFirestoreImageCallback<Void>() {

                    @Override
                    public void onSuccess(Void result) {

                        // שמירת פרטי הפוסט

                        fsDAO.addPost(
                                category,
                                title,
                                description,
                                0,
                                imageName,
                                userId,
                                new IFirestoreImageCallback<Void>() {

                                    @Override
                                    public void onSuccess(Void result) {

                                        isPublishing = false;

                                        status("הפוסט פורסם בהצלחה!");

                                        if (!isFinishing() &&
                                                !isDestroyed()) {

                                            openMainPage(R.id.nav_shifts);
                                        }
                                    }

                                    @Override
                                    public void onFailure(Exception error) {

                                        isPublishing = false;

                                        btnPublish.setEnabled(true);
                                        btnSource.setEnabled(true);

                                        status("פרסום נכשל: "
                                                + error.getMessage());
                                    }
                                });
                    }

                    @Override
                    public void onFailure(Exception error) {

                        isPublishing = false;

                        btnPublish.setEnabled(true);
                        btnSource.setEnabled(true);

                        status("שמירת התמונה נכשלה: "
                                + error.getMessage());
                    }
                });
    }

    // הצגת הודעות למשתמש

    private void status(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
