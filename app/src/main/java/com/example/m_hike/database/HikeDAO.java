package com.example.m_hike.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.m_hike.models.Hike;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HikeDAO {
    private DatabaseHelper dbHelper;
    private SimpleDateFormat dateFormat;

    public HikeDAO(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    }

    // Insert new hike
    public long insertHike(Hike hike) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("user_id", hike.getUserId());
        values.put("name", hike.getName());
        values.put("location", hike.getLocation());
        values.put("date", dateFormat.format(hike.getDate()));
        values.put("parking_available", hike.isParkingAvailable() ? 1 : 0);
        values.put("length", hike.getLength());
        values.put("difficulty_level", hike.getDifficultyLevel());
        values.put("description", hike.getDescription());
        values.put("estimated_duration", hike.getEstimatedDuration());
        values.put("elevation_gain", hike.getElevationGain());
        values.put("trail_type", hike.getTrailType());
        values.put("equipment_needed", hike.getEquipmentNeeded());
        values.put("weather_conditions", hike.getWeatherConditions());

        return db.insert("hikes", null, values);
    }

    // Get all hikes (from all users) with user information
    public List<Hike> getAllHikes() {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // ✅ FIXED JOIN: u.id instead of u.user_id
        String query = "SELECT h.*, u.username, u.avatar, u.email " +
                "FROM hikes h " +
                "LEFT JOIN users u ON h.user_id = u.id " +
                "ORDER BY h.date DESC";

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Hike hike = extractHikeFromCursor(cursor, true);
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return hikeList;
    }

    // Get hikes by specific user
    public List<Hike> getHikesByUser(int userId) {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // ✅ FIXED JOIN
        String query = "SELECT h.*, u.username, u.avatar, u.email " +
                "FROM hikes h " +
                "LEFT JOIN users u ON h.user_id = u.id " +
                "WHERE h.user_id = ? " +
                "ORDER BY h.date DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                Hike hike = extractHikeFromCursor(cursor, true);
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return hikeList;
    }

    // Get single hike by ID with user information
    public Hike getHikeById(int hikeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // ✅ FIXED JOIN
        String query = "SELECT h.*, u.username, u.avatar, u.email " +
                "FROM hikes h " +
                "LEFT JOIN users u ON h.user_id = u.id " +
                "WHERE h.id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(hikeId)});
        Hike hike = null;
        if (cursor.moveToFirst()) {
            hike = extractHikeFromCursor(cursor, true);
        }
        cursor.close();
        return hike;
    }

    // Update hike
    public int updateHike(Hike hike) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("name", hike.getName());
        values.put("location", hike.getLocation());
        values.put("date", dateFormat.format(hike.getDate()));
        values.put("parking_available", hike.isParkingAvailable() ? 1 : 0);
        values.put("length", hike.getLength());
        values.put("difficulty_level", hike.getDifficultyLevel());
        values.put("description", hike.getDescription());
        values.put("estimated_duration", hike.getEstimatedDuration());
        values.put("elevation_gain", hike.getElevationGain());
        values.put("trail_type", hike.getTrailType());
        values.put("equipment_needed", hike.getEquipmentNeeded());
        values.put("weather_conditions", hike.getWeatherConditions());
        values.put("updated_at", dateFormat.format(new Date()));

        return db.update("hikes", values, "id = ?",
                new String[]{String.valueOf(hike.getHikeId())});
    }

    // Delete hike
    public int deleteHike(int hikeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.delete("observations", "hike_id = ?", new String[]{String.valueOf(hikeId)});
        return db.delete("hikes", "id = ?", new String[]{String.valueOf(hikeId)});
    }

    // Search hikes by name or location
    public List<Hike> searchHikes(String searchQuery) {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // ✅ FIXED JOIN
        String query = "SELECT h.*, u.username, u.avatar, u.email " +
                "FROM hikes h " +
                "LEFT JOIN users u ON h.user_id = u.id " +
                "WHERE h.name LIKE ? OR h.location LIKE ? " +
                "ORDER BY h.date DESC";

        String searchPattern = "%" + searchQuery + "%";
        Cursor cursor = db.rawQuery(query, new String[]{searchPattern, searchPattern});
        if (cursor.moveToFirst()) {
            do {
                Hike hike = extractHikeFromCursor(cursor, true);
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return hikeList;
    }

    // Helper method
    private Hike extractHikeFromCursor(Cursor cursor, boolean includeUserInfo) {
        Hike hike = new Hike();

        hike.setHikeId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        hike.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        hike.setName(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        hike.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));

        try {
            String dateStr = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            hike.setDate(dateFormat.parse(dateStr));
        } catch (Exception e) {
            hike.setDate(new Date());
        }

        hike.setParkingAvailable(cursor.getInt(cursor.getColumnIndexOrThrow("parking_available")) == 1);
        hike.setLength(cursor.getDouble(cursor.getColumnIndexOrThrow("length")));
        hike.setDifficultyLevel(cursor.getString(cursor.getColumnIndexOrThrow("difficulty_level")));
        hike.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
        hike.setEstimatedDuration(cursor.getString(cursor.getColumnIndexOrThrow("estimated_duration")));

        if (!cursor.isNull(cursor.getColumnIndexOrThrow("elevation_gain"))) {
            hike.setElevationGain(cursor.getInt(cursor.getColumnIndexOrThrow("elevation_gain")));
        }

        hike.setTrailType(cursor.getString(cursor.getColumnIndexOrThrow("trail_type")));
        hike.setEquipmentNeeded(cursor.getString(cursor.getColumnIndexOrThrow("equipment_needed")));
        hike.setWeatherConditions(cursor.getString(cursor.getColumnIndexOrThrow("weather_conditions")));

        if (includeUserInfo) {
            int usernameIndex = cursor.getColumnIndex("username");
            int avatarIndex = cursor.getColumnIndex("avatar");
            int emailIndex = cursor.getColumnIndex("email");

            if (usernameIndex != -1 && !cursor.isNull(usernameIndex)) {
                hike.setUsername(cursor.getString(usernameIndex));
            }
            if (avatarIndex != -1 && !cursor.isNull(avatarIndex)) {
                hike.setUserAvatar(cursor.getString(avatarIndex));
            }
            if (emailIndex != -1 && !cursor.isNull(emailIndex)) {
                hike.setUserEmail(cursor.getString(emailIndex));
            }
        }

        return hike;
    }

    // Get hike count for a user
    public int getHikeCountByUser(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM hikes WHERE user_id = ?",
                new String[]{String.valueOf(userId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}
