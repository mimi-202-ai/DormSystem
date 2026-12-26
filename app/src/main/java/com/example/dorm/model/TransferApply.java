package com.example.dorm.model;

public class TransferApply {
    public int transferId;
    public int studentId;
    public String studentName;
    public int fromRoomId;
    public int toRoomId;
    public String fromRoomNo;
    public String toRoomNo;
    public String reason;
    public String applyTime;
    public int status; // 0待审批 1已通过 2已驳回
    public Integer approverId;
    public String approveTime;
    public String approveRemark;
}