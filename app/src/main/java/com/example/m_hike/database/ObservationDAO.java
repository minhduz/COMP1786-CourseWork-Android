package com.example.m_hike.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.m_hike.models.Observation;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ObservationDAO {
    private DatabaseHelper dbHelper;
    private SimpleDateFormat dateTimeFormat;

    public ObservationDAO(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
        this.dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    }

    // Insert new observation
    public long insertObservation(Observation observation) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("hike_id", observation.getHikeId());
        values.put("user_id", observation.getUserId());
        values.put("observation", observation.getObservation());
        values.put("observation_time", dateTimeFormat.format(observation.getObservationTime()));
        values.put("comments", observation.getComments());
        values.put("observation_type", observation.getObservationType());
        values.put("photo_url", observation.getPhotoUrl());
        values.put("latitude", observation.getLatitude());
        values.put("longitude", observation.getLongitude());

        return db.insert("observations", null, values);
    }

    // Get all observations for a specific hike with user information
    public List<Observation> getObservationsByHike(int hikeId) {
        List<Observation> observationList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT o.*, u.username, u.avatar, u.email " +
                "FROM observations o " +
                "LEFT JOIN users u ON o.user_id = u.id " +  // ✅ FIXED
                "WHERE o.hike_id = ? " +
                "ORDER BY o.observation_time DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(hikeId)});

        if (cursor.moveToFirst()) {
            do {
                Observation observation = extractObservationFromCursor(cursor, true);
                observationList.add(observation);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return observationList;
    }

    // Get observations by user
    public List<Observation> getObservationsByUser(int userId) {
        List<Observation> observationList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT o.*, u.username, u.avatar, u.email " +
                "FROM observations o " +
                "LEFT JOIN users u ON o.user_id = u.id " +
                "WHERE o.user_id = ? " +
                "ORDER BY o.observation_time DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Observation observation = extractObservationFromCursor(cursor, true);
                observationList.add(observation);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return observationList;
    }

    // Get single observation by ID
    public Observation getObservationById(int observationId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT o.*, u.username, u.avatar, u.email " +
                "FROM observations o " +
                "LEFT JOIN users u ON o.user_id = u.id " +
                "WHERE o.id = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(observationId)});

        Observation observation = null;
        if (cursor.moveToFirst()) {
            observation = extractObservationFromCursor(cursor, true);
        }

        cursor.close();
        return observation;
    }

    // Update observation
    public int updateObservation(Observation observation) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("observation", observation.getObservation());
        values.put("observation_time", dateTimeFormat.format(observation.getObservationTime()));
        values.put("comments", observation.getComments());
        values.put("observation_type", observation.getObservationType());
        values.put("photo_url", observation.getPhotoUrl());
        values.put("latitude", observation.getLatitude());
        values.put("longitude", observation.getLongitude());
        values.put("updated_at", dateTimeFormat.format(new Date()));

        return db.update("observations", values, "id = ?",
                new String[]{String.valueOf(observation.getObservationId())});
    }

    // Delete observation
    public int deleteObservation(int observationId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("observations", "id = ?",
                new String[]{String.valueOf(observationId)});
    }

    // Delete all observations for a hike
    public int deleteObservationsByHike(int hikeId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("observations", "hike_id = ?",
                new String[]{String.valueOf(hikeId)});
    }

    // Get observation count for a hike
    public int getObservationCountByHike(int hikeId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM observations WHERE hike_id = ?",
                new String[]{String.valueOf(hikeId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // Get observation count for a user
    public int getObservationCountByUser(int userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM observations WHERE user_id = ?",
                new String[]{String.valueOf(userId)});

        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // Helper method to extract Observation object from cursor
    private Observation extractObservationFromCursor(Cursor cursor, boolean includeUserInfo) {
        Observation observation = new Observation();

        observation.setObservationId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        observation.setHikeId(cursor.getInt(cursor.getColumnIndexOrThrow("hike_id")));
        observation.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow("user_id")));
        observation.setObservation(cursor.getString(cursor.getColumnIndexOrThrow("observation")));

        try {
            String timeStr = cursor.getString(cursor.getColumnIndexOrThrow("observation_time"));
            observation.setObservationTime(dateTimeFormat.parse(timeStr));
        } catch (Exception e) {
            observation.setObservationTime(new Date());
        }

        observation.setComments(cursor.getString(cursor.getColumnIndexOrThrow("comments")));
        observation.setObservationType(cursor.getString(cursor.getColumnIndexOrThrow("observation_type")));
        observation.setPhotoUrl(cursor.getString(cursor.getColumnIndexOrThrow("photo_url")));

        if (!cursor.isNull(cursor.getColumnIndexOrThrow("latitude"))) {
            observation.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")));
        }

        if (!cursor.isNull(cursor.getColumnIndexOrThrow("longitude"))) {
            observation.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")));
        }

        // Load user information if available
        if (includeUserInfo) {
            int usernameIndex = cursor.getColumnIndex("username");
            int avatarIndex = cursor.getColumnIndex("avatar");
            int emailIndex = cursor.getColumnIndex("email");

            if (usernameIndex != -1 && !cursor.isNull(usernameIndex)) {
                observation.setUsername(cursor.getString(usernameIndex));
            }
            if (avatarIndex != -1 && !cursor.isNull(avatarIndex)) {
                observation.setUserAvatar(cursor.getString(avatarIndex));
            }
            if (emailIndex != -1 && !cursor.isNull(emailIndex)) {
                observation.setUserEmail(cursor.getString(emailIndex));
            }
        }

        return observation;
    }
}