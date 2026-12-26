package com.example.dorm.service;

import android.content.Context;

import com.example.dorm.dao.TransferDao;
import com.example.dorm.model.TransferApply;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransferService {

    private final TransferDao transferDao;

    public TransferService(Context context) {
        transferDao = new TransferDao(context);
    }

    public List<TransferDao.RoomOption> getAvailableRooms(int studentId, int currentRoomId) {
        return transferDao.getAvailableRooms(studentId, currentRoomId);
    }

    public long apply(int studentId, int fromRoomId, int toRoomId, String reason) {
        if (studentId <= 0 || fromRoomId <= 0 || toRoomId <= 0 || fromRoomId == toRoomId) return -1;
        if (reason == null || reason.trim().length() < 5 || reason.trim().length() > 200) return -1;
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(new Date());
        return transferDao.insertTransfer(studentId, fromRoomId, toRoomId, reason.trim(), now);
    }

    public List<TransferApply> listPending(int buildingId) {
        return transferDao.listPending(buildingId);
    }

    public int approve(int transferId, int approverId, String remark) {
        return transferDao.approve(transferId, approverId, remark);
    }

    public int reject(int transferId, int approverId, String remark) {
        return transferDao.reject(transferId, approverId, remark);
    }
}