package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;


public class Shop implements Serializable {

    private long id;
    private String guid;
    private int userId;
    private int projectId;
    private int sectionId;
    private int questionnaireId;
    private double lat;
    private double lng;
    private String shopFaciaImage;
    private String shopImage1;
    private String shopImage2;
    private String shopImage3;
    private String categoryImage1;
    private String categoryImage2;
    private String categoryImage3;
    private String answerJSON;
    private String parseJSON;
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
    private String signBoardImg;
    private long LOI;
    private List<DisplayMeta> displayMeta;
    private String surveyNature;
    private long shopCode;
    private String syncStatus;
    private String comment;
    private String marketIntelligenceImage1;
    private String marketIntelligenceImage2;
    private String marketIntelligenceImage3;
    private String audioPath;
    private String shopClassification;
    private String imgDetergent;
    private String imgSoapAndBeauty;
    private String imgShampoo;
    private List<String> stringList;
    private List<SKU> RetailAudit_Stocks;
    private long RetailAuditResponseId;
    private String sourceAnswerJSON;
    private boolean isShopProfileUpdated;
    private String visitMonth;
    private String fieldStartDate;
    private String fieldEndDate;
    private List<SourceOfPurchase> RetailAudit_Sops;
    private List<Posm> RetailAudit_POSMs;
    public long getId() {
        return id;
    }
    private long dailyRecordId;
    private String fakeLocation;
    private String recordStatus;
    private String regionInfo;
    private String quotaItem;
    private String quotaStatus;
    private String roleGroup;
    private long shopReplacementCode;
    private String PanelStatus;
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

    public String getShopFaciaImage() {
        return shopFaciaImage;
    }

    public void setShopFaciaImage(String shopFaciaImage) {
        this.shopFaciaImage = shopFaciaImage;
    }

    public String getShopImage1() {
        return shopImage1;
    }

    public void setShopImage1(String shopImage1) {
        this.shopImage1 = shopImage1;
    }

    public String getShopImage2() {
        return shopImage2;
    }

    public void setShopImage2(String shopImage2) {
        this.shopImage2 = shopImage2;
    }

    public String getShopImage3() {
        return shopImage3;
    }

    public void setShopImage3(String shopImage3) {
        this.shopImage3 = shopImage3;
    }

    public String getAnswerJSON() {
        return answerJSON;
    }

    public void setAnswerJSON(String answerJSON) {
        this.answerJSON = answerJSON;
    }

    public String getParseJSON() {
        return parseJSON;
    }

    public void setParseJSON(String parseJSON) {
        this.parseJSON = parseJSON;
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


    public String getCategoryImage1() {
        return categoryImage1;
    }

    public void setCategoryImage1(String categoryImage1) {
        this.categoryImage1 = categoryImage1;
    }

    public String getCategoryImage2() {
        return categoryImage2;
    }

    public void setCategoryImage2(String categoryImage2) {
        this.categoryImage2 = categoryImage2;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }


    public String getSignBoardImg() {
        return signBoardImg;
    }

    public void setSignBoardImg(String signBoardImg) {
        this.signBoardImg = signBoardImg;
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

    public long getShopCode() {
        return shopCode;
    }

    public void setShopCode(long shopCode) {
        this.shopCode = shopCode;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getMarketIntelligenceImage1() {
        return marketIntelligenceImage1;
    }

    public void setMarketIntelligenceImage1(String marketIntelligenceImage1) {
        this.marketIntelligenceImage1 = marketIntelligenceImage1;
    }

    public String getMarketIntelligenceImage2() {
        return marketIntelligenceImage2;
    }

    public void setMarketIntelligenceImage2(String marketIntelligenceImage2) {
        this.marketIntelligenceImage2 = marketIntelligenceImage2;
    }

    public String getMarketIntelligenceImage3() {
        return marketIntelligenceImage3;
    }

    public void setMarketIntelligenceImage3(String marketIntelligenceImage3) {
        this.marketIntelligenceImage3 = marketIntelligenceImage3;
    }

    public String getCategoryImage3() {
        return categoryImage3;
    }

    public void setCategoryImage3(String categoryImage3) {
        this.categoryImage3 = categoryImage3;
    }

    public String getAudioPath() {
        return audioPath;
    }

    public void setAudioPath(String audioPath) {
        this.audioPath = audioPath;
    }

    public String getShopClassification() {
        return shopClassification;
    }

    public void setShopClassification(String shopClassification) {
        this.shopClassification = shopClassification;
    }

    public String getImgDetergent() {
        return imgDetergent;
    }

    public void setImgDetergent(String imgDetergent) {
        this.imgDetergent = imgDetergent;
    }

    public String getImgSoapAndBeauty() {
        return imgSoapAndBeauty;
    }

    public void setImgSoapAndBeauty(String imgSoapAndBeauty) {
        this.imgSoapAndBeauty = imgSoapAndBeauty;
    }

    public String getImgShampoo() {
        return imgShampoo;
    }

    public void setImgShampoo(String imgShampoo) {
        this.imgShampoo = imgShampoo;
    }

    public List<String> getStringList() {
        return stringList;
    }

    public void setStringList(List<String> stringList) {
        this.stringList = stringList;
    }

    public List<SKU> getRetailAudit_Stocks() {
        return RetailAudit_Stocks;
    }

    public void setRetailAudit_Stocks(List<SKU> retailAudit_Stocks) {
        RetailAudit_Stocks = retailAudit_Stocks;
    }

    public long getRetailAuditResponseId() {
        return RetailAuditResponseId;
    }

    public void setRetailAuditResponseId(long retailAuditResponseId) {
        RetailAuditResponseId = retailAuditResponseId;
    }

    public String getSourceAnswerJSON() {
        return sourceAnswerJSON;
    }

    public void setSourceAnswerJSON(String sourceAnswerJSON) {
        this.sourceAnswerJSON = sourceAnswerJSON;
    }

    public boolean isShopProfileUpdated() {
        return isShopProfileUpdated;
    }

    public void setShopProfileUpdated(boolean shopProfileUpdated) {
        isShopProfileUpdated = shopProfileUpdated;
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

    public List<SourceOfPurchase> getRetailAudit_Sops() {
        return RetailAudit_Sops;
    }

    public void setRetailAudit_Sops(List<SourceOfPurchase> retailAudit_Sops) {
        RetailAudit_Sops = retailAudit_Sops;
    }

    public List<Posm> getRetailAudit_POSMs() {
        return RetailAudit_POSMs;
    }

    public void setRetailAudit_POSMs(List<Posm> retailAudit_POSMs) {
        RetailAudit_POSMs = retailAudit_POSMs;
    }

    public long getDailyRecordId() {
        return dailyRecordId;
    }

    public void setDailyRecordId(long dailyRecordId) {
        this.dailyRecordId = dailyRecordId;
    }

    public String getFakeLocation() {
        return fakeLocation;
    }

    public void setFakeLocation(String fakeLocation) {
        this.fakeLocation = fakeLocation;
    }

    public String getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(String recordStatus) {
        this.recordStatus = recordStatus;
    }

    public String getRegionInfo() {
        return regionInfo;
    }

    public void setRegionInfo(String regionInfo) {
        this.regionInfo = regionInfo;
    }

    public String getQuotaItem() {
        return quotaItem;
    }

    public void setQuotaItem(String quotaItem) {
        this.quotaItem = quotaItem;
    }

    public String getQuotaStatus() {
        return quotaStatus;
    }

    public void setQuotaStatus(String quotaStatus) {
        this.quotaStatus = quotaStatus;
    }

    public String getRoleGroup() {
        return roleGroup;
    }

    public void setRoleGroup(String roleGroup) {
        this.roleGroup = roleGroup;
    }

    public long getShopReplacementCode() {
        return shopReplacementCode;
    }

    public void setShopReplacementCode(long shopReplacementCode) {
        this.shopReplacementCode = shopReplacementCode;
    }

    public String getPanelStatus() {
        return PanelStatus;
    }

    public void setPanelStatus(String panelStatus) {
        PanelStatus = panelStatus;
    }




    public static ArrayList<Shop> ConvertToShopList(String json)
    {
        ArrayList<Shop> surveyArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Shop>>() {
            }.getType();


            surveyArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return surveyArrayList;

    }

}
