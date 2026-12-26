package com.example.dorm.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.dorm.db.DBHelper;
import com.example.dorm.model.RepairOrder;

import java.util.ArrayList;
import java.util.List;

public class RepairDao {

    private static final String TAG = "RepairDao";
    private final DBHelper helper;

    public RepairDao(Context context) {
        helper = DBHelper.getInstance(context);
    }

    public long insert(RepairOrder order) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("student_id", order.studentId);
            values.put("room_id", order.roomId);
            values.put("item", order.item);
            values.put("description", order.description);
            values.put("photo_path", order.photoPath);
            values.put("report_time", order.reportTime);
            values.put("status", order.status);
            return db.insert("t_repair", null, values);
        } catch (Exception e) {
            Log.e(TAG, "insert 失败", e);
            return -1;
        }
    }

    public RepairOrder findById(int repairId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT rp.repair_id, rp.status, rp.item, rp.description, rp.photo_path, " +
                            "rp.report_time, rp.finish_time, rp.remark, " +
                            "rp.student_id, rp.room_id, u.name, rm.room_no, b.building_name, h.name " +
                            "FROM t_repair rp " +
                            "JOIN t_user u ON u.user_id = rp.student_id " +
                            "JOIN t_room rm ON rm.room_id = rp.room_id " +
                            "JOIN t_building b ON b.building_id = rm.building_id " +
                            "LEFT JOIN t_user h ON h.user_id = rp.handler_id " +
                            "WHERE rp.repair_id = ?",
                    new String[]{String.valueOf(repairId)}
            );
            if (c.moveToFirst()) {
                return readOrder(c);
            }
        } catch (Exception e) {
            Log.e(TAG, "findById 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    public List<RepairOrder> listByStudent(int studentId) {
        return queryList(
                "SELECT rp.repair_id, rp.status, rp.item, rp.description, rp.photo_path, " +
                        "rp.report_time, rp.finish_time, rp.remark, " +
                        "rp.student_id, rp.room_id, u.name, rm.room_no, b.building_name, h.name " +
                        "FROM t_repair rp " +
                        "JOIN t_user u ON u.user_id = rp.student_id " +
                        "JOIN t_room rm ON rm.room_id = rp.room_id " +
                        "JOIN t_building b ON b.building_id = rm.building_id " +
                        "LEFT JOIN t_user h ON h.user_id = rp.handler_id " +
                        "WHERE rp.student_id = ? ORDER BY rp.report_time DESC",
                new String[]{String.valueOf(studentId)}
        );
    }

    public List<RepairOrder> listByBuilding(int buildingId) {
        return queryList(
                "SELECT rp.repair_id, rp.status, rp.item, rp.description, rp.photo_path, " +
                        "rp.report_time, rp.finish_time, rp.remark, " +
                        "rp.student_id, rp.room_id, u.name, rm.room_no, b.building_name, h.name " +
                        "FROM t_repair rp " +
                        "JOIN t_user u ON u.user_id = rp.student_id " +
                        "JOIN t_room rm ON rm.room_id = rp.room_id " +
                        "JOIN t_building b ON b.building_id = rm.building_id " +
                        "LEFT JOIN t_user h ON h.user_id = rp.handler_id " +
                        "WHERE rm.building_id = ? ORDER BY rp.report_time DESC",
                new String[]{String.valueOf(buildingId)}
        );
    }

    public List<RepairOrder> listAll() {
        return queryList(
                "SELECT rp.repair_id, rp.status, rp.item, rp.description, rp.photo_path, " +
                        "rp.report_time, rp.finish_time, rp.remark, " +
                        "rp.student_id, rp.room_id, u.name, rm.room_no, b.building_name, h.name " +
                        "FROM t_repair rp " +
                        "JOIN t_user u ON u.user_id = rp.student_id " +
                        "JOIN t_room rm ON rm.room_id = rp.room_id " +
                        "JOIN t_building b ON b.building_id = rm.building_id " +
                        "LEFT JOIN t_user h ON h.user_id = rp.handler_id " +
                        "ORDER BY rp.report_time DESC",
                null
        );
    }

    public int updateStatus(int repairId, int status, int handlerId, String finishTime, String remark) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("status", status);
            values.put("handler_id", handlerId);
            if (finishTime != null) values.put("finish_time", finishTime);
            if (remark != null) values.put("remark", remark);
            return db.update(
                    "t_repair",
                    values,
                    "repair_id = ?",
                    new String[]{String.valueOf(repairId)}
            );
        } catch (Exception e) {
            Log.e(TAG, "updateStatus 失败", e);
            return -1;
        }
    }

    private List<RepairOrder> queryList(String sql, String[] args) {
        List<RepairOrder> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(sql, args);
            while (c.moveToNext()) {
                list.add(readOrder(c));
            }
        } catch (Exception e) {
            Log.e(TAG, "queryList 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    private RepairOrder readOrder(Cursor c) {
        RepairOrder o = new RepairOrder();
        o.repairId = c.getInt(0);
        o.status = c.getInt(1);
        o.item = c.getString(2);
        o.description = c.getString(3);
        o.photoPath = c.getString(4);
        o.reportTime = c.getString(5);
        o.finishTime = c.getString(6);
        o.remark = c.getString(7);
        o.studentId = c.getInt(8);
        o.roomId = c.getInt(9);
        o.studentName = c.getString(10);
        o.roomNo = c.getString(11);
        o.buildingName = c.getString(12);
        o.handlerName = c.getString(13);
        return o;
    }
}