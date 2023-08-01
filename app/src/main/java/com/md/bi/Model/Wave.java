package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class Wave implements Serializable {
    private int id;
    private String waveStartDate;
    private String  waveEndDate;
    private String waveName;
    private boolean  activeWave;
    private boolean  currentWave;
    private String createdAt;
    private String updatedAt;
    private int projectId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getWaveStartDate() {
        return waveStartDate;
    }

    public void setWaveStartDate(String waveStartDate) {
        this.waveStartDate = waveStartDate;
    }

    public String getWaveEndDate() {
        return waveEndDate;
    }

    public void setWaveEndDate(String waveEndDate) {
        this.waveEndDate = waveEndDate;
    }

    public String getWaveName() {
        return waveName;
    }

    public void setWaveName(String waveName) {
        this.waveName = waveName;
    }

    public boolean isActiveWave() {
        return activeWave;
    }

    public void setActiveWave(boolean activeWave) {
        this.activeWave = activeWave;
    }

    public boolean isCurrentWave() {
        return currentWave;
    }

    public void setCurrentWave(boolean currentWave) {
        this.currentWave = currentWave;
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

    public static ArrayList<Wave> ConvertToWavesList(String json)
    {
        ArrayList<Wave> waveArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Wave>>() {
            }.getType();
            waveArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return waveArrayList;

    }

    public static Wave getCurrentWave(String json)
    {
        Wave wave = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<Wave>() {
            }.getType();
            wave = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return wave;

    }
}
