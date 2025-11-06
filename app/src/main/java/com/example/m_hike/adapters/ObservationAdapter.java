package com.example.m_hike.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.m_hike.R;
import com.example.m_hike.models.Observation;
import com.example.m_hike.utils.ImageUtils;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ObservationAdapter extends RecyclerView.Adapter<ObservationAdapter.ObservationViewHolder> {

    private List<Observation> observations;
    private OnObservationClickListener listener;
    private SimpleDateFormat dateTimeFormat;

    public interface OnObservationClickListener {
        void onObservationClick(Observation observation);
    }

    public ObservationAdapter(List<Observation> observations, OnObservationClickListener listener) {
        this.observations = observations;
        this.listener = listener;
        this.dateTimeFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    @NonNull
    @Override
    public ObservationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_observation, parent, false);
        return new ObservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ObservationViewHolder holder, int position) {
        Observation observation = observations.get(position);

        // Set observation text
        holder.tvObservation.setText(observation.getObservation());

        // Set user info if available
        if (observation.hasUserInfo()) {
            holder.tvObservationUser.setText(observation.getUsername());
            holder.tvObservationUser.setVisibility(View.VISIBLE);
        } else {
            holder.tvObservationUser.setVisibility(View.GONE);
        }

        // Set time
        holder.tvObservationTime.setText(dateTimeFormat.format(observation.getObservationTime()));

        // Set type
        if (observation.getObservationType() != null && !observation.getObservationType().isEmpty()) {
            holder.tvObservationType.setText(observation.getObservationType());
            holder.tvObservationType.setVisibility(View.VISIBLE);
        } else {
            holder.tvObservationType.setVisibility(View.GONE);
        }

        // Set comments
        if (observation.getComments() != null && !observation.getComments().isEmpty()) {
            holder.tvComments.setText(observation.getComments());
            holder.tvComments.setVisibility(View.VISIBLE);
        } else {
            holder.tvComments.setVisibility(View.GONE);
        }

        // Set photo if available
        if (observation.getPhotoUrl() != null && !observation.getPhotoUrl().isEmpty()) {
            ImageUtils imageUtils = new ImageUtils(holder.itemView.getContext());
            imageUtils.loadImageIntoView(observation.getPhotoUrl(), holder.ivObservationPhoto);
            holder.ivObservationPhoto.setVisibility(View.VISIBLE);
        } else {
            holder.ivObservationPhoto.setVisibility(View.GONE);
        }

        // Set click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onObservationClick(observation);
            }
        });
    }

    @Override
    public int getItemCount() {
        return observations.size();
    }

    public void updateObservations(List<Observation> newObservations) {
        this.observations.clear();
        this.observations.addAll(newObservations);
        notifyDataSetChanged();
    }


    static class ObservationViewHolder extends RecyclerView.ViewHolder {
        TextView tvObservation, tvObservationTime, tvComments, tvObservationType, tvObservationUser;
        ImageView ivObservationPhoto;

        public ObservationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvObservation = itemView.findViewById(R.id.tvObservation);
            tvObservationTime = itemView.findViewById(R.id.tvObservationTime);
            tvComments = itemView.findViewById(R.id.tvComments);
            tvObservationType = itemView.findViewById(R.id.tvObservationType);
            tvObservationUser = itemView.findViewById(R.id.tvObservationUser);
            ivObservationPhoto = itemView.findViewById(R.id.ivObservationPhoto);
        }
    }
}