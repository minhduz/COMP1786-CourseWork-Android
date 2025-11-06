package com.example.m_hike.activities;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.m_hike.R;
import com.example.m_hike.adapters.ObservationAdapter;
import com.example.m_hike.database.DatabaseHelper;
import com.example.m_hike.database.HikeDAO;
import com.example.m_hike.database.ObservationDAO;
import com.example.m_hike.models.Hike;
import com.example.m_hike.models.Observation;
import com.example.m_hike.utils.SessionManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * HikeDetailsActivity - Display hike details and observations
 */
public class HikeDetailsActivity extends AppCompatActivity implements ObservationAdapter.OnObservationClickListener {

    private TextView tvName, tvLocation, tvDate, tvLength, tvDifficulty;
    private TextView tvParking, tvTrailType, tvDuration, tvElevation;
    private TextView tvDescription, tvEquipment, tvWeather;
    private TextView tvObservationsTitle, tvEmptyObservations, tvCreator;
    private LinearLayout layoutCreatorInfo;
    private RecyclerView recyclerViewObservations;
    private FloatingActionButton fabAddObservation;

    private SessionManager sessionManager;
    private HikeDAO hikeDAO;
    private ObservationDAO observationDAO;
    private ObservationAdapter adapter;

    private Hike currentHike;
    private int hikeId;
    private List<Observation> observationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_details);

        sessionManager = new SessionManager(this);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        hikeDAO = new HikeDAO(dbHelper);
        observationDAO = new ObservationDAO(dbHelper);

        // Get hike ID from intent
        hikeId = getIntent().getIntExtra("HIKE_ID", -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Error loading hike", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initializeViews();

        // Setup RecyclerView
        recyclerViewObservations.setLayoutManager(new LinearLayoutManager(this));
        observationList = new ArrayList<>();
        adapter = new ObservationAdapter(observationList, this);
        recyclerViewObservations.setAdapter(adapter);

        // FAB click listener
        fabAddObservation.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailsActivity.this, AddObservationActivity.class);
            intent.putExtra("HIKE_ID", hikeId);
            startActivity(intent);
        });

        // Enable back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        loadHikeDetails();
    }

    private void initializeViews() {
        tvName = findViewById(R.id.tvName);
        tvLocation = findViewById(R.id.tvLocation);
        tvDate = findViewById(R.id.tvDate);
        tvLength = findViewById(R.id.tvLength);
        tvDifficulty = findViewById(R.id.tvDifficulty);
        tvParking = findViewById(R.id.tvParking);
        tvTrailType = findViewById(R.id.tvTrailType);
        tvDuration = findViewById(R.id.tvDuration);
        tvElevation = findViewById(R.id.tvElevation);
        tvDescription = findViewById(R.id.tvDescription);
        tvEquipment = findViewById(R.id.tvEquipment);
        tvWeather = findViewById(R.id.tvWeather);
        tvObservationsTitle = findViewById(R.id.tvObservationsTitle);
        tvEmptyObservations = findViewById(R.id.tvEmptyObservations);
        tvCreator = findViewById(R.id.tvCreator);
        layoutCreatorInfo = findViewById(R.id.layoutCreatorInfo);
        recyclerViewObservations = findViewById(R.id.recyclerViewObservations);
        fabAddObservation = findViewById(R.id.fabAddObservation);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeDetails();
        loadObservations();
    }

    @SuppressLint("SetTextI18n")
    private void loadHikeDetails() {
        currentHike = hikeDAO.getHikeById(hikeId);

        if (currentHike == null) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Display hike details
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

        tvName.setText(currentHike.getName());

        // Show creator information if available
        if (currentHike.hasUserInfo()) {
            tvCreator.setText(currentHike.getUsername());
            layoutCreatorInfo.setVisibility(View.VISIBLE);
        } else {
            layoutCreatorInfo.setVisibility(View.GONE);
        }

        tvLocation.setText(currentHike.getLocation());
        tvDate.setText(dateFormat.format(currentHike.getDate()));
        tvLength.setText("Length: " + String.format(Locale.getDefault(), "%.1f km", currentHike.getLength()));
        tvDifficulty.setText("Difficulty: " + currentHike.getDifficultyLevel());
        tvParking.setText("Parking: " + (currentHike.isParkingAvailable() ? "Yes" : "No"));
        tvTrailType.setText("Trail Type: " + currentHike.getTrailType());

        // Duration with label
        tvDuration.setText("Duration: " +
                (currentHike.getEstimatedDuration() != null && !currentHike.getEstimatedDuration().isEmpty()
                        ? currentHike.getEstimatedDuration()
                        : "N/A"));

        // Elevation with label
        tvElevation.setText("Elevation: " +
                (currentHike.getElevationGain() != null
                        ? String.format(Locale.getDefault(), "%d m", currentHike.getElevationGain())
                        : "N/A"));

        // Description
        if (currentHike.getDescription() != null && !currentHike.getDescription().isEmpty()) {
            tvDescription.setText(currentHike.getDescription());
        } else {
            tvDescription.setText("No description");
        }

        // Equipment
        if (currentHike.getEquipmentNeeded() != null && !currentHike.getEquipmentNeeded().isEmpty()) {
            tvEquipment.setText(currentHike.getEquipmentNeeded());
        } else {
            tvEquipment.setText("None specified");
        }

        // Weather
        if (currentHike.getWeatherConditions() != null && !currentHike.getWeatherConditions().isEmpty()) {
            tvWeather.setText(currentHike.getWeatherConditions());
        } else {
            tvWeather.setText("N/A");
        }

        setTitle(currentHike.getName());
    }

    private void loadObservations() {
        List<Observation> latestList = observationDAO.getObservationsByHike(hikeId);
        adapter.updateObservations(latestList);

        if (latestList.isEmpty()) {
            recyclerViewObservations.setVisibility(View.GONE);
            tvEmptyObservations.setVisibility(View.VISIBLE);
        } else {
            recyclerViewObservations.setVisibility(View.VISIBLE);
            tvEmptyObservations.setVisibility(View.GONE);
        }

        tvObservationsTitle.setText(
                String.format(Locale.getDefault(), "Observations (%d)", latestList.size())
        );
    }

    @Override
    public void onObservationClick(Observation observation) {
        // Check if user is the owner of this observation
        if (observation.getUserId() == sessionManager.getUserId()) {
            // User owns this observation - open in edit mode
            Intent intent = new Intent(this, AddObservationActivity.class);
            intent.putExtra("HIKE_ID", hikeId);
            intent.putExtra("OBSERVATION_ID", observation.getObservationId());
            intent.putExtra("IS_EDIT_MODE", true);
            startActivity(intent);
        } else {
            // User doesn't own this observation - just show a preview
            showObservationDetailsDialog(observation);
        }
    }

    private void showObservationDetailsDialog(Observation observation) {
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());

        StringBuilder details = new StringBuilder();
        details.append("Type: ").append(observation.getObservationType()).append("\n\n");
        details.append("Time: ").append(dateTimeFormat.format(observation.getObservationTime())).append("\n\n");
        details.append("Observation: ").append(observation.getObservation()).append("\n");

        if (observation.getComments() != null && !observation.getComments().isEmpty()) {
            details.append("\nComments: ").append(observation.getComments());
        }

        if (observation.hasUserInfo()) {
            details.append("\n\nBy: ").append(observation.getUsername());
        }

        new AlertDialog.Builder(this)
                .setTitle("Observation Details")
                .setMessage(details.toString())
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Only show menu if user is the owner
        if (currentHike != null && currentHike.getUserId() == sessionManager.getUserId()) {
            getMenuInflater().inflate(R.menu.menu_hike_details, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_edit) {
            // ✅ Open AddHikeActivity in edit mode
            Intent intent = new Intent(this, AddHikeActivity.class);
            intent.putExtra("HIKE_ID", hikeId);
            intent.putExtra("IS_EDIT_MODE", true);
            startActivity(intent);
            return true;
        }

        if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Hike")
                .setMessage("Are you sure you want to delete this hike? All observations will also be deleted.")
                .setPositiveButton("Delete", (dialog, which) -> deleteHike())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteHike() {
        int result = hikeDAO.deleteHike(hikeId);

        if (result > 0) {
            Toast.makeText(this, "Hike deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete hike", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}