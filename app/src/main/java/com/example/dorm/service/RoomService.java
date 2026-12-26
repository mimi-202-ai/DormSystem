package com.example.dorm.service;

import android.content.Context;

import com.example.dorm.dao.RoomDao;
import com.example.dorm.model.Building;
import com.example.dorm.model.CheckinRecord;
import com.example.dorm.model.Room;

import java.util.List;

public class RoomService {

    private final RoomDao roomDao;

    public RoomService(Context context) {
        roomDao = new RoomDao(context);
    }

    public List<Building> listBuildings() {
        return roomDao.listBuildings();
    }

    public List<Room> listAllRooms() {
        return roomDao.listAllRooms();
    }

    public Room findRoomById(int roomId) {
        return roomDao.findRoomById(roomId);
    }

    public long saveRoom(int roomId, int buildingId, String roomNo, int capacity, int status) {
        if (buildingId <= 0) return -1;
        if (roomNo == null || roomNo.trim().isEmpty() || roomNo.trim().length() > 10) return -1;
        if (capacity < 1 || capacity > 12) return -1;
        if (status != 0 && status != 1) return -1;
        if (roomId <= 0) {
            return roomDao.insertRoom(buildingId, roomNo.trim(), capacity, status);
        } else {
            return roomDao.updateRoom(roomId, buildingId, roomNo.trim(), capacity, status);
        }
    }

    public List<Room> listAvailableRooms(int gender) {
        return roomDao.listAvailableRooms(gender);
    }

    public List<RoomDao.StudentOption> listUnassignedStudents(int gender) {
        return roomDao.listUnassignedStudents(gender);
    }

    public List<CheckinRecord> listActiveCheckins() {
        return roomDao.listActiveCheckins();
    }

    public int allotBed(int studentId, int roomId) {
        if (studentId <= 0 || roomId <= 0) return -1;
        return roomDao.allotBed(studentId, roomId);
    }

    public int releaseBed(int studentId) {
        if (studentId <= 0) return -1;
        return roomDao.releaseBed(studentId);
    }
}