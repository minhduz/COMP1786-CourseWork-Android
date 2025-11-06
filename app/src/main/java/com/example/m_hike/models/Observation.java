package com.example.m_hike.models;

import java.util.Date;

public class Observation {
    private int observationId;
    private int hikeId;
    private int userId; // Owner of the observation
    private String observation;
    private Date observationTime;
    private String comments;
    private String observationType; // Wildlife, Vegetation, Weather, Trail Condition, Other
    private String photoUrl;
    private Double latitude;
    private Double longitude;
    private Date createdAt;
    private Date updatedAt;

    // User information (for display purposes - not stored in observations table)
    private String username;
    private String userAvatar;
    private String userEmail;

    // Constructors
    public Observation() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.observationTime = new Date(); // Default to current time
    }

    public Observation(int hikeId, int userId, String observation, Date observationTime) {
        this();
        this.hikeId = hikeId;
        this.userId = userId;
        this.observation = observation;
        this.observationTime = observationTime;
    }

    // Full constructor
    public Observation(int observationId, int hikeId, int userId, String observation,
                       Date observationTime, String comments, String observationType,
                       String photoUrl, Double latitude, Double longitude,
                       Date createdAt, Date updatedAt) {
        this.observationId = observationId;
        this.hikeId = hikeId;
        this.userId = userId;
        this.observation = observation;
        this.observationTime = observationTime;
        this.comments = comments;
        this.observationType = observationType;
        this.photoUrl = photoUrl;
        this.latitude = latitude;
        this.longitude = longitude;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public int getObservationId() {
        return observationId;
    }

    public void setObservationId(int observationId) {
        this.observationId = observationId;
    }

    public int getHikeId() {
        return hikeId;
    }

    public void setHikeId(int hikeId) {
        this.hikeId = hikeId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public Date getObservationTime() {
        return observationTime;
    }

    public void setObservationTime(Date observationTime) {
        this.observationTime = observationTime;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getObservationType() {
        return observationType;
    }

    public void setObservationType(String observationType) {
        this.observationType = observationType;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    // User info getters and setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    // Helper method to check if user info is loaded
    public boolean hasUserInfo() {
        return username != null && !username.isEmpty();
    }

    // Validation methods
    public boolean isValid() {
        return observation != null && !observation.trim().isEmpty() &&
                observationTime != null;
    }

    public boolean hasLocation() {
        return latitude != null && longitude != null;
    }

    @Override
    public String toString() {
        return "Observation{" +
                "observationId=" + observationId +
                ", hikeId=" + hikeId +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", observation='" + observation + '\'' +
                ", observationTime=" + observationTime +
                ", observationType='" + observationType + '\'' +
                '}';
    }
}