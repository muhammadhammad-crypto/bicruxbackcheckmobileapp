package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;


public class Survey implements Serializable {

    private long id;
    private String guid;
    private int userId;
    private int projectId;
    private int sectionId;
    private int questionnaireId;
    private double lat;
    private double lng;
    private String startDateTime;
    private String endDateTime;
    private String subAreaName;
    private int subAreaId;
    private int countryId;
    private int stateId;
    private int cityId;
    private int superAreaId;
    private int areaId;
    private int level;
    private long LOI;
    private List<DisplayMeta> displayMeta;
    private String surveyNature;
    private long responseCode;
    private String syncStatus;
    private String visitMonth;
    private String fieldStartDate;
    private String fieldEndDate;
    public long getId() {
        return id;
    }
    private String fakeLocation;
    private String recordStatus;

    public void setId(long id) {
        this.id = id;
    }

    public String getGuid() {
        return guid;
    }

    public void setGuid(String guid) {
        this.guid = guid;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public String getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(String startDateTime) {
        this.startDateTime = startDateTime;
    }

    public String getEndDateTime() {
        return endDateTime;
    }

    public void setEndDateTime(String endDateTime) {
        this.endDateTime = endDateTime;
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

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public int getSectionId() {
        return sectionId;
    }

    public void setSectionId(int sectionId) {
        this.sectionId = sectionId;
    }

    public int getQuestionnaireId() {
        return questionnaireId;
    }

    public void setQuestionnaireId(int questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public String getSubAreaName() {
        return subAreaName;
    }

    public void setSubAreaName(String subAreaName) {
        this.subAreaName = subAreaName;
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

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }


    public long getLOI() {
        return LOI;
    }

    public void setLOI(long LOI) {
        this.LOI = LOI;
    }

    public List<DisplayMeta> getDisplayMeta() {
        return displayMeta;
    }

    public void setDisplayMeta(List<DisplayMeta> displayMeta) {
        this.displayMeta = displayMeta;
    }

    public String getSurveyNature() {
        return surveyNature;
    }

    public void setSurveyNature(String surveyNature) {
        this.surveyNature = surveyNature;
    }

    public long getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(long responseCode) {
        this.responseCode = responseCode;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getVisitMonth() {
        return visitMonth;
    }

    public String getFieldStartDate() {
        return fieldStartDate;
    }

    public void setFieldStartDate(String fieldStartDate) {
        this.fieldStartDate = fieldStartDate;
    }

    public String getFieldEndDate() {
        return fieldEndDate;
    }

    public void setFieldEndDate(String fieldEndDate) {
        this.fieldEndDate = fieldEndDate;
    }

    public void setVisitMonth(String visitMonth) {
        this.visitMonth = visitMonth;
    }
    public void setRecordStatus(String recordStatus){
        this.recordStatus = recordStatus;
    }
    public String getRecordStatus(){
        return recordStatus;
    }


    public static ArrayList<Survey> ConvertToSurveyList(String json)
    {
        ArrayList<Survey> surveyArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Survey>>() {
            }.getType();


            surveyArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return surveyArrayList;

    }

}
