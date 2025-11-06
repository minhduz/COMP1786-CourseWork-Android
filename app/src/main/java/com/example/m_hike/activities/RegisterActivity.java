package com.example.m_hike.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.view.WindowManager;

import com.example.m_hike.R;
import com.example.m_hike.database.DatabaseHelper;
import com.example.m_hike.database.UserDAO;
import com.example.m_hike.models.User;
import com.example.m_hike.utils.ImageUtils;
import com.example.m_hike.utils.SessionManager;


import java.io.IOException;

/**
 * RegisterActivity - User registration with avatar photo (Camera/Gallery)
 * Complete working example of camera and gallery integration
 */
public class RegisterActivity extends AppCompatActivity {

    // UI Components
    private EditText etUsername, etPassword, etConfirmPassword, etEmail, etPhone;
    private ImageView ivAvatar;
    private Button btnChooseAvatar, btnRegister, btnBackToLogin;

    // Utils
    private ImageUtils imageUtils;
    private SessionManager sessionManager;
    private UserDAO userDAO;

    // Avatar path
    private String avatarPath = "default_avatar.png";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Force keyboard to push content up
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        setContentView(R.layout.activity_register);

        // Initialize utilities
        imageUtils = new ImageUtils(this);
        sessionManager = new SessionManager(this);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        userDAO = new UserDAO(dbHelper);

        // Initialize UI components
        initializeViews();

        // Set up click listeners
        btnChooseAvatar.setOnClickListener(v -> showImagePickerDialog());
        btnRegister.setOnClickListener(v -> registerUser());
        btnBackToLogin.setOnClickListener(v -> finish());
    }

    private void initializeViews() {
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        ivAvatar = findViewById(R.id.ivAvatar);
        btnChooseAvatar = findViewById(R.id.btnChooseAvatar);
        btnRegister = findViewById(R.id.btnRegister);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
    }

    /**
     * Show dialog to choose between Camera or Gallery
     */
    private void showImagePickerDialog() {
        String[] options = {"Take Photo", "Choose from Gallery", "Cancel"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Choose Avatar Photo");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                // Take Photo
                openCamera();
            } else if (which == 1) {
                // Choose from Gallery
                openGallery();
            } else {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    /**
     * Open camera to take photo
     */
    private void openCamera() {
        // Check camera permission
        if (!imageUtils.hasCameraPermission()) {
            imageUtils.requestCameraPermission(this);
            return;
        }

        try {
            Intent cameraIntent = imageUtils.createCameraIntent(this);
            if (cameraIntent != null) {
                startActivityForResult(cameraIntent, ImageUtils.REQUEST_IMAGE_CAPTURE);
            } else {
                Toast.makeText(this, "Failed to open camera", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Open gallery to pick photo
     */
    private void openGallery() {
        // Check storage permission
        if (!imageUtils.hasStoragePermission()) {
            imageUtils.requestStoragePermission(this);
            return;
        }

        Intent galleryIntent = imageUtils.createGalleryIntent();
        startActivityForResult(galleryIntent, ImageUtils.REQUEST_IMAGE_PICK);
    }

    /**
     * Handle permission request results
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == ImageUtils.REQUEST_CAMERA_PERMISSION) {
                openCamera();
            } else if (requestCode == ImageUtils.REQUEST_STORAGE_PERMISSION) {
                openGallery();
            }
        } else {
            Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Handle camera and gallery results
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == ImageUtils.REQUEST_IMAGE_CAPTURE) {
                // Photo captured from camera
                String photoPath = imageUtils.getCurrentPhotoPath();
                if (photoPath != null) {
                    // Compress and save
                    avatarPath = imageUtils.compressAndSaveImage(photoPath);
                    // Display in ImageView
                    imageUtils.loadImageIntoView(avatarPath, ivAvatar);
                    Toast.makeText(this, "Photo captured!", Toast.LENGTH_SHORT).show();
                }

            } else if (requestCode == ImageUtils.REQUEST_IMAGE_PICK) {
                // Photo selected from gallery
                if (data != null && data.getData() != null) {
                    Uri selectedImageUri = data.getData();
                    // Copy to app storage
                    avatarPath = imageUtils.copyGalleryImageToAppStorage(selectedImageUri);
                    if (avatarPath != null) {
                        // Compress and save
                        avatarPath = imageUtils.compressAndSaveImage(avatarPath);
                        // Display in ImageView
                        imageUtils.loadImageIntoView(avatarPath, ivAvatar);
                        Toast.makeText(this, "Photo selected!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    /**
     * Register new user
     */
    private void registerUser() {
        // Get input values
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return;
        }

        if (username.length() < 3 || username.length() > 50) {
            etUsername.setError("Username must be 3-50 characters");
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            etPhone.setError("Phone is required");
            etPhone.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            etPassword.setError("Password must be at least 8 characters");
            etPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            etConfirmPassword.requestFocus();
            return;
        }

        // Check if username or email already exists
        if (userDAO.isUsernameExists(username)) {
            etUsername.setError("Username already exists");
            etUsername.requestFocus();
            return;
        }

        if (userDAO.isEmailExists(email)) {
            etEmail.setError("Email already exists");
            etEmail.requestFocus();
            return;
        }

        // Create user object
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // In production, hash the password!
        user.setEmail(email);
        user.setPhone(phone);
        user.setAvatar(avatarPath);

        // Insert into database
        long userId = userDAO.insertUser(user);

        if (userId > 0) {
            Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();

            // Auto-login after registration
            sessionManager.createLoginSession((int) userId, username, email, avatarPath);

//            // Go to MainActivity
//            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
//            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//            startActivity(intent);
//            finish();
            // For now, just show success message
            Toast.makeText(this, "Registration successful! User ID: " + userId,
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Registration failed. Please try again.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}