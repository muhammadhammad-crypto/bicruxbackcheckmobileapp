package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;

public class OneOffSetting implements Serializable {

    private int id;
    private String fieldStartDate;
    private String name;
    private String studyType;
    private String fieldEndDate;
    private boolean isActive;
    private int projectId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFieldStartDate() {
        return fieldStartDate;
    }

    public void setFieldStartDate(String fieldStartDate) {
        this.fieldStartDate = fieldStartDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStudyType() {
        return studyType;
    }

    public void setStudyType(String studyType) {
        this.studyType = studyType;
    }

    public String getFieldEndDate() {
        return fieldEndDate;
    }

    public void setFieldEndDate(String fieldEndDate) {
        this.fieldEndDate = fieldEndDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public static OneOffSetting getOneOfSettings(String json)
    {
        OneOffSetting oneOffSetting = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<OneOffSetting>() {
            }.getType();
            oneOffSetting = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return oneOffSetting;

    }
}
