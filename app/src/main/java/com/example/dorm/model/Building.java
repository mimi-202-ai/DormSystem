package com.example.dorm.model;

public class Building {
    public int buildingId;
    public String buildingName;
    public int gender;
    public int floors;
    public int status;
    public Integer managerId;

    @Override
    public String toString() {
        return buildingName;
    }
}