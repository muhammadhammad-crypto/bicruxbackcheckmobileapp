package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SubArea implements Serializable {

    private int id;
   private String name;
   private  String defaultName;
   private String cordinates;
   private String companyId;
   private int level;
   private int countryId;
   private int stateId;
   private int cityId;
   private int superAreaId;
   private int areaId;

//    public SubArea(String defaultName) {
//        this.defaultName = defaultName;
//
//    }
//    @Override
//    public String toString() {
//        return defaultName;
//    }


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

    public String getCordinates() {
        return cordinates;
    }

    public void setCordinates(String cordinates) {
        this.cordinates = cordinates;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCountryId() {
        return countryId;
    }

    public void setCountryId(int countryId) {
        this.countryId = countryId;
    }

    public int getStateId() {
        return stateId;
    }

    public void setStateId(int stateId) {
        this.stateId = stateId;
    }

    public int getCityId() {
        return cityId;
    }

    public void setCityId(int cityId) {
        this.cityId = cityId;
    }

    public int getSuperAreaId() {
        return superAreaId;
    }

    public void setSuperAreaId(int superAreaId) {
        this.superAreaId = superAreaId;
    }

    public int getAreaId() {
        return areaId;
    }

    public void setAreaId(int areaId) {
        this.areaId = areaId;
    }

    public static List<SubArea> getSubAreaList(List<Region> regions) {
        List<SubArea> subAreaList = new ArrayList<>();
        for (int i = 0; i < regions.size(); i++) {
            SubArea subArea = regions.get(i).getSubArea();
            subAreaList.add(subArea);
        }
//        SubArea subArea = new SubArea();
//        subArea.setName("Select Region");
//        subAreaList.add(0,subArea);
        return subAreaList;
    }

    public static ArrayList<SubArea> ConvertToSubArea(String json)
    {
        ArrayList<SubArea> subAreas = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<SubArea>>() {
            }.getType();
            subAreas = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
//        SubArea subArea = new SubArea();
//        subArea.setName("Select Region");
//        subAreas.add(0,subArea);
        return subAreas;

    }
}
