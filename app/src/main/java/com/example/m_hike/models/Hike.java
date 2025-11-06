package com.example.m_hike.models;

import java.util.Date;

public class Hike {
    private int hikeId;
    private int userId; // Owner of the hike
    private String name;
    private String location;
    private Date date;
    private boolean parkingAvailable;
    private double length;
    private String difficultyLevel; // Easy, Moderate, Difficult, Expert
    private String description;

    // Additional fields
    private String estimatedDuration;
    private Integer elevationGain;
    private String trailType; // Loop, Out and back, Point to point
    private String equipmentNeeded;
    private String weatherConditions;

    private Date createdAt;
    private Date updatedAt;

    // User information (for display purposes - not stored in hikes table)
    private String username;
    private String userAvatar;
    private String userEmail;

    // Constructors
    public Hike() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }

    public Hike(int userId, String name, String location, Date date,
                boolean parkingAvailable, double length, String difficultyLevel, String trailType) {
        this();
        this.userId = userId;
        this.name = name;
        this.location = location;
        this.date = date;
        this.parkingAvailable = parkingAvailable;
        this.length = length;
        this.difficultyLevel = difficultyLevel;
        this.trailType = trailType;
    }

    // Full constructor
    public Hike(int hikeId, int userId, String name, String location, Date date,
                boolean parkingAvailable, double length, String difficultyLevel,
                String description, String estimatedDuration, Integer elevationGain,
                String trailType, String equipmentNeeded, String weatherConditions,
                Date createdAt, Date updatedAt) {
        this.hikeId = hikeId;
        this.userId = userId;
        this.name = name;
        this.location = location;
        this.date = date;
        this.parkingAvailable = parkingAvailable;
        this.length = length;
        this.difficultyLevel = difficultyLevel;
        this.description = description;
        this.estimatedDuration = estimatedDuration;
        this.elevationGain = elevationGain;
        this.trailType = trailType;
        this.equipmentNeeded = equipmentNeeded;
        this.weatherConditions = weatherConditions;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public boolean isParkingAvailable() {
        return parkingAvailable;
    }

    public void setParkingAvailable(boolean parkingAvailable) {
        this.parkingAvailable = parkingAvailable;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(String estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    public Integer getElevationGain() {
        return elevationGain;
    }

    public void setElevationGain(Integer elevationGain) {
        this.elevationGain = elevationGain;
    }

    public String getTrailType() {
        return trailType;
    }

    public void setTrailType(String trailType) {
        this.trailType = trailType;
    }

    public String getEquipmentNeeded() {
        return equipmentNeeded;
    }

    public void setEquipmentNeeded(String equipmentNeeded) {
        this.equipmentNeeded = equipmentNeeded;
    }

    public String getWeatherConditions() {
        return weatherConditions;
    }

    public void setWeatherConditions(String weatherConditions) {
        this.weatherConditions = weatherConditions;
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
        return name != null && !name.trim().isEmpty() &&
                location != null && !location.trim().isEmpty() &&
                date != null &&
                length > 0 &&
                difficultyLevel != null && !difficultyLevel.trim().isEmpty() &&
                trailType != null && !trailType.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "Hike{" +
                "hikeId=" + hikeId +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", date=" + date +
                ", parkingAvailable=" + parkingAvailable +
                ", length=" + length +
                ", difficultyLevel='" + difficultyLevel + '\'' +
                ", trailType='" + trailType + '\'' +
                '}';
    }
}