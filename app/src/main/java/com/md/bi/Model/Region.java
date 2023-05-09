package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class Region implements Serializable {

    private int id;
    private boolean isActive;
    private boolean reportingStatus;
    private String createdAt;
    private String updatedAt;
    private int projectId;
    private int assignedBy;
    private int reportingTo;
    private int userId;
    private int subAreaId;
    private SubArea subArea;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isReportingStatus() {
        return reportingStatus;
    }

    public void setReportingStatus(boolean reportingStatus) {
        this.reportingStatus = reportingStatus;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public int getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(int assignedBy) {
        this.assignedBy = assignedBy;
    }

    public int getReportingTo() {
        return reportingTo;
    }

    public void setReportingTo(int reportingTo) {
        this.reportingTo = reportingTo;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getSubAreaId() {
        return subAreaId;
    }

    public void setSubAreaId(int subAreaId) {
        this.subAreaId = subAreaId;
    }

    public SubArea getSubArea() {
        return subArea;
    }

    public void setSubArea(SubArea subArea) {
        this.subArea = subArea;
    }


    public static ArrayList<Region> ConvertToRegions(String json)
    {
        ArrayList<Region> regions = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Region>>() {
            }.getType();
            regions = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return regions;

    }

    public static Region ConvertToRegionEntity(String json)
    {
        Region region = null;
        try {
            Gson gson = new Gson();

            region = gson.fromJson(json, Region.class);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return region;

    }
}
