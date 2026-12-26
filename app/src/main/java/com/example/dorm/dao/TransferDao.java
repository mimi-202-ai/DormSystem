package com.example.dorm.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.dorm.db.DBHelper;
import com.example.dorm.model.TransferApply;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TransferDao {

    private static final String TAG = "TransferDao";
    private final DBHelper helper;

    public TransferDao(Context context) {
        helper = DBHelper.getInstance(context);
    }

    public static class RoomOption {
        public int roomId;
        public String label;
    }

    public List<RoomOption> getAvailableRooms(int studentId, int currentRoomId) {
        List<RoomOption> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT r.room_id, b.building_name || '-' || r.room_no " +
                            "FROM t_room r JOIN t_building b ON b.building_id = r.building_id " +
                            "WHERE b.status = 1 AND r.status = 1 " +
                            "AND r.capacity > r.occupied " +
                            "AND r.room_id <> ? " +
                            "AND b.gender = (SELECT gender FROM t_user WHERE user_id = ?) " +
                            "ORDER BY b.building_id, r.room_no",
                    new String[]{String.valueOf(currentRoomId), String.valueOf(studentId)}
            );
            while (c.moveToNext()) {
                RoomOption opt = new RoomOption();
                opt.roomId = c.getInt(0);
                opt.label = c.getString(1);
                list.add(opt);
            }
        } catch (Exception e) {
            Log.e(TAG, "getAvailableRooms 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public long insertTransfer(int studentId, int fromRoomId, int toRoomId, String reason, String applyTime) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("student_id", studentId);
            values.put("from_room_id", fromRoomId);
            values.put("to_room_id", toRoomId);
            values.put("reason", reason);
            values.put("apply_time", applyTime);
            values.put("status", 0);
            return db.insert("t_transfer", null, values);
        } catch (Exception e) {
            Log.e(TAG, "insertTransfer 失败", e);
            return -1;
        }
    }

    public List<TransferApply> listPending(int buildingId) {
        List<TransferApply> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            String sql = "SELECT t.transfer_id, t.student_id, u.name, t.from_room_id, t.to_room_id, " +
                    "rf.room_no, rt.room_no, t.reason, t.apply_time, t.status, " +
                    "t.approver_id, t.approve_time, t.approve_remark " +
                    "FROM t_transfer t " +
                    "JOIN t_user u ON u.user_id = t.student_id " +
                    "JOIN t_room rf ON rf.room_id = t.from_room_id " +
                    "JOIN t_room rt ON rt.room_id = t.to_room_id " +
                    "WHERE t.status = 0 ";
            String[] args = null;
            if (buildingId > 0) {
                sql += "AND rf.building_id = ? ";
                args = new String[]{String.valueOf(buildingId)};
            }
            sql += "ORDER BY t.apply_time DESC";
            c = db.rawQuery(sql, args);
            while (c.moveToNext()) {
                TransferApply a = new TransferApply();
                a.transferId = c.getInt(0);
                a.studentId = c.getInt(1);
                a.studentName = c.getString(2);
                a.fromRoomId = c.getInt(3);
                a.toRoomId = c.getInt(4);
                a.fromRoomNo = c.getString(5);
                a.toRoomNo = c.getString(6);
                a.reason = c.getString(7);
                a.applyTime = c.getString(8);
                a.status = c.getInt(9);
                a.approverId = c.isNull(10) ? null : c.getInt(10);
                a.approveTime = c.getString(11);
                a.approveRemark = c.getString(12);
                list.add(a);
            }
        } catch (Exception e) {
            Log.e(TAG, "listPending 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public int approve(int transferId, int approverId, String remark) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            int studentId = 0;
            int fromRoomId = 0;
            int toRoomId = 0;
            int status = -1;
            Cursor c = db.rawQuery(
                    "SELECT student_id, from_room_id, to_room_id, status FROM t_transfer WHERE transfer_id = ?",
                    new String[]{String.valueOf(transferId)}
            );
            if (c.moveToFirst()) {
                studentId = c.getInt(0);
                fromRoomId = c.getInt(1);
                toRoomId = c.getInt(2);
                status = c.getInt(3);
            }
            c.close();
            if (status != 0) return -1;

            int capacity = 0;
            int occupied = 0;
            Cursor rc = db.rawQuery(
                    "SELECT capacity, occupied FROM t_room WHERE room_id = ? AND status = 1",
                    new String[]{String.valueOf(toRoomId)}
            );
            if (rc.moveToFirst()) {
                capacity = rc.getInt(0);
                occupied = rc.getInt(1);
            }
            rc.close();
            if (capacity <= 0 || occupied >= capacity) return -2;

            Set<Integer> usedBeds = new HashSet<>();
            Cursor bc = db.rawQuery(
                    "SELECT bed_no FROM t_checkin WHERE room_id = ? AND status = 1",
                    new String[]{String.valueOf(toRoomId)}
            );
            while (bc.moveToNext()) usedBeds.add(bc.getInt(0));
            bc.close();

            int newBed = -1;
            for (int i = 1; i <= capacity; i++) {
                if (!usedBeds.contains(i)) {
                    newBed = i;
                    break;
                }
            }
            if (newBed == -1) return -3;

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date());
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());

            ContentValues oldCheckin = new ContentValues();
            oldCheckin.put("status", 0);
            oldCheckin.put("checkout_date", today);
            db.update("t_checkin", oldCheckin, "student_id = ? AND status = 1",
                    new String[]{String.valueOf(studentId)});

            ContentValues newCheckin = new ContentValues();
            newCheckin.put("student_id", studentId);
            newCheckin.put("room_id", toRoomId);
            newCheckin.put("bed_no", newBed);
            newCheckin.put("checkin_date", today);
            newCheckin.put("status", 1);
            db.insert("t_checkin", null, newCheckin);

            db.execSQL("UPDATE t_room SET occupied = CASE WHEN occupied > 0 THEN occupied - 1 ELSE 0 END WHERE room_id = ?",
                    new Object[]{fromRoomId});
            db.execSQL("UPDATE t_room SET occupied = occupied + 1 WHERE room_id = ?",
                    new Object[]{toRoomId});

            ContentValues userValues = new ContentValues();
            userValues.put("room_id", toRoomId);
            db.update("t_user", userValues, "user_id = ?", new String[]{String.valueOf(studentId)});

            ContentValues transferValues = new ContentValues();
            transferValues.put("status", 1);
            transferValues.put("approver_id", approverId);
            transferValues.put("approve_time", now);
            transferValues.put("approve_remark", remark == null || remark.trim().isEmpty() ? "同意" : remark.trim());
            db.update("t_transfer", transferValues, "transfer_id = ?", new String[]{String.valueOf(transferId)});

            db.setTransactionSuccessful();
            return 1;
        } catch (Exception e) {
            Log.e(TAG, "approve 失败", e);
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    public int reject(int transferId, int approverId, String remark) {
        if (remark == null || remark.trim().isEmpty()) return -1;
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
            ContentValues values = new ContentValues();
            values.put("status", 2);
            values.put("approver_id", approverId);
            values.put("approve_time", now);
            values.put("approve_remark", remark.trim());
            return db.update("t_transfer", values, "transfer_id = ? AND status = 0",
                    new String[]{String.valueOf(transferId)});
        } catch (Exception e) {
            Log.e(TAG, "reject 失败", e);
            return -1;
        }
    }
}