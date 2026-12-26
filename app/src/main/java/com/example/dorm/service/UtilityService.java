package com.example.dorm.service;

import android.content.Context;

import com.example.dorm.dao.BillDao;
import com.example.dorm.dao.RoomDao;
import com.example.dorm.model.Room;
import com.example.dorm.model.UtilityBill;

import java.util.List;

public class UtilityService {

    private static final double WATER_PRICE = 3.5;
    private static final double ELEC_PRICE = 0.6;

    private final BillDao billDao;
    private final RoomDao roomDao;

    public UtilityService(Context context) {
        billDao = new BillDao(context);
        roomDao = new RoomDao(context);
    }

    public List<Room> listMeterRooms(int buildingId) {
        return roomDao.listRoomsWithOccupied(buildingId);
    }

    public UtilityBill getLatestBill(int roomId, String beforeMonth) {
        return billDao.getLatestBill(roomId, beforeMonth);
    }

    public long generateBill(int roomId, String month, double waterCurr, double elecCurr) {
        if (roomId <= 0) return -1;
        if (month == null || !month.matches("\\d{4}-\\d{2}")) return -1;
        if (waterCurr < 0 || elecCurr < 0) return -1;

        Room room = roomDao.findRoomById(roomId);
        if (room == null || room.status != 1 || room.occupied <= 0) return -2;

        if (billDao.existsBill(roomId, month)) return -3;

        UtilityBill latest = billDao.getLatestBill(roomId, month);
        double waterLast = latest == null ? 0 : latest.waterCurr;
        double elecLast = latest == null ? 0 : latest.elecCurr;
        if (waterCurr < waterLast || elecCurr < elecLast) return -4;

        double waterFee = round2((waterCurr - waterLast) * WATER_PRICE);
        double elecFee = round2((elecCurr - elecLast) * ELEC_PRICE);
        double totalFee = round2(waterFee + elecFee);

        UtilityBill bill = new UtilityBill();
        bill.roomId = roomId;
        bill.month = month;
        bill.waterLast = waterLast;
        bill.waterCurr = waterCurr;
        bill.elecLast = elecLast;
        bill.elecCurr = elecCurr;
        bill.waterFee = waterFee;
        bill.elecFee = elecFee;
        bill.totalFee = totalFee;
        bill.payStatus = 0;
        bill.payTime = null;
        return billDao.insertBill(bill);
    }

    public List<UtilityBill> listByRoom(int roomId) {
        return billDao.listByRoom(roomId);
    }

    public List<UtilityBill> listByBuilding(int buildingId) {
        return billDao.listByBuilding(buildingId);
    }

    public List<UtilityBill> listAll() {
        return billDao.listAll();
    }

    public int payBill(int billId) {
        return billDao.payBill(billId);
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}