package com.example.dorm.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.dorm.db.DBHelper;
import com.example.dorm.model.Building;
import com.example.dorm.model.CheckinRecord;
import com.example.dorm.model.Room;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RoomDao {

    private static final String TAG = "RoomDao";
    private final DBHelper helper;

    public RoomDao(Context context) {
        helper = DBHelper.getInstance(context);
    }

    public List<Building> listBuildings() {
        List<Building> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT building_id, building_name, gender, floors, status, manager_id " +
                            "FROM t_building ORDER BY building_id",
                    null
            );
            while (c.moveToNext()) {
                Building b = new Building();
                b.buildingId = c.getInt(0);
                b.buildingName = c.getString(1);
                b.gender = c.getInt(2);
                b.floors = c.getInt(3);
                b.status = c.getInt(4);
                b.managerId = c.isNull(5) ? null : c.getInt(5);
                list.add(b);
            }
        } catch (Exception e) {
            Log.e(TAG, "listBuildings 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public List<Room> listAllRooms() {
        List<Room> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT r.room_id, r.building_id, b.building_name, r.room_no, " +
                            "r.capacity, r.occupied, r.status, b.gender " +
                            "FROM t_room r JOIN t_building b ON b.building_id = r.building_id " +
                            "ORDER BY r.building_id, r.room_no",
                    null
            );
            while (c.moveToNext()) {
                list.add(readRoom(c));
            }
        } catch (Exception e) {
            Log.e(TAG, "listAllRooms 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public Room findRoomById(int roomId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT r.room_id, r.building_id, b.building_name, r.room_no, " +
                            "r.capacity, r.occupied, r.status, b.gender " +
                            "FROM t_room r JOIN t_building b ON b.building_id = r.building_id " +
                            "WHERE r.room_id = ?",
                    new String[]{String.valueOf(roomId)}
            );
            if (c.moveToFirst()) return readRoom(c);
        } catch (Exception e) {
            Log.e(TAG, "findRoomById 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    public long insertRoom(int buildingId, String roomNo, int capacity, int status) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("building_id", buildingId);
            values.put("room_no", roomNo);
            values.put("capacity", capacity);
            values.put("occupied", 0);
            values.put("status", status);
            return db.insert("t_room", null, values);
        } catch (Exception e) {
            Log.e(TAG, "insertRoom 失败", e);
            return -1;
        }
    }

    public int updateRoom(int roomId, int buildingId, String roomNo, int capacity, int status) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            Room old = findRoomById(roomId);
            if (old == null) return -1;
            if (capacity < old.occupied) return -2;

            ContentValues values = new ContentValues();
            values.put("building_id", buildingId);
            values.put("room_no", roomNo);
            values.put("capacity", capacity);
            values.put("status", status);
            return db.update("t_room", values, "room_id = ?",
                    new String[]{String.valueOf(roomId)});
        } catch (Exception e) {
            Log.e(TAG, "updateRoom 失败", e);
            return -1;
        }
    }

    public List<Room> listAvailableRooms(int gender) {
        List<Room> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT r.room_id, r.building_id, b.building_name, r.room_no, " +
                            "r.capacity, r.occupied, r.status, b.gender " +
                            "FROM t_room r JOIN t_building b ON b.building_id = r.building_id " +
                            "WHERE b.status = 1 AND r.status = 1 AND b.gender = ? " +
                            "AND r.occupied < r.capacity " +
                            "ORDER BY r.building_id, r.room_no",
                    new String[]{String.valueOf(gender)}
            );
            while (c.moveToNext()) list.add(readRoom(c));
        } catch (Exception e) {
            Log.e(TAG, "listAvailableRooms 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public List<Room> listRoomsWithOccupied(int buildingId) {
        List<Room> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            String sql = "SELECT r.room_id, r.building_id, b.building_name, r.room_no, " +
                    "r.capacity, r.occupied, r.status, b.gender " +
                    "FROM t_room r JOIN t_building b ON b.building_id = r.building_id " +
                    "WHERE r.status = 1 AND r.occupied > 0 ";
            String[] args = null;
            if (buildingId > 0) {
                sql += "AND r.building_id = ? ";
                args = new String[]{String.valueOf(buildingId)};
            }
            sql += "ORDER BY r.building_id, r.room_no";
            c = db.rawQuery(sql, args);
            while (c.moveToNext()) list.add(readRoom(c));
        } catch (Exception e) {
            Log.e(TAG, "listRoomsWithOccupied 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public static class StudentOption {
        public int userId;
        public String name;
        public String account;
        public int gender;

        @Override
        public String toString() {
            return name + "(" + account + ") " + (gender == 0 ? "男" : "女");
        }
    }

    public List<StudentOption> listUnassignedStudents(int gender) {
        List<StudentOption> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT user_id, name, account, gender FROM t_user " +
                            "WHERE role = 0 AND status = 1 AND room_id IS NULL AND gender = ? " +
                            "ORDER BY account",
                    new String[]{String.valueOf(gender)}
            );
            while (c.moveToNext()) {
                StudentOption s = new StudentOption();
                s.userId = c.getInt(0);
                s.name = c.getString(1);
                s.account = c.getString(2);
                s.gender = c.getInt(3);
                list.add(s);
            }
        } catch (Exception e) {
            Log.e(TAG, "listUnassignedStudents 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public List<CheckinRecord> listActiveCheckins() {
        List<CheckinRecord> list = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT c.checkin_id, u.user_id, u.name, u.account, " +
                            "b.building_name, r.room_no, c.bed_no, c.checkin_date " +
                            "FROM t_checkin c " +
                            "JOIN t_user u ON u.user_id = c.student_id " +
                            "JOIN t_room r ON r.room_id = c.room_id " +
                            "JOIN t_building b ON b.building_id = r.building_id " +
                            "WHERE c.status = 1 " +
                            "ORDER BY b.building_id, r.room_no, c.bed_no",
                    null
            );
            while (c.moveToNext()) {
                CheckinRecord r = new CheckinRecord();
                r.checkinId = c.getInt(0);
                r.studentId = c.getInt(1);
                r.studentName = c.getString(2);
                r.studentAccount = c.getString(3);
                r.buildingName = c.getString(4);
                r.roomNo = c.getString(5);
                r.bedNo = c.getInt(6);
                r.checkinDate = c.getString(7);
                list.add(r);
            }
        } catch (Exception e) {
            Log.e(TAG, "listActiveCheckins 失败", e);
        } finally {
            if (c != null) c.close();
        }
        return list;
    }

    public int allotBed(int studentId, int roomId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            int studentGender;
            int studentRoomId;
            Cursor sc = db.rawQuery(
                    "SELECT gender, room_id FROM t_user WHERE user_id = ? AND role = 0 AND status = 1",
                    new String[]{String.valueOf(studentId)}
            );
            if (!sc.moveToFirst()) {
                sc.close();
                return -1;
            }
            studentGender = sc.getInt(0);
            studentRoomId = sc.isNull(1) ? 0 : sc.getInt(1);
            sc.close();
            if (studentRoomId > 0) return -2;

            int capacity, occupied, roomStatus, buildingStatus, buildingGender;
            Cursor rc = db.rawQuery(
                    "SELECT r.capacity, r.occupied, r.status, b.status, b.gender " +
                            "FROM t_room r JOIN t_building b ON b.building_id = r.building_id " +
                            "WHERE r.room_id = ?",
                    new String[]{String.valueOf(roomId)}
            );
            if (!rc.moveToFirst()) {
                rc.close();
                return -3;
            }
            capacity = rc.getInt(0);
            occupied = rc.getInt(1);
            roomStatus = rc.getInt(2);
            buildingStatus = rc.getInt(3);
            buildingGender = rc.getInt(4);
            rc.close();

            if (roomStatus != 1 || buildingStatus != 1) return -4;
            if (occupied >= capacity) return -5;
            if (buildingGender != studentGender) return -6;

            Set<Integer> usedBeds = new HashSet<>();
            Cursor bc = db.rawQuery(
                    "SELECT bed_no FROM t_checkin WHERE room_id = ? AND status = 1",
                    new String[]{String.valueOf(roomId)}
            );
            while (bc.moveToNext()) usedBeds.add(bc.getInt(0));
            bc.close();

            int bedNo = -1;
            for (int i = 1; i <= capacity; i++) {
                if (!usedBeds.contains(i)) {
                    bedNo = i;
                    break;
                }
            }
            if (bedNo < 0) return -5;

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date());
            ContentValues cv = new ContentValues();
            cv.put("student_id", studentId);
            cv.put("room_id", roomId);
            cv.put("bed_no", bedNo);
            cv.put("checkin_date", today);
            cv.put("status", 1);
            db.insertOrThrow("t_checkin", null, cv);

            db.execSQL("UPDATE t_room SET occupied = occupied + 1 WHERE room_id = ?",
                    new Object[]{roomId});
            ContentValues uv = new ContentValues();
            uv.put("room_id", roomId);
            db.update("t_user", uv, "user_id = ?", new String[]{String.valueOf(studentId)});

            db.setTransactionSuccessful();
            return 1;
        } catch (Exception e) {
            Log.e(TAG, "allotBed 失败", e);
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    public int releaseBed(int studentId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            int roomId = 0;
            Cursor c = db.rawQuery(
                    "SELECT room_id FROM t_checkin WHERE student_id = ? AND status = 1",
                    new String[]{String.valueOf(studentId)}
            );
            if (c.moveToFirst()) roomId = c.getInt(0);
            c.close();
            if (roomId <= 0) return -1;

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(new Date());
            ContentValues cv = new ContentValues();
            cv.put("status", 0);
            cv.put("checkout_date", today);
            db.update("t_checkin", cv, "student_id = ? AND status = 1",
                    new String[]{String.valueOf(studentId)});

            db.execSQL("UPDATE t_room SET occupied = CASE WHEN occupied > 0 THEN occupied - 1 ELSE 0 END WHERE room_id = ?",
                    new Object[]{roomId});
            ContentValues uv = new ContentValues();
            uv.putNull("room_id");
            db.update("t_user", uv, "user_id = ?", new String[]{String.valueOf(studentId)});

            db.setTransactionSuccessful();
            return 1;
        } catch (Exception e) {
            Log.e(TAG, "releaseBed 失败", e);
            return -1;
        } finally {
            db.endTransaction();
        }
    }

    private Room readRoom(Cursor c) {
        Room r = new Room();
        r.roomId = c.getInt(0);
        r.buildingId = c.getInt(1);
        r.buildingName = c.getString(2);
        r.roomNo = c.getString(3);
        r.capacity = c.getInt(4);
        r.occupied = c.getInt(5);
        r.status = c.getInt(6);
        r.gender = c.getInt(7);
        return r;
    }
}