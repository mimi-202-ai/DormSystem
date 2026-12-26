package com.example.dorm.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.dorm.db.DBHelper;
import com.example.dorm.model.UtilityBill;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BillDao {

    private static final String TAG = "BillDao";
    private final DBHelper helper;

    public BillDao(Context context) {
        helper = DBHelper.getInstance(context);
    }

    public UtilityBill getLatestBill(int roomId, String beforeMonth) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            String sql = "SELECT bl.bill_id, bl.room_id, b.building_name, r.room_no, bl.month, " +
                    "bl.water_last, bl.water_curr, bl.elec_last, bl.elec_curr, " +
                    "bl.water_fee, bl.elec_fee, bl.total_fee, bl.pay_status, bl.pay_time " +
                    "FROM t_bill bl " +
                    "JOIN t_room r ON r.room_id = bl.room_id " +
                    "JOIN t_building b ON b.building_id = r.building_id " +
                    "WHERE bl.room_id = ? ";
            String[] args;
            if (beforeMonth != null) {
                sql += "AND bl.month < ? ";
                args = new String[]{String.valueOf(roomId), beforeMonth};
            } else {
                args = new String[]{String.valueOf(roomId)};
            }
            sql += "ORDER BY bl.month DESC LIMIT 1";
            c = db.rawQuery(sql, args);
            if (c.moveToFirst()) return readBill(c);
        } catch (Exception e) {
            Log.e(TAG, "getLatestBill 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    public boolean existsBill(int roomId, String month) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT COUNT(*) FROM t_bill WHERE room_id = ? AND month = ?",
                    new String[]{String.valueOf(roomId), month}
            );
            if (c.moveToFirst()) return c.getInt(0) > 0;
        } catch (Exception e) {
            Log.e(TAG, "existsBill 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return false;
    }

    public long insertBill(UtilityBill bill) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues v = new ContentValues();
            v.put("room_id", bill.roomId);
            v.put("month", bill.month);
            v.put("water_last", bill.waterLast);
            v.put("water_curr", bill.waterCurr);
            v.put("elec_last", bill.elecLast);
            v.put("elec_curr", bill.elecCurr);
            v.put("water_fee", bill.waterFee);
            v.put("elec_fee", bill.elecFee);
            v.put("total_fee", bill.totalFee);
            v.put("pay_status", bill.payStatus);
            v.put("pay_time", bill.payTime);
            return db.insert("t_bill", null, v);
        } catch (Exception e) {
            Log.e(TAG, "insertBill 失败", e);
            return -1;
        }
    }

    public List<UtilityBill> listByRoom(int roomId) {
        return queryList(
                "SELECT bl.bill_id, bl.room_id, b.building_name, r.room_no, bl.month, " +
                        "bl.water_last, bl.water_curr, bl.elec_last, bl.elec_curr, " +
                        "bl.water_fee, bl.elec_fee, bl.total_fee, bl.pay_status, bl.pay_time " +
                        "FROM t_bill bl " +
                        "JOIN t_room r ON r.room_id = bl.room_id " +
                        "JOIN t_building b ON b.building_id = r.building_id " +
                        "WHERE bl.room_id = ? ORDER BY bl.month DESC",
                new String[]{String.valueOf(roomId)}
        );
    }

    public List<UtilityBill> listByBuilding(int buildingId) {
        return queryList(
                "SELECT bl.bill_id, bl.room_id, b.building_name, r.room_no, bl.month, " +
                        "bl.water_last, bl.water_curr, bl.elec_last, bl.elec_curr, " +
                        "bl.water_fee, bl.elec_fee, bl.total_fee, bl.pay_status, bl.pay_time " +
                        "FROM t_bill bl " +
                        "JOIN t_room r ON r.room_id = bl.room_id " +
                        "JOIN t_building b ON b.building_id = r.building_id " +
                        "WHERE r.building_id = ? ORDER BY bl.month DESC, r.room_no",
                new String[]{String.valueOf(buildingId)}
        );
    }

    public List<UtilityBill> listAll() {
        return queryList(
                "SELECT bl.bill_id, bl.room_id, b.building_name, r.room_no, bl.month, " +
                        "bl.water_last, bl.water_curr, bl.elec_last, bl.elec_curr, " +
                        "bl.water_fee, bl.elec_fee, bl.total_fee, bl.pay_status, bl.pay_time " +
                        "FROM t_bill bl " +
                        "JOIN t_room r ON r.room_id = bl.room_id " +
                        "JOIN t_building b ON b.building_id = r.building_id " +
                        "ORDER BY bl.month DESC, b.building_id, r.room_no",
                null
        );
    }

    public int payBill(int billId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
            ContentValues v = new ContentValues();
            v.put("pay_status", 1);
            v.put("pay_time", now);
            return db.update("t_bill", v, "bill_id = ? AND pay_status = 0",
                    new String[]{String.valueOf(billId)});
        } catch (Exception e) {
            Log.e(TAG, "payBill 失败", e);
            return -1;
        }
    }

    private List<UtilityBill> queryList(String sql, String[] args) {
        List<UtilityBill> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(sql, args);
            while (c.moveToNext()) list.add(readBill(c));
        } catch (Exception e) {
            Log.e(TAG, "queryList 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    private UtilityBill readBill(Cursor c) {
        UtilityBill b = new UtilityBill();
        b.billId = c.getInt(0);
        b.roomId = c.getInt(1);
        b.buildingName = c.getString(2);
        b.roomNo = c.getString(3);
        b.month = c.getString(4);
        b.waterLast = c.getDouble(5);
        b.waterCurr = c.getDouble(6);
        b.elecLast = c.getDouble(7);
        b.elecCurr = c.getDouble(8);
        b.waterFee = c.getDouble(9);
        b.elecFee = c.getDouble(10);
        b.totalFee = c.getDouble(11);
        b.payStatus = c.getInt(12);
        b.payTime = c.getString(13);
        return b;
    }
}