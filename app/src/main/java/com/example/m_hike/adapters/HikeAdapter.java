package com.example.m_hike.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.m_hike.R;
import com.example.m_hike.models.Hike;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * HikeAdapter - RecyclerView adapter for displaying hikes
 */
public class HikeAdapter extends RecyclerView.Adapter<HikeAdapter.HikeViewHolder> {

    private List<Hike> hikes;
    private OnHikeClickListener listener;
    private SimpleDateFormat dateFormat;

    public interface OnHikeClickListener {
        void onHikeClick(Hike hike);
    }

    public HikeAdapter(List<Hike> hikes, OnHikeClickListener listener) {
        this.hikes = hikes;
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    }

    @NonNull
    @Override
    public HikeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_hike, parent, false);
        return new HikeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HikeViewHolder holder, int position) {
        Hike hike = hikes.get(position);

        holder.tvHikeName.setText(hike.getName());
        holder.tvLocation.setText(hike.getLocation());
        holder.tvDate.setText(dateFormat.format(hike.getDate()));
        holder.tvLength.setText(String.format(Locale.getDefault(), "%.1f km", hike.getLength()));
        holder.tvDifficulty.setText(hike.getDifficultyLevel());

        // Set difficulty color
        int difficultyColor;
        switch (hike.getDifficultyLevel()) {
            case "Easy":
                difficultyColor = 0xFF4CAF50; // Green
                break;
            case "Moderate":
                difficultyColor = 0xFFFF9800; // Orange
                break;
            case "Difficult":
            case "Expert":
                difficultyColor = 0xFFF44336; // Red
                break;
            default:
                difficultyColor = 0xFF757575; // Gray
        }
        holder.tvDifficulty.setTextColor(difficultyColor);

        // Click listener
        holder.cardView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHikeClick(hike);
            }
        });
    }

    @Override
    public int getItemCount() {
        return hikes.size();
    }

    public void updateHikes(List<Hike> newHikes) {
        this.hikes = newHikes;
        notifyDataSetChanged();
    }

    static class HikeViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvHikeName, tvLocation, tvDate, tvLength, tvDifficulty;

        HikeViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvHikeName = itemView.findViewById(R.id.tvHikeName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvLength = itemView.findViewById(R.id.tvLength);
            tvDifficulty = itemView.findViewById(R.id.tvDifficulty);
        }
    }
}