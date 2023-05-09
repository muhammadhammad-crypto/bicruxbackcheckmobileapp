package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class CategorySKUDistributionSettings {
    private String category;
    private int backCheckSkusCount;
    private int setupCategoryId;
    private int interviewerSkusCount;
    private int categorySpecficSkusCount;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getBackCheckSkusCount() {
        return backCheckSkusCount;
    }

    public void setBackCheckSkusCount(int backCheckSkusCount) {
        this.backCheckSkusCount = backCheckSkusCount;
    }

    public int getSetupCategoryId() {
        return setupCategoryId;
    }

    public void setSetupCategoryId(int setupCategoryId) {
        this.setupCategoryId = setupCategoryId;
    }

    public int getInterviewerSkusCount() {
        return interviewerSkusCount;
    }

    public void setInterviewerSkusCount(int interviewerSkusCount) {
        this.interviewerSkusCount = interviewerSkusCount;
    }

    public int getCategorySpecficSkusCount() {
        return categorySpecficSkusCount;
    }

    public void setCategorySpecficSkusCount(int categorySpecficSkusCount) {
        this.categorySpecficSkusCount = categorySpecficSkusCount;
    }

    public static ArrayList<CategorySKUDistributionSettings> ConvertToArrayList(String json)
    {
        ArrayList<CategorySKUDistributionSettings> categorySKUDistributionSettingsArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<CategorySKUDistributionSettings>>() {
            }.getType();
            categorySKUDistributionSettingsArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return categorySKUDistributionSettingsArrayList;

    }

}
