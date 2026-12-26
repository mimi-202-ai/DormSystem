package com.example.dorm.model;

public class Room {
    public int roomId;
    public int buildingId;
    public String buildingName;
    public String roomNo;
    public int capacity;
    public int occupied;
    public int status;
    public int gender;

    public String fullName() {
        return buildingName + "-" + roomNo;
    }
}