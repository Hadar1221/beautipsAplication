package com.myapplication.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import android.app.DatePickerDialog;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.myapplication.R;
import com.myapplication.firebase.ImageUtils;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CompleteRegistrationActivity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etBirthDate;
    private Button btnSave;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private String birthDate = "";

    private ActivityResultLauncher<Void> cameraPreviewLauncher;
    private ActivityResultLauncher<String> galleryImageLauncher;
    private Bitmap selectedBitmap;
    private ImageView ivBase64Image;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_registration);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etBirthDate = findViewById(R.id.etBirthDate);
        btnSave = findViewById(R.id.btnSave);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etBirthDate.setOnClickListener(v -> selectBirthDate());

        btnSave.setOnClickListener(v -> saveUserProfile());

        ivBase64Image = findViewById(R.id.ivProfileImage);

        cameraPreviewLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicturePreview(),
                new ActivityResultCallback<Bitmap>() {
                    @Override
                    public void onActivityResult(Bitmap bitmap) {
                        if (bitmap == null) {
                            showToastMessage("הצילום בוטל");
                            return;
                        }
                        selectedBitmap = bitmap;
                        ivBase64Image.setImageBitmap(bitmap);
                    }
                });

        findViewById(R.id.btnTakePhoto)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        cameraPreviewLauncher.launch(null);
                    }
                });

        galleryImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                new ActivityResultCallback<Uri>() {
                    @Override
                    public void onActivityResult(Uri uri) {
                        if (uri == null) {
                            showToastMessage("לא נבחרה תמונה");
                            return;
                        }
                        try {
                            Bitmap bitmap = ImageUtils.convertUriToBitmap(
                                    CompleteRegistrationActivity.this, uri);

                            if (bitmap == null) {
                                showToastMessage("לא ניתן לטעון את התמונה");
                                return;
                            }

                            selectedBitmap = bitmap;
                            ivBase64Image.setImageBitmap(bitmap);

                        } catch (IOException | RuntimeException error) {
                            showToastMessage("שגיאה: " + error.getMessage());
                        }
                    }
                });

        findViewById(R.id.btnChooseImage)
                .setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        galleryImageLauncher.launch("image/*");
                    }
                });
    }

    private void showToastMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void selectBirthDate() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    birthDate = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            day, month + 1, year
                    );

                    etBirthDate.setText(birthDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void saveUserProfile() {

        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();

        if (firstName.isEmpty() || lastName.isEmpty()
                || birthDate.isEmpty()) {

            Toast.makeText(this,
                    "יש למלא את כל הפרטים",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {

            Toast.makeText(this,
                    "המשתמש אינו מחובר",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> data = new HashMap<>();

        data.put("firstName", firstName);
        data.put("lastName", lastName);
        data.put("birthDate", birthDate);
        data.put("email", user.getEmail());
        data.put("uid", user.getUid());
        data.put("profileImage", ImageUtils.convertBitmapToBase64(selectedBitmap));

        btnSave.setEnabled(false);

        db.collection("users")
                .document(user.getUid())
                .set(data)
                .addOnSuccessListener(aVoid -> {

                    Toast.makeText(this,
                            "הפרטים נשמרו בהצלחה!",
                            Toast.LENGTH_SHORT).show();

                    startActivity(new Intent(
                            CompleteRegistrationActivity.this,
                            MainActivity.class
                    ));

                    finish();
                })
                .addOnFailureListener(e -> {

                    btnSave.setEnabled(true);

                    Toast.makeText(this,
                            "שמירת הפרטים נכשלה: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    @Override
    protected void onStart() {
        super.onStart();

        if (mAuth.getCurrentUser() == null) {

            startActivity(new Intent(
                    CompleteRegistrationActivity.this,
                    AuthActivity.class
            ));

            finish();
        }
    }
}