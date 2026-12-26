package com.example.dorm.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "dorm_session";
    private final SharedPreferences sp;

    public SessionManager(Context context) {
        sp = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void save(int userId, int role, String name, Integer buildingId, Integer roomId) {
        sp.edit()
                .putInt("user_id", userId)
                .putInt("role", role)
                .putString("name", name)
                .putInt("building_id", buildingId == null ? -1 : buildingId)
                .putInt("room_id", roomId == null ? -1 : roomId)
                .putBoolean("is_login", true)
                .apply();
    }

    public boolean isLogin() {
        return sp.getBoolean("is_login", false);
    }

    public int getUserId() {
        return sp.getInt("user_id", -1);
    }

    public int getRole() {
        return sp.getInt("role", -1);
    }

    public String getName() {
        return sp.getString("name", "");
    }

    public int getBuildingId() {
        return sp.getInt("building_id", -1);
    }

    public int getRoomId() {
        return sp.getInt("room_id", -1);
    }

    public void clear() {
        sp.edit().clear().apply();
    }
}