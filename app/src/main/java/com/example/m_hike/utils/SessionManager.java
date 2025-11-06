package com.example.m_hike.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SessionManager - Handles user login session using SharedPreferences
 * Stores logged-in user information
 */
public class SessionManager {

    private static final String PREF_NAME = "MHikeSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_AVATAR = "avatar";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * Create login session
     */
    public void createLoginSession(int userId, String username, String email, String avatar) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_AVATAR, avatar);
        editor.commit();
    }

    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get logged-in user ID
     */
    public int getUserId() {
        return pref.getInt(KEY_USER_ID, -1);
    }

    /**
     * Get logged-in username
     */
    public String getUsername() {
        return pref.getString(KEY_USERNAME, "");
    }

    /**
     * Get logged-in user email
     */
    public String getEmail() {
        return pref.getString(KEY_EMAIL, "");
    }

    /**
     * Get logged-in user avatar path
     */
    public String getAvatar() {
        return pref.getString(KEY_AVATAR, "default_avatar.png");
    }

    /**
     * Update avatar path
     */
    public void updateAvatar(String avatarPath) {
        editor.putString(KEY_AVATAR, avatarPath);
        editor.commit();
    }

    /**
     * Clear session (logout)
     */
    public void logout() {
        editor.clear();
        editor.commit();
    }
}