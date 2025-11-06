package com.example.m_hike.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * DatabaseHelper - Manages SQLite database for M-Hike app
 * Handles database creation, upgrades, and provides database instance
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "mhike.db";
    private static final int DATABASE_VERSION = 1;

    // Singleton instance
    private static DatabaseHelper instance;

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_HIKES = "hikes";
    public static final String TABLE_OBSERVATIONS = "observations";

    // Common Column Names
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String COLUMN_UPDATED_AT = "updated_at";

    // Users Table Columns
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_AVATAR = "avatar";
    public static final String COLUMN_IS_ACTIVE = "is_active";

    // Hikes Table Columns
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_PARKING = "parking_available";
    public static final String COLUMN_LENGTH = "length";
    public static final String COLUMN_DIFFICULTY = "difficulty_level";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_DURATION = "estimated_duration";
    public static final String COLUMN_ELEVATION = "elevation_gain";
    public static final String COLUMN_TRAIL_TYPE = "trail_type";
    public static final String COLUMN_EQUIPMENT = "equipment_needed";
    public static final String COLUMN_WEATHER = "weather_conditions";
    public static final String COLUMN_PHOTO_PATHS = "photo_paths"; // JSON array of photo paths

    // Observations Table Columns
    public static final String COLUMN_HIKE_ID = "hike_id";
    public static final String COLUMN_OBSERVATION = "observation";
    public static final String COLUMN_OBS_TIME = "observation_time";
    public static final String COLUMN_COMMENTS = "comments";
    public static final String COLUMN_OBS_TYPE = "observation_type";
    public static final String COLUMN_PHOTO_URL = "photo_url";
    public static final String COLUMN_LATITUDE = "latitude";
    public static final String COLUMN_LONGITUDE = "longitude";

    // Singleton pattern
    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COLUMN_PASSWORD + " TEXT NOT NULL, "
                + COLUMN_EMAIL + " TEXT NOT NULL UNIQUE, "
                + COLUMN_PHONE + " TEXT NOT NULL, "
                + COLUMN_AVATAR + " TEXT DEFAULT 'default_avatar.png', "
                + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, "
                + COLUMN_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, "
                + COLUMN_IS_ACTIVE + " INTEGER DEFAULT 1"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create Hikes Table
        String CREATE_HIKES_TABLE = "CREATE TABLE " + TABLE_HIKES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_ID + " INTEGER NOT NULL, "
                + COLUMN_NAME + " TEXT NOT NULL, "
                + COLUMN_LOCATION + " TEXT NOT NULL, "
                + COLUMN_DATE + " TEXT NOT NULL, "
                + COLUMN_PARKING + " INTEGER NOT NULL, "
                + COLUMN_LENGTH + " REAL NOT NULL, "
                + COLUMN_DIFFICULTY + " TEXT NOT NULL, "
                + COLUMN_DESCRIPTION + " TEXT, "
                + COLUMN_DURATION + " TEXT, "
                + COLUMN_ELEVATION + " INTEGER, "
                + COLUMN_TRAIL_TYPE + " TEXT NOT NULL, "
                + COLUMN_EQUIPMENT + " TEXT, "
                + COLUMN_WEATHER + " TEXT, "
                + COLUMN_PHOTO_PATHS + " TEXT, "
                + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, "
                + COLUMN_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COLUMN_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_HIKES_TABLE);

        // Create Observations Table
        String CREATE_OBSERVATIONS_TABLE = "CREATE TABLE " + TABLE_OBSERVATIONS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_HIKE_ID + " INTEGER NOT NULL, "
                + COLUMN_USER_ID + " INTEGER NOT NULL, "
                + COLUMN_OBSERVATION + " TEXT NOT NULL, "
                + COLUMN_OBS_TIME + " DATETIME NOT NULL, "
                + COLUMN_COMMENTS + " TEXT, "
                + COLUMN_OBS_TYPE + " TEXT, "
                + COLUMN_PHOTO_URL + " TEXT, "
                + COLUMN_LATITUDE + " REAL, "
                + COLUMN_LONGITUDE + " REAL, "
                + COLUMN_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, "
                + COLUMN_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY(" + COLUMN_HIKE_ID + ") REFERENCES "
                + TABLE_HIKES + "(" + COLUMN_ID + ") ON DELETE CASCADE, "
                + "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COLUMN_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_OBSERVATIONS_TABLE);

        // Create Indexes for better query performance
        db.execSQL("CREATE INDEX idx_hikes_user ON " + TABLE_HIKES + "(" + COLUMN_USER_ID + ")");
        db.execSQL("CREATE INDEX idx_hikes_date ON " + TABLE_HIKES + "(" + COLUMN_DATE + ")");
        db.execSQL("CREATE INDEX idx_observations_hike ON " + TABLE_OBSERVATIONS + "(" + COLUMN_HIKE_ID + ")");
        db.execSQL("CREATE INDEX idx_observations_user ON " + TABLE_OBSERVATIONS + "(" + COLUMN_USER_ID + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if exist
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // Create new tables
        onCreate(db);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Enable foreign key constraints
        db.setForeignKeyConstraintsEnabled(true);
    }

    /**
     * Delete all data from all tables
     */
    public void clearDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + TABLE_OBSERVATIONS);
        db.execSQL("DELETE FROM " + TABLE_HIKES);
        db.execSQL("DELETE FROM " + TABLE_USERS);
        db.close();
    }

    /**
     * Reset database (drop and recreate)
     */
    public void resetDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        onUpgrade(db, 0, DATABASE_VERSION);
        db.close();
    }
}