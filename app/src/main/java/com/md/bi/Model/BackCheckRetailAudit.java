package com.md.bi.Model;

import java.io.Serializable;
import java.util.List;

public class BackCheckRetailAudit implements Serializable {

    private int id;
    private int userId;
    private int projectId;
    private double lat;
    private double lng;
    private String shopFaciaImage;
    List<Category> categoryList;
    String categoryJSON;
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
    private long shopCode;
    private String channel;
    private String shopClassification;
    private List<SKU> originalShopSKUS;
    private List<SKU> backCheckSKUS;
    private List<SKU> originalSkipSKUS;
    private List<SKU> manuallyAddedSKUS;
    private List<BackCheckComparisonSku> backCheckComparisonSkus;
    private String originalShopSKUSJSON;
    private String backCheckSKUSJSON;
    private String originalSkipSKUSJSON;
    private String manuallyAddedSKUSJSON;
    private String backCheckComparisonSkusJSON;
    private String visitMonth;
    private String audioPath;

    private String audioPathAddNewSku;
    private String backCheckStatus;
    private BackCheckSKUSetting backCheckSkuSettings;
    private List<Category> allDistinctCategories;

    public BackCheckSKUSetting getBackCheckSKUSetting(){
        return backCheckSkuSettings;
    }
    public void setBackCheckSKUSetting(BackCheckSKUSetting backCheckSkuSettings){
        this.backCheckSkuSettings = backCheckSkuSettings;
    }
    public List<Category>  getAllDistinctCategories(){
        return allDistinctCategories;
    }
    public void setAllDistinctCategories(List<Category> categories){
        this.allDistinctCategories = categories;
    }
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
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

    public String getShopFaciaImage() {
        return shopFaciaImage;
    }

    public void setShopFaciaImage(String shopFaciaImage) {
        this.shopFaciaImage = shopFaciaImage;
    }

    public List<Category> getCategoryList() {
        return categoryList;
    }

    public void setCategoryList(List<Category> categoryList) {
        this.categoryList = categoryList;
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

    public long getShopCode() {
        return shopCode;
    }

    public void setShopCode(long shopCode) {
        this.shopCode = shopCode;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getShopClassification() {
        return shopClassification;
    }

    public void setShopClassification(String shopClassification) {
        this.shopClassification = shopClassification;
    }

    public List<SKU> getOriginalShopSKUS() {
        return originalShopSKUS;
    }

    public void setOriginalShopSKUS(List<SKU> originalShopSKUS) {
        this.originalShopSKUS = originalShopSKUS;
    }

    public List<SKU> getBackCheckSKUS() {
        return backCheckSKUS;
    }

    public void setBackCheckSKUS(List<SKU> backCheckSKUS) {
        this.backCheckSKUS = backCheckSKUS;
    }

    public List<SKU> getOriginalSkipSKUS() {
        return originalSkipSKUS;
    }

    public void setOriginalSkipSKUS(List<SKU> originalSkipSKUS) {
        this.originalSkipSKUS = originalSkipSKUS;
    }

    public String getVisitMonth() {
        return visitMonth;
    }

    public void setVisitMonth(String visitMonth) {
        this.visitMonth = visitMonth;
    }

    public String getCategoryJSON() {
        return categoryJSON;
    }

    public void setCategoryJSON(String categoryJSON) {
        this.categoryJSON = categoryJSON;
    }

    public String getOriginalShopSKUSJSON() {
        return originalShopSKUSJSON;
    }

    public void setOriginalShopSKUSJSON(String originalShopSKUSJSON) {
        this.originalShopSKUSJSON = originalShopSKUSJSON;
    }

    public String getBackCheckSKUSJSON() {
        return backCheckSKUSJSON;
    }

    public void setBackCheckSKUSJSON(String backCheckSKUSJSON) {
        this.backCheckSKUSJSON = backCheckSKUSJSON;
    }

    public String getOriginalSkipSKUSJSON() {
        return originalSkipSKUSJSON;
    }

    public void setOriginalSkipSKUSJSON(String originalSkipSKUSJSON) {
        this.originalSkipSKUSJSON = originalSkipSKUSJSON;
    }

    public String getAudioPath() {
        return audioPath;
    }


    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }
    public String getAudioPathAddNewSku() {
        return audioPathAddNewSku;
    }
    public void setAudioPathAddNewSku(String audioPath) {
        this.audioPathAddNewSku = audioPath;
    }
    public List<SKU> getManuallyAddedSKUS() {
        return manuallyAddedSKUS;
    }

    public void setManuallyAddedSKUS(List<SKU> manuallyAddedSKUS) {
        this.manuallyAddedSKUS = manuallyAddedSKUS;
    }

    public String getManuallyAddedSKUSJSON() {
        return manuallyAddedSKUSJSON;
    }

    public void setManuallyAddedSKUSJSON(String manuallyAddedSKUSJSON) {
        this.manuallyAddedSKUSJSON = manuallyAddedSKUSJSON;
    }

    public List<BackCheckComparisonSku> getBackCheckComparisonSkus() {
        return backCheckComparisonSkus;
    }

    public void setBackCheckComparisonSkus(List<BackCheckComparisonSku> backCheckComparisonSkus) {
        this.backCheckComparisonSkus = backCheckComparisonSkus;
    }

    public String getBackCheckComparisonSkusJSON() {
        return backCheckComparisonSkusJSON;
    }

    public void setBackCheckComparisonSkusJSON(String backCheckComparisonSkusJSON) {
        this.backCheckComparisonSkusJSON = backCheckComparisonSkusJSON;
    }

    public String getBackCheckStatus() {
        return backCheckStatus;
    }

    public void setBackCheckStatus(String backCheckStatus) {
        this.backCheckStatus = backCheckStatus;
    }
}
