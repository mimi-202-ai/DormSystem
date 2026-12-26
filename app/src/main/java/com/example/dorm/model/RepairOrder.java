package com.example.dorm.model;

public class RepairOrder {
    public int repairId;
    public int studentId;
    public int roomId;
    public String item;
    public String description;
    public String photoPath;
    public String reportTime;
    public int status; // 0待受理 1已受理 2已完成 3已驳回
    public Integer handlerId;
    public String finishTime;
    public String remark;

    // 列表/详情展示字段
    public String studentName;
    public String roomNo;
    public String buildingName;
    public String handlerName;
}