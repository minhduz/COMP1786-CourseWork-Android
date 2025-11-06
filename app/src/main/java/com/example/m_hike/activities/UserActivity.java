package com.example.m_hike.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.m_hike.R;
import com.example.m_hike.adapters.HikeAdapter;
import com.example.m_hike.adapters.ObservationAdapter;
import com.example.m_hike.database.DatabaseHelper;
import com.example.m_hike.database.HikeDAO;
import com.example.m_hike.database.ObservationDAO;
import com.example.m_hike.database.UserDAO;
import com.example.m_hike.models.Hike;
import com.example.m_hike.models.Observation;
import com.example.m_hike.models.User;
import com.example.m_hike.utils.ImageUtils;
import com.example.m_hike.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * UserActivity - Displays and manages user profile information
 */
public class UserActivity extends AppCompatActivity
        implements HikeAdapter.OnHikeClickListener, ObservationAdapter.OnObservationClickListener {

    private ImageView ivAvatar;
    private TextView tvUsername, tvEmail, tvPhone, tvMemberSince, tvTotalHikes, tvTotalObservations;
    private Button btnEditProfile, btnChangePassword, btnChangeAvatar;
    private CardView cardUserInfo, cardUserStats;
    private RecyclerView recyclerViewUserHikes, recyclerViewUserObservations;
    private TextView tvNoHikes, tvNoObservations;

    private SessionManager sessionManager;
    private UserDAO userDAO;
    private HikeDAO hikeDAO;
    private ObservationDAO observationDAO;
    private ImageUtils imageUtils;
    private HikeAdapter hikeAdapter;
    private ObservationAdapter observationAdapter;
    private User currentUser;
    private SimpleDateFormat dateFormat;
    private List<Hike> userHikes;
    private List<Observation> userObservations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("My Profile");
        }

        // Initialize
        sessionManager = new SessionManager(this);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        userDAO = new UserDAO(dbHelper);
        hikeDAO = new HikeDAO(dbHelper);
        observationDAO = new ObservationDAO(dbHelper);
        imageUtils = new ImageUtils(this);
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        // Initialize views
        initializeViews();

        // Load user data
        loadUserData();

        // Setup listeners
        setupListeners();
    }

    private void initializeViews() {
        ivAvatar = findViewById(R.id.ivAvatar);
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvPhone = findViewById(R.id.tvPhone);
        tvMemberSince = findViewById(R.id.tvMemberSince);
        tvTotalHikes = findViewById(R.id.tvTotalHikes);
        tvTotalObservations = findViewById(R.id.tvTotalObservations);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnChangeAvatar = findViewById(R.id.btnChangeAvatar);
        cardUserInfo = findViewById(R.id.cardUserInfo);
        cardUserStats = findViewById(R.id.cardUserStats);
        recyclerViewUserHikes = findViewById(R.id.recyclerViewUserHikes);
        recyclerViewUserObservations = findViewById(R.id.recyclerViewUserObservations);
        tvNoHikes = findViewById(R.id.tvNoHikes);
        tvNoObservations = findViewById(R.id.tvNoObservations);

        // Setup RecyclerView for user's hikes
        recyclerViewUserHikes.setLayoutManager(new LinearLayoutManager(this));
        userHikes = new ArrayList<>();
        hikeAdapter = new HikeAdapter(userHikes, this);
        recyclerViewUserHikes.setAdapter(hikeAdapter);

        // Setup RecyclerView for user's observations
        recyclerViewUserObservations.setLayoutManager(new LinearLayoutManager(this));
        userObservations = new ArrayList<>();
        observationAdapter = new ObservationAdapter(userObservations, this);
        recyclerViewUserObservations.setAdapter(observationAdapter);
    }

    private void loadUserData() {
        int userId = sessionManager.getUserId();
        currentUser = userDAO.getUserById(userId);

        if (currentUser != null) {
            // Display user information
            tvUsername.setText(currentUser.getUsername());
            tvEmail.setText(currentUser.getEmail());
            tvPhone.setText(currentUser.getPhone() != null ? currentUser.getPhone() : "Not set");

            // Format and display member since date
            if (currentUser.getCreatedAt() != null) {
                tvMemberSince.setText("Member since: " + dateFormat.format(currentUser.getCreatedAt()));
            }

            // Load avatar
            loadAvatar();

            // Load user statistics
            loadUserStatistics();
        } else {
            Toast.makeText(this, "Error loading user data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void loadAvatar() {
        if (currentUser.getAvatar() != null && !currentUser.getAvatar().equals("default_avatar.png")) {
            // Load custom avatar using ImageUtils
            imageUtils.loadImageIntoView(currentUser.getAvatar(), ivAvatar);
        } else {
            // Load default avatar
            ivAvatar.setImageResource(R.drawable.ic_default_avatar);
        }
    }

    private void loadUserStatistics() {
        int userId = sessionManager.getUserId();

        // Get hikes for this user
        userHikes = hikeDAO.getHikesByUser(userId);
        int hikeCount = userHikes.size();

        // Get observations for this user
        userObservations = observationDAO.getObservationsByUser(userId);
        int observationCount = userObservations.size();

        // Update total counts
        tvTotalHikes.setText(String.valueOf(hikeCount));
        tvTotalObservations.setText(String.valueOf(observationCount));

        // Update Hikes RecyclerView
        hikeAdapter.updateHikes(userHikes);

        // Show/hide hikes empty state
        if (userHikes.isEmpty()) {
            recyclerViewUserHikes.setVisibility(View.GONE);
            tvNoHikes.setVisibility(View.VISIBLE);
        } else {
            recyclerViewUserHikes.setVisibility(View.VISIBLE);
            tvNoHikes.setVisibility(View.GONE);
        }

        // Update Observations RecyclerView
        observationAdapter.updateObservations(userObservations);

        // Show/hide observations empty state
        if (userObservations.isEmpty()) {
            recyclerViewUserObservations.setVisibility(View.GONE);
            tvNoObservations.setVisibility(View.VISIBLE);
        } else {
            recyclerViewUserObservations.setVisibility(View.VISIBLE);
            tvNoObservations.setVisibility(View.GONE);
        }
    }

    private void setupListeners() {
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnChangeAvatar.setOnClickListener(v -> openImageChooser());
    }

    private void showEditProfileDialog() {
        // Create layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Create EditTexts
        final EditText etUsername = new EditText(this);
        etUsername.setHint("Username");
        etUsername.setText(currentUser.getUsername());
        layout.addView(etUsername);

        final EditText etEmail = new EditText(this);
        etEmail.setHint("Email");
        etEmail.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etEmail.setText(currentUser.getEmail());
        layout.addView(etEmail);

        final EditText etPhone = new EditText(this);
        etPhone.setHint("Phone");
        etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        etPhone.setText(currentUser.getPhone());
        layout.addView(etPhone);

        // Create dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Profile")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newUsername = etUsername.getText().toString().trim();
                    String newEmail = etEmail.getText().toString().trim();
                    String newPhone = etPhone.getText().toString().trim();

                    // Validate inputs
                    if (newUsername.isEmpty()) {
                        Toast.makeText(this, "Username cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newEmail.isEmpty()) {
                        Toast.makeText(this, "Email cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Check if username changed and if it already exists
                    if (!newUsername.equals(currentUser.getUsername())) {
                        if (userDAO.isUsernameExists(newUsername)) {
                            Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    // Check if email changed and if it already exists
                    if (!newEmail.equals(currentUser.getEmail())) {
                        if (userDAO.isEmailExists(newEmail)) {
                            Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    // Update user data
                    currentUser.setUsername(newUsername);
                    currentUser.setEmail(newEmail);
                    currentUser.setPhone(newPhone);

                    int result = userDAO.updateUser(currentUser);
                    if (result > 0) {
                        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                        loadUserData();
                    } else {
                        Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showChangePasswordDialog() {
        // Create layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Create EditTexts
        final EditText etCurrentPassword = new EditText(this);
        etCurrentPassword.setHint("Current Password");
        etCurrentPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etCurrentPassword);

        final EditText etNewPassword = new EditText(this);
        etNewPassword.setHint("New Password");
        etNewPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNewPassword);

        final EditText etConfirmPassword = new EditText(this);
        etConfirmPassword.setHint("Confirm New Password");
        etConfirmPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etConfirmPassword);

        // Create dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change Password")
                .setView(layout)
                .setPositiveButton("Change", (dialog, which) -> {
                    String currentPassword = etCurrentPassword.getText().toString().trim();
                    String newPassword = etNewPassword.getText().toString().trim();
                    String confirmPassword = etConfirmPassword.getText().toString().trim();

                    // Validate current password
                    if (!currentPassword.equals(currentUser.getPassword())) {
                        Toast.makeText(this, "Current password is incorrect", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Validate new password
                    if (newPassword.length() < 8) {
                        Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Confirm passwords match
                    if (!newPassword.equals(confirmPassword)) {
                        Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Update password
                    int result = userDAO.updatePassword(currentUser.getUserId(), newPassword);
                    if (result > 0) {
                        Toast.makeText(this, "Password changed successfully", Toast.LENGTH_SHORT).show();
                        currentUser.setPassword(newPassword);
                    } else {
                        Toast.makeText(this, "Failed to change password", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openImageChooser() {
        // Check storage permission
        if (!imageUtils.hasStoragePermission()) {
            imageUtils.requestStoragePermission(this);
            return;
        }

        // Create gallery intent
        Intent galleryIntent = imageUtils.createGalleryIntent();
        startActivityForResult(galleryIntent, ImageUtils.REQUEST_IMAGE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ImageUtils.REQUEST_IMAGE_PICK && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri imageUri = data.getData();

            // Copy image to app storage
            String imagePath = imageUtils.copyGalleryImageToAppStorage(imageUri);

            if (imagePath != null) {
                // Compress the image
                String compressedPath = imageUtils.compressAndSaveImage(imagePath);

                // Update database
                int result = userDAO.updateAvatar(currentUser.getUserId(), compressedPath);
                if (result > 0) {
                    currentUser.setAvatar(compressedPath);

                    // Load the new avatar into ImageView
                    imageUtils.loadImageIntoView(compressedPath, ivAvatar);

                    Toast.makeText(this, "Avatar updated successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to update avatar", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == ImageUtils.REQUEST_STORAGE_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImageChooser();
            } else {
                Toast.makeText(this, "Storage permission is required to select images", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_user, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_delete_account) {
            showDeleteAccountDialog();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int result = userDAO.deleteUser(currentUser.getUserId());
                    if (result > 0) {
                        Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                        sessionManager.logout();
                        redirectToLogin();
                    } else {
                        Toast.makeText(this, "Failed to delete account", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        sessionManager.logout();
        redirectToLogin();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(UserActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onHikeClick(Hike hike) {
        Intent intent = new Intent(UserActivity.this, HikeDetailsActivity.class);
        intent.putExtra("HIKE_ID", hike.getHikeId());
        startActivity(intent);
    }

    @Override
    public void onObservationClick(Observation observation) {
        // User always owns their own observations in this activity, so directly edit
        Intent intent = new Intent(this, AddObservationActivity.class);
        intent.putExtra("HIKE_ID", observation.getHikeId());
        intent.putExtra("OBSERVATION_ID", observation.getObservationId());
        intent.putExtra("IS_EDIT_MODE", true);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload user data and hikes when returning to this activity
        loadUserData();
    }
}