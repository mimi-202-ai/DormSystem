package com.example.dorm.service;

import android.content.Context;

import com.example.dorm.dao.RepairDao;
import com.example.dorm.model.RepairOrder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RepairService {

    private final RepairDao repairDao;

    public RepairService(Context context) {
        repairDao = new RepairDao(context);
    }

    public long submit(int studentId, int roomId, String item, String description) {
        if (item == null || item.trim().isEmpty() || item.trim().length() > 20) return -1;
        if (description == null || description.trim().length() < 10 || description.trim().length() > 200) return -1;
        if (roomId <= 0) return -1;

        RepairOrder order = new RepairOrder();
        order.studentId = studentId;
        order.roomId = roomId;
        order.item = item.trim();
        order.description = description.trim();
        order.photoPath = null;
        order.reportTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
        order.status = 0;
        return repairDao.insert(order);
    }

    public RepairOrder findById(int repairId) {
        return repairDao.findById(repairId);
    }

    public List<RepairOrder> listByStudent(int studentId) {
        return repairDao.listByStudent(studentId);
    }

    public List<RepairOrder> listByBuilding(int buildingId) {
        return repairDao.listByBuilding(buildingId);
    }

    public List<RepairOrder> listAll() {
        return repairDao.listAll();
    }

    public int accept(int repairId, int handlerId) {
        return repairDao.updateStatus(repairId, 1, handlerId, null, null);
    }

    public int finish(int repairId, int handlerId, String remark) {
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
        return repairDao.updateStatus(repairId, 2, handlerId, now,
                remark == null || remark.trim().isEmpty() ? "维修完成" : remark.trim());
    }

    public int reject(int repairId, int handlerId, String remark) {
        if (remark == null || remark.trim().isEmpty()) return -1;
        return repairDao.updateStatus(repairId, 3, handlerId, null, remark.trim());
    }
}