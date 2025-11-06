package com.example.m_hike.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.m_hike.R;
import com.example.m_hike.database.DatabaseHelper;
import com.example.m_hike.database.HikeDAO;
import com.example.m_hike.models.Hike;
import com.example.m_hike.utils.ImageUtils;
import com.example.m_hike.utils.SessionManager;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * AddHikeActivity - Create new hike or edit existing hike
 */
public class AddHikeActivity extends AppCompatActivity {

    private EditText etName, etLocation, etDate, etLength, etDescription;
    private EditText etDuration, etElevation, etEquipment, etWeather;
    private Spinner spinnerDifficulty, spinnerTrailType;
    private RadioGroup rgParking;
    private Button btnSave, btnCancel;

    private SessionManager sessionManager;
    private HikeDAO hikeDAO;
    private ImageUtils imageUtils;
    private SimpleDateFormat dateFormat;
    private Date selectedDate;

    // Edit mode variables
    private boolean isEditMode = false;
    private int hikeId = -1;
    private Hike currentHike;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        setContentView(R.layout.activity_add_hike);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        // Initialize
        sessionManager = new SessionManager(this);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        hikeDAO = new HikeDAO(dbHelper);
        imageUtils = new ImageUtils(this);
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        // Initialize views
        initializeViews();
        setupSpinners();

        // Check if in edit mode
        Intent intent = getIntent();
        isEditMode = intent.getBooleanExtra("IS_EDIT_MODE", false);
        hikeId = intent.getIntExtra("HIKE_ID", -1);

        if (isEditMode && hikeId != -1) {
            setTitle("Edit Hike");
            btnSave.setText("Update");
            loadHikeData();
        } else {
            setTitle("Add New Hike");
        }

        // Set click listeners
        etDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveHike());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        etDescription = findViewById(R.id.etDescription);
        etDuration = findViewById(R.id.etDuration);
        etElevation = findViewById(R.id.etElevation);
        etEquipment = findViewById(R.id.etEquipment);
        etWeather = findViewById(R.id.etWeather);

        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        spinnerTrailType = findViewById(R.id.spinnerTrailType);
        rgParking = findViewById(R.id.rgParking);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupSpinners() {
        // Difficulty levels
        String[] difficulties = {"Easy", "Moderate", "Difficult", "Expert"};
        ArrayAdapter<String> difficultyAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, difficulties);
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(difficultyAdapter);

        // Trail types
        String[] trailTypes = {"Loop", "Out and back", "Point to point"};
        ArrayAdapter<String> trailAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, trailTypes);
        trailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTrailType.setAdapter(trailAdapter);
    }

    private void loadHikeData() {
        currentHike = hikeDAO.getHikeById(hikeId);

        if (currentHike == null) {
            Toast.makeText(this, "Failed to load hike data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Pre-fill form fields
        etName.setText(currentHike.getName());
        etLocation.setText(currentHike.getLocation());

        // Set date
        selectedDate = currentHike.getDate();
        etDate.setText(dateFormat.format(selectedDate));

        // Set length
        etLength.setText(String.valueOf(currentHike.getLength()));

        // Set description
        if (currentHike.getDescription() != null) {
            etDescription.setText(currentHike.getDescription());
        }

        // Set duration
        if (currentHike.getEstimatedDuration() != null) {
            etDuration.setText(currentHike.getEstimatedDuration());
        }

        // Set elevation
        if (currentHike.getElevationGain() != null) {
            etElevation.setText(String.valueOf(currentHike.getElevationGain()));
        }

        // Set equipment
        if (currentHike.getEquipmentNeeded() != null) {
            etEquipment.setText(currentHike.getEquipmentNeeded());
        }

        // Set weather
        if (currentHike.getWeatherConditions() != null) {
            etWeather.setText(currentHike.getWeatherConditions());
        }

        // Set difficulty spinner
        String difficulty = currentHike.getDifficultyLevel();
        String[] difficulties = {"Easy", "Moderate", "Difficult", "Expert"};
        for (int i = 0; i < difficulties.length; i++) {
            if (difficulties[i].equals(difficulty)) {
                spinnerDifficulty.setSelection(i);
                break;
            }
        }

        // Set trail type spinner
        String trailType = currentHike.getTrailType();
        String[] trailTypes = {"Loop", "Out and back", "Point to point"};
        for (int i = 0; i < trailTypes.length; i++) {
            if (trailTypes[i].equals(trailType)) {
                spinnerTrailType.setSelection(i);
                break;
            }
        }

        // Set parking radio button
        if (currentHike.isParkingAvailable()) {
            rgParking.check(R.id.rbParkingYes);
        } else {
            rgParking.check(R.id.rbParkingNo);
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        // If editing and date is already set, use that date
        if (selectedDate != null) {
            calendar.setTime(selectedDate);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    selectedDate = calendar.getTime();
                    etDate.setText(dateFormat.format(selectedDate));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void saveHike() {
        // Get values
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String lengthStr = etLength.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String duration = etDuration.getText().toString().trim();
        String elevationStr = etElevation.getText().toString().trim();
        String equipment = etEquipment.getText().toString().trim();
        String weather = etWeather.getText().toString().trim();

        String difficulty = spinnerDifficulty.getSelectedItem().toString();
        String trailType = spinnerTrailType.getSelectedItem().toString();
        boolean parkingAvailable = rgParking.getCheckedRadioButtonId() == R.id.rbParkingYes;

        // Validate required fields
        if (TextUtils.isEmpty(name)) {
            etName.setError("Hike name is required");
            etName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(location)) {
            etLocation.setError("Location is required");
            etLocation.requestFocus();
            return;
        }

        if (selectedDate == null) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            etDate.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(lengthStr)) {
            etLength.setError("Length is required");
            etLength.requestFocus();
            return;
        }

        double length;
        try {
            length = Double.parseDouble(lengthStr);
            if (length <= 0) {
                etLength.setError("Length must be greater than 0");
                etLength.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etLength.setError("Invalid length");
            etLength.requestFocus();
            return;
        }

        // Parse optional elevation
        Integer elevation = null;
        if (!TextUtils.isEmpty(elevationStr)) {
            try {
                elevation = Integer.parseInt(elevationStr);
            } catch (NumberFormatException e) {
                etElevation.setError("Invalid elevation");
                etElevation.requestFocus();
                return;
            }
        }

        if (isEditMode) {
            // Update existing hike
            currentHike.setName(name);
            currentHike.setLocation(location);
            currentHike.setDate(selectedDate);
            currentHike.setParkingAvailable(parkingAvailable);
            currentHike.setLength(length);
            currentHike.setDifficultyLevel(difficulty);
            currentHike.setDescription(description);
            currentHike.setEstimatedDuration(duration);
            currentHike.setElevationGain(elevation);
            currentHike.setTrailType(trailType);
            currentHike.setEquipmentNeeded(equipment);
            currentHike.setWeatherConditions(weather);

            int result = hikeDAO.updateHike(currentHike);

            if (result > 0) {
                Toast.makeText(this, "Hike updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update hike", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Create new hike
            Hike hike = new Hike();
            hike.setUserId(sessionManager.getUserId());
            hike.setName(name);
            hike.setLocation(location);
            hike.setDate(selectedDate);
            hike.setParkingAvailable(parkingAvailable);
            hike.setLength(length);
            hike.setDifficultyLevel(difficulty);
            hike.setDescription(description);
            hike.setEstimatedDuration(duration);
            hike.setElevationGain(elevation);
            hike.setTrailType(trailType);
            hike.setEquipmentNeeded(equipment);
            hike.setWeatherConditions(weather);

            long newHikeId = hikeDAO.insertHike(hike);

            if (newHikeId > 0) {
                Toast.makeText(this, "Hike saved successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save hike", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        // Handle back button click
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}