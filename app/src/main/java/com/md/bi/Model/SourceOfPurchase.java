package com.md.bi.Model;

import android.database.Cursor;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.md.bi.logger.AppLogger;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;


public class SourceOfPurchase implements Serializable {
    private int id;
    private String categoryName;
    private long shopCode;
    private int categoryId;
    private String brandName;
    private String packType;
    private int directFromCompany;
    private int wholesale;
    private int other;
    private int projectId;
    private int userId;
    private String mobileTime;
    private int dailyRecordId;
    private int imtLmt;
    private int metro;
    private int carrefour;
    private int subD;
    private String visitMonth;
    private long sourceOfPurchaseId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public long getShopCode() {
        return shopCode;
    }

    public void setShopCode(long shopCode) {
        this.shopCode = shopCode;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getPackType() {
        return packType;
    }

    public void setPackType(String packType) {
        this.packType = packType;
    }

    public int getDirectFromCompany() {
        return directFromCompany;
    }

    public void setDirectFromCompany(int directFromCompany) {
        this.directFromCompany = directFromCompany;
    }

    public int getWholesale() {
        return wholesale;
    }

    public void setWholesale(int wholesale) {
        this.wholesale = wholesale;
    }

    public int getOther() {
        return other;
    }

    public void setOther(int other) {
        this.other = other;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getMobileTime() {
        return mobileTime;
    }

    public void setMobileTime(String mobileTime) {
        this.mobileTime = mobileTime;
    }

    public int getDailyRecordId() {
        return dailyRecordId;
    }

    public void setDailyRecordId(int dailyRecordId) {
        this.dailyRecordId = dailyRecordId;
    }

    public int getImtLmt() {
        return imtLmt;
    }

    public void setImtLmt(int imtLmt) {
        this.imtLmt = imtLmt;
    }

    public int getMetro() {
        return metro;
    }

    public void setMetro(int metro) {
        this.metro = metro;
    }

    public int getCarrefour() {
        return carrefour;
    }

    public void setCarrefour(int carrefour) {
        this.carrefour = carrefour;
    }

    public int getSubD() {
        return subD;
    }

    public void setSubD(int subD) {
        this.subD = subD;
    }
    public String getVisitMonth() {
        return visitMonth;
    }

    public void setVisitMonth(String visitMonth) {
        this.visitMonth = visitMonth;
    }

    public long getSourceOfPurchaseId() {
        return sourceOfPurchaseId;
    }

    public void setSourceOfPurchaseId(long sourceOfPurchaseId) {
        this.sourceOfPurchaseId = sourceOfPurchaseId;
    }

    public static String TABLE_NAME = "tSourceOfPurchase";
    public static String FIELD_ID = "Id";
    public static String FIELD_CAT_NAME = "CatName";
    public static String FIELD_CAT_ID = "CatId";
    public static String FIELD_SHOP_CODE = "shopCode";
    public static String FIELD_BRAND_NAME = "brandName";
    public static String FIELD_PACK_TYPE = "packType";
    public static String FIELD_DIRECT_FROM_COMPANY = "DirectFromCompany";
    public static String FIELD_WHOLESALE = "Wholesale";
    public static String FIELD_OTHER = "Other";
    public static String FIELD_PROJECT_ID = "projectId";
    public static String FIELD_USER_ID = "UserId";
    public static String FIELD_MOBILE_TIME = "MobileTime";
    public static String FIELD_DAILY_RECORD_ID = "dailyRecordId";
    public static String FIELD_IMT_LMT = "IMTLMT";
    public static String FIELD_METRO = "Metro";
    public static String FIELD_CARREFOUR = "Carrefour";
    public static String FIELD_SUB_D = "SubD";
    public static String FIELD_VISIT_MONTH = "VisitMonth";
    public static String FIELD_SOURCE_OF_PURCHASE_ID = "SourceOfPurchase";

    public static String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + FIELD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + FIELD_CAT_NAME + " INTEGER,"
            + FIELD_CAT_ID + " INTEGER,"
            + FIELD_SHOP_CODE + " INTEGER,"
            + FIELD_BRAND_NAME + " INTEGER,"
            + FIELD_PACK_TYPE + " INTEGER,"
            + FIELD_DIRECT_FROM_COMPANY + " TEXT,"
            + FIELD_WHOLESALE + " TEXT,"
            + FIELD_OTHER + " TEXT,"
            + FIELD_PROJECT_ID + " INTEGER,"
            + FIELD_USER_ID + " INTEGER,"
            + FIELD_MOBILE_TIME + " TEXT,"
            + FIELD_DAILY_RECORD_ID + " INTEGER,"
            + FIELD_IMT_LMT + " INTEGER,"
            + FIELD_METRO + " INTEGER,"
            + FIELD_CARREFOUR + " INTEGER,"
            + FIELD_SUB_D + " INTEGER,"
            + FIELD_VISIT_MONTH + " TEXT,"
            + FIELD_SOURCE_OF_PURCHASE_ID + " INTEGER"
            + ")";

    public static String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;


    public static String SELECT_QUERY = "SELECT * FROM " + TABLE_NAME;
    public static String getSurvey(long shopCode)
    {

        String QUERY = "SELECT * FROM " + TABLE_NAME + " WHERE " + FIELD_SHOP_CODE +" = "+ shopCode ;
        return QUERY;
    }
    public static SourceOfPurchase ConvertToEntity(Cursor cursor) {
        SourceOfPurchase sourceOfPurchase = new SourceOfPurchase();
        try{
             AppLogger.i("DB cursor", ""+cursor.getColumnCount());
            sourceOfPurchase.setId(cursor.getInt(0));
            sourceOfPurchase.setCategoryName(cursor.getString(1));
            sourceOfPurchase.setCategoryId(cursor.getInt(2));
            sourceOfPurchase.setShopCode(cursor.getLong(3));
            sourceOfPurchase.setBrandName(cursor.getString(4));
            sourceOfPurchase.setPackType(cursor.getString(5));
            sourceOfPurchase.setDirectFromCompany(cursor.getInt(6));
            sourceOfPurchase.setWholesale(cursor.getInt(7));
            sourceOfPurchase.setOther(cursor.getInt(8));
            sourceOfPurchase.setProjectId(cursor.getInt(9));
            sourceOfPurchase.setUserId(cursor.getInt(10));
            sourceOfPurchase.setMobileTime(cursor.getString(11));
            sourceOfPurchase.setDailyRecordId(cursor.getInt(12));
            sourceOfPurchase.setImtLmt(cursor.getInt(13));
            sourceOfPurchase.setMetro(cursor.getInt(14));
            sourceOfPurchase.setCarrefour(cursor.getInt(15));
            sourceOfPurchase.setSubD(cursor.getInt(16));
            sourceOfPurchase.setVisitMonth(cursor.getString(17));
            sourceOfPurchase.setSourceOfPurchaseId(cursor.getLong(18));

        }
        catch (Exception ex)
        {
              AppLogger.i("cursor Exception", ""+ex.getMessage().toString());
        }
        return sourceOfPurchase;

    }

    public static ArrayList<SourceOfPurchase> ConvertToList(String json)
    {
        ArrayList<SourceOfPurchase> retailAudits = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<SourceOfPurchase>>() {
            }.getType();
            retailAudits = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return retailAudits;

    }
}
