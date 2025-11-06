package com.example.m_hike.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.m_hike.R;
import com.example.m_hike.database.DatabaseHelper;
import com.example.m_hike.database.ObservationDAO;
import com.example.m_hike.models.Observation;
import com.example.m_hike.utils.ImageUtils;
import com.example.m_hike.utils.SessionManager;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * AddObservationActivity - Add or edit observation with camera support
 */
public class AddObservationActivity extends AppCompatActivity {

    private EditText etObservation, etTime, etComments;
    private Spinner spinnerType;
    private Switch switchCapturePhoto;
    private ImageView ivPhoto;
    private Button btnTakePhoto, btnSave, btnCancel, btnRemovePhoto;
    private TextView tvPhotoStatus;

    private SessionManager sessionManager;
    private ObservationDAO observationDAO;
    private ImageUtils imageUtils;
    private SimpleDateFormat dateTimeFormat;

    private int hikeId;
    private Date selectedDateTime;
    private String photoPath;

    // Edit mode variables
    private boolean isEditMode = false;
    private int observationId = -1;
    private Observation currentObservation;
    private String originalPhotoPath; // Track original photo for cleanup

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        setContentView(R.layout.activity_add_observation);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Get intent data
        Intent intent = getIntent();
        hikeId = intent.getIntExtra("HIKE_ID", -1);
        isEditMode = intent.getBooleanExtra("IS_EDIT_MODE", false);
        observationId = intent.getIntExtra("OBSERVATION_ID", -1);

        if (hikeId == -1) {
            Toast.makeText(this, "Error: Invalid hike", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize
        sessionManager = new SessionManager(this);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        observationDAO = new ObservationDAO(dbHelper);
        imageUtils = new ImageUtils(this);
        dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        // Initialize views
        initializeViews();
        setupSpinner();

        // Check if in edit mode
        if (isEditMode && observationId != -1) {
            setTitle("Edit Observation");
            btnSave.setText("Update");
            loadObservationData();
        } else {
            setTitle("Add Observation");
            // Default to current time for new observations
            selectedDateTime = new Date();
            etTime.setText(dateTimeFormat.format(selectedDateTime));
        }

        // Click listeners
        etTime.setOnClickListener(v -> showDateTimePicker());
        switchCapturePhoto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            btnTakePhoto.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (!isChecked && !isEditMode) {
                ivPhoto.setVisibility(View.GONE);
                tvPhotoStatus.setVisibility(View.GONE);
                btnRemovePhoto.setVisibility(View.GONE);
                photoPath = null;
            }
        });
        btnTakePhoto.setOnClickListener(v -> showImagePickerDialog());
        btnRemovePhoto.setOnClickListener(v -> removePhoto());
        btnSave.setOnClickListener(v -> saveObservation());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initializeViews() {
        etObservation = findViewById(R.id.etObservation);
        etTime = findViewById(R.id.etTime);
        etComments = findViewById(R.id.etComments);
        spinnerType = findViewById(R.id.spinnerType);
        switchCapturePhoto = findViewById(R.id.switchCapturePhoto);
        ivPhoto = findViewById(R.id.ivPhoto);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvPhotoStatus = findViewById(R.id.tvPhotoStatus);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
    }

    private void setupSpinner() {
        String[] types = {"Wildlife", "Vegetation", "Weather", "Trail Condition", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);
    }

    private void loadObservationData() {
        currentObservation = observationDAO.getObservationById(observationId);

        if (currentObservation == null) {
            Toast.makeText(this, "Failed to load observation", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Pre-fill form fields
        etObservation.setText(currentObservation.getObservation());

        // Set date and time
        selectedDateTime = currentObservation.getObservationTime();
        etTime.setText(dateTimeFormat.format(selectedDateTime));

        // Set comments
        if (currentObservation.getComments() != null) {
            etComments.setText(currentObservation.getComments());
        }

        // Set observation type spinner
        String observationType = currentObservation.getObservationType();
        if (observationType != null) {
            String[] types = {"Wildlife", "Vegetation", "Weather", "Trail Condition", "Other"};
            for (int i = 0; i < types.length; i++) {
                if (types[i].equals(observationType)) {
                    spinnerType.setSelection(i);
                    break;
                }
            }
        }

        // Set photo if available
        originalPhotoPath = currentObservation.getPhotoUrl();
        if (originalPhotoPath != null && !originalPhotoPath.isEmpty()) {
            photoPath = originalPhotoPath;
            switchCapturePhoto.setChecked(true);
            imageUtils.loadImageIntoView(photoPath, ivPhoto);
            ivPhoto.setVisibility(View.VISIBLE);
            tvPhotoStatus.setVisibility(View.VISIBLE);
            tvPhotoStatus.setText("Current photo");
            btnTakePhoto.setVisibility(View.VISIBLE);
            btnRemovePhoto.setVisibility(View.VISIBLE);
        }
    }

    private void removePhoto() {
        new AlertDialog.Builder(this)
                .setTitle("Remove Photo")
                .setMessage("Are you sure you want to remove this photo?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    photoPath = null;
                    ivPhoto.setVisibility(View.GONE);
                    tvPhotoStatus.setVisibility(View.GONE);
                    btnRemovePhoto.setVisibility(View.GONE);
                    Toast.makeText(this, "Photo will be removed when you save", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDateTimePicker() {
        Calendar calendar = Calendar.getInstance();

        // If editing and date is already set, use that date
        if (selectedDateTime != null) {
            calendar.setTime(selectedDateTime);
        }

        // Date picker
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    // Time picker
                    TimePickerDialog timePickerDialog = new TimePickerDialog(
                            this,
                            (timeView, hourOfDay, minute) -> {
                                calendar.set(year, month, dayOfMonth, hourOfDay, minute);
                                selectedDateTime = calendar.getTime();
                                etTime.setText(dateTimeFormat.format(selectedDateTime));
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                    );
                    timePickerDialog.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void showImagePickerDialog() {
        String[] options = {"Take Photo", "Choose from Gallery", "Cancel"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Photo");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openCamera();
            } else if (which == 1) {
                openGallery();
            } else {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void openCamera() {
        if (!imageUtils.hasCameraPermission()) {
            imageUtils.requestCameraPermission(this);
            return;
        }

        try {
            Intent cameraIntent = imageUtils.createCameraIntent(this);
            if (cameraIntent != null) {
                startActivityForResult(cameraIntent, ImageUtils.REQUEST_IMAGE_CAPTURE);
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error opening camera", Toast.LENGTH_SHORT).show();
        }
    }

    private void openGallery() {
        if (!imageUtils.hasStoragePermission()) {
            imageUtils.requestStoragePermission(this);
            return;
        }

        Intent galleryIntent = imageUtils.createGalleryIntent();
        startActivityForResult(galleryIntent, ImageUtils.REQUEST_IMAGE_PICK);
    }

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
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == ImageUtils.REQUEST_IMAGE_CAPTURE) {
                photoPath = imageUtils.getCurrentPhotoPath();
                if (photoPath != null) {
                    photoPath = imageUtils.compressAndSaveImage(photoPath);
                    imageUtils.loadImageIntoView(photoPath, ivPhoto);
                    ivPhoto.setVisibility(View.VISIBLE);
                    tvPhotoStatus.setVisibility(View.VISIBLE);
                    tvPhotoStatus.setText("Photo captured");
                    btnRemovePhoto.setVisibility(View.VISIBLE);
                }
            } else if (requestCode == ImageUtils.REQUEST_IMAGE_PICK) {
                if (data != null && data.getData() != null) {
                    Uri imageUri = data.getData();
                    photoPath = imageUtils.copyGalleryImageToAppStorage(imageUri);
                    if (photoPath != null) {
                        photoPath = imageUtils.compressAndSaveImage(photoPath);
                        imageUtils.loadImageIntoView(photoPath, ivPhoto);
                        ivPhoto.setVisibility(View.VISIBLE);
                        tvPhotoStatus.setVisibility(View.VISIBLE);
                        tvPhotoStatus.setText("Photo selected");
                        btnRemovePhoto.setVisibility(View.VISIBLE);
                    }
                }
            }
        }
    }

    private void saveObservation() {
        String observationText = etObservation.getText().toString().trim();
        String comments = etComments.getText().toString().trim();
        String type = spinnerType.getSelectedItem().toString();

        // Validate
        if (TextUtils.isEmpty(observationText)) {
            etObservation.setError("Observation is required");
            etObservation.requestFocus();
            return;
        }

        if (selectedDateTime == null) {
            Toast.makeText(this, "Please select date and time", Toast.LENGTH_SHORT).show();
            return;
        }

        if (isEditMode) {
            // Update existing observation
            currentObservation.setObservation(observationText);
            currentObservation.setObservationTime(selectedDateTime);
            currentObservation.setComments(comments);
            currentObservation.setObservationType(type);
            currentObservation.setPhotoUrl(photoPath);
            // Keep existing latitude/longitude if they exist

            int result = observationDAO.updateObservation(currentObservation);

            if (result > 0) {
                // Delete old photo if changed and not null
                if (originalPhotoPath != null &&
                        !originalPhotoPath.equals(photoPath) &&
                        !originalPhotoPath.isEmpty()) {
                    imageUtils.deleteImage(originalPhotoPath);
                }

                Toast.makeText(this, "Observation updated!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update observation", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Create new observation
            Observation observation = new Observation();
            observation.setHikeId(hikeId);
            observation.setUserId(sessionManager.getUserId());
            observation.setObservation(observationText);
            observation.setObservationTime(selectedDateTime);
            observation.setComments(comments);
            observation.setObservationType(type);
            observation.setPhotoUrl(photoPath);
            // Latitude and longitude can be set later if GPS is enabled

            long newObservationId = observationDAO.insertObservation(observation);

            if (newObservationId > 0) {
                Toast.makeText(this, "Observation saved!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save observation", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        // Only show delete menu in edit mode
        if (isEditMode) {
            getMenuInflater().inflate(R.menu.menu_delete, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        // Handle back button click
        if (id == android.R.id.home) {
            finish();
            return true;
        }

        // Handle delete action
        if (id == R.id.action_delete) {
            confirmDeleteObservation();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void confirmDeleteObservation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Observation")
                .setMessage("Are you sure you want to delete this observation?")
                .setPositiveButton("Delete", (dialog, which) -> deleteObservation())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteObservation() {
        int result = observationDAO.deleteObservation(observationId);

        if (result > 0) {
            // Delete the photo if it exists
            if (originalPhotoPath != null && !originalPhotoPath.isEmpty()) {
                imageUtils.deleteImage(originalPhotoPath);
            }

            Toast.makeText(this, "Observation deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete observation", Toast.LENGTH_SHORT).show();
        }
    }
}