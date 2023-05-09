package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class Category implements Serializable {
    private int id;
    private String name;
    private String imageUrl;
    private String fileName;
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public static ArrayList<Category> ConvertToCategoryEntity(String json)
    {
        ArrayList<Category> categoryArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Category>>() {
            }.getType();
            categoryArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return categoryArrayList;

    }


}
