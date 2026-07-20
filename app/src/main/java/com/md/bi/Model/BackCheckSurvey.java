package com.md.bi.Model;

import java.io.Serializable;

public class BackCheckSurvey implements Serializable {

    private int id;
    private int userId;
    private int projectId;
    private int questionnaireId;
    private int sectionId;
    private double lat;
    private double lng;
    private String startTime;
    private String endTime;
    private String subAreaName;
    private int subAreaId;
    private int countryId;
    private int stateId;
    private int cityId;
    private int superAreaId;
    private int areaId;
    private int level;
    private long LOI;
    private long responseCode;
    private String visitMonth;
    private String answerJSON;
    private String qnrJSON;
    private String surveyAssets;
    private String fieldStartDate;
    private String fieldEndDate;
    private String GUID;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public void setSectionId(int sectionId){
        this.sectionId = sectionId;
    }
    public int getSectionId(){
        return sectionId;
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


    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getSubAreaName() {
        return subAreaName;
    }

    public void setSubAreaName(String subAreaName) {
        this.subAreaName = subAreaName;
    }

    public int getSubAreaId() {
        return subAreaId;
    }

    public void setSubAreaId(int subAreaId) {
        this.subAreaId = subAreaId;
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

    public long getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(long responseCode) {
        this.responseCode = responseCode;
    }



    public String getVisitMonth() {
        return visitMonth;
    }

    public void setVisitMonth(String visitMonth) {
        this.visitMonth = visitMonth;
    }

    public String getAnswerJSON() {
        return answerJSON;
    }

    public void setAnswerJSON(String answerJSON) {
        this.answerJSON = answerJSON;
    }

    public String getQnrJSON() {
        return qnrJSON;
    }

    public void setQnrJSON(String qnrJSON) {
        this.qnrJSON = qnrJSON;
    }

    public int getQuestionnaireId() {
        return questionnaireId;
    }

    public void setQuestionnaireId(int questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    public String getSurveyAssets() {
        return surveyAssets;
    }

    public void setSurveyAssets(String surveyAssets) {
        this.surveyAssets = surveyAssets;
    }

    public void setFieldStartDate(String fieldStartDate){
        this.fieldStartDate = fieldStartDate;
    }
    public String getFieldStartDate(){
        return fieldStartDate;
    }
    public void setFieldEndDate(String fieldEndDate){
        this.fieldEndDate = fieldEndDate;
    }
    public String getFieldEndDate(){
        return fieldEndDate;
    }
    public void setGUID(String guid){
        this.GUID = guid;
    }
    public String getGUID(){
        return GUID;
    }

}
