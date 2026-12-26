package com.example.dorm.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.dorm.db.DBHelper;
import com.example.dorm.model.User;

public class UserDao {

    private static final String TAG = "UserDao";
    private final DBHelper helper;

    public UserDao(Context context) {
        helper = DBHelper.getInstance(context);
    }

    public User findByAccount(String account) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT user_id, account, password, name, role, gender, phone, " +
                            "building_id, room_id, status FROM t_user WHERE account = ?",
                    new String[]{account}
            );
            if (c.moveToFirst()) {
                User u = new User();
                u.userId = c.getInt(0);
                u.account = c.getString(1);
                u.password = c.getString(2);
                u.name = c.getString(3);
                u.role = c.getInt(4);
                u.gender = c.getInt(5);
                u.phone = c.getString(6);
                u.buildingId = c.isNull(7) ? null : c.getInt(7);
                u.roomId = c.isNull(8) ? null : c.getInt(8);
                u.status = c.getInt(9);
                return u;
            }
        } catch (SQLException e) {
            Log.e(TAG, "findByAccount 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    public int updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("password", newPassword);
            return db.update("t_user", values, "user_id = ?", new String[]{String.valueOf(userId)});
        } catch (SQLException e) {
            Log.e(TAG, "updatePassword 失败", e);
            return -1;
        }
    }
    public User findById(int userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT user_id, account, password, name, role, gender, phone, " +
                            "building_id, room_id, status FROM t_user WHERE user_id = ?",
                    new String[]{String.valueOf(userId)}
            );
            if (c.moveToFirst()) {
                User u = new User();
                u.userId = c.getInt(0);
                u.account = c.getString(1);
                u.password = c.getString(2);
                u.name = c.getString(3);
                u.role = c.getInt(4);
                u.gender = c.getInt(5);
                u.phone = c.getString(6);
                u.buildingId = c.isNull(7) ? null : c.getInt(7);
                u.roomId = c.isNull(8) ? null : c.getInt(8);
                u.status = c.getInt(9);
                return u;
            }
        } catch (Exception e) {
            Log.e("UserDao", "findById 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return null;
    }
}
