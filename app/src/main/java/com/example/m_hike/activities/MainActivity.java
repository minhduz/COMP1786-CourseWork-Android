package com.example.m_hike.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.m_hike.R;
import com.example.m_hike.adapters.HikeAdapter;
import com.example.m_hike.database.DatabaseHelper;
import com.example.m_hike.database.HikeDAO;
import com.example.m_hike.models.Hike;
import com.example.m_hike.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity - Displays list of user's hikes
 */
public class MainActivity extends AppCompatActivity implements HikeAdapter.OnHikeClickListener {

    private RecyclerView recyclerView;
    private HikeAdapter adapter;
    private FloatingActionButton fabAddHike;
    private TextView tvEmptyState;

    private SessionManager sessionManager;
    private HikeDAO hikeDAO;
    private List<Hike> hikeList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        sessionManager = new SessionManager(this);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Initialize database
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        hikeDAO = new HikeDAO(dbHelper);

        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewHikes);
        fabAddHike = findViewById(R.id.fabAddHike);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        hikeList = new ArrayList<>();
        adapter = new HikeAdapter(hikeList, this);
        recyclerView.setAdapter(adapter);

        // FAB click listener
        fabAddHike.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddHikeActivity.class);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }

    private void loadHikes() {
        int userId = sessionManager.getUserId();
        hikeList = hikeDAO.getAllHikes();
        adapter.updateHikes(hikeList);

        // Show/hide empty state
        if (hikeList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onHikeClick(Hike hike) {
        Intent intent = new Intent(MainActivity.this, HikeDetailsActivity.class);
        intent.putExtra("HIKE_ID", hike.getHikeId());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_search) {
            Intent intent = new Intent(MainActivity.this, SearchHikeActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_user) {
            Intent intent = new Intent(MainActivity.this, UserActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        sessionManager.logout();
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}