package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class BackCheckSkus {
    private int id;
    private int projectId;
    private List<SKU> backCheckSKUJSON;
    private List<CategorySKUDistributionSettings> categoryDistributionSetting;
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public List<SKU> getBackCheckSKUJSON() {
        return backCheckSKUJSON;
    }

    public void setBackCheckSKUJSON(List<SKU> backCheckSKUJSON) {
        this.backCheckSKUJSON = backCheckSKUJSON;
    }

    public List<CategorySKUDistributionSettings> getCategoryDistributionSetting() {
        return categoryDistributionSetting;
    }

    public void setCategoryDistributionSetting(List<CategorySKUDistributionSettings> categoryDistributionSetting) {
        this.categoryDistributionSetting = categoryDistributionSetting;
    }

    public static BackCheckSkus ConvertToBackCheckSKUS(String json)
    {
        BackCheckSkus backCheckSkus = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<BackCheckSkus>() {
            }.getType();
            backCheckSkus = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return backCheckSkus;
    }
}
