package com.example.m_hike.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.m_hike.R;
import com.example.m_hike.adapters.HikeAdapter;
import com.example.m_hike.database.DatabaseHelper;
import com.example.m_hike.database.HikeDAO;
import com.example.m_hike.models.Hike;

import java.util.ArrayList;
import java.util.List;

/**
 * SearchHikeActivity - Search for hikes by name or location
 */
public class SearchHikeActivity extends AppCompatActivity implements HikeAdapter.OnHikeClickListener {

    private EditText etSearch;
    private ImageView ivClearSearch;
    private RecyclerView recyclerViewResults;
    private TextView tvEmptyState, tvResultCount;

    private HikeDAO hikeDAO;
    private HikeAdapter adapter;
    private List<Hike> searchResults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_hike);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Search Hikes");
        }

        // Initialize database
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(this);
        hikeDAO = new HikeDAO(dbHelper);

        // Initialize views
        initializeViews();

        // Setup search functionality
        setupSearch();

        // Load all hikes initially
        loadAllHikes();
    }

    private void initializeViews() {
        etSearch = findViewById(R.id.etSearch);
        ivClearSearch = findViewById(R.id.ivClearSearch);
        recyclerViewResults = findViewById(R.id.recyclerViewResults);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvResultCount = findViewById(R.id.tvResultCount);

        // Setup RecyclerView
        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this));
        searchResults = new ArrayList<>();
        adapter = new HikeAdapter(searchResults, this);
        recyclerViewResults.setAdapter(adapter);

        // Clear search button
        ivClearSearch.setOnClickListener(v -> {
            etSearch.setText("");
            etSearch.requestFocus();
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not needed
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Show/hide clear button
                if (s.length() > 0) {
                    ivClearSearch.setVisibility(View.VISIBLE);
                } else {
                    ivClearSearch.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().trim();
                performSearch(query);
            }
        });

        // Request focus on search field
        etSearch.requestFocus();
    }

    private void loadAllHikes() {
        searchResults = hikeDAO.getAllHikes();
        updateResults(searchResults);
    }

    private void performSearch(String query) {
        if (query.isEmpty()) {
            // If search is empty, show all hikes
            loadAllHikes();
        } else {
            // Search for hikes matching the query
            searchResults = hikeDAO.searchHikes(query);
            updateResults(searchResults);
        }
    }

    private void updateResults(List<Hike> results) {
        adapter.updateHikes(results);

        // Update result count and empty state
        if (results.isEmpty()) {
            recyclerViewResults.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            tvResultCount.setVisibility(View.GONE);

            String searchText = etSearch.getText().toString().trim();
            if (searchText.isEmpty()) {
                tvEmptyState.setText("No hikes found.\nCreate your first hike!");
            } else {
                tvEmptyState.setText("No hikes found for \"" + searchText + "\"");
            }
        } else {
            recyclerViewResults.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            tvResultCount.setVisibility(View.VISIBLE);

            String resultText = results.size() == 1 ?
                    "1 hike found" :
                    results.size() + " hikes found";
            tvResultCount.setText(resultText);
        }
    }

    @Override
    public void onHikeClick(Hike hike) {
        Intent intent = new Intent(SearchHikeActivity.this, HikeDetailsActivity.class);
        intent.putExtra("HIKE_ID", hike.getHikeId());
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh search results when returning to activity
        String query = etSearch.getText().toString().trim();
        performSearch(query);
    }
}