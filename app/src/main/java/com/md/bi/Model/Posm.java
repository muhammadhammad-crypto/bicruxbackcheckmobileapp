package com.md.bi.Model;

import android.database.Cursor;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.md.bi.logger.AppLogger;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class Posm implements Serializable {
    private int id;
    private String categoryName;
    private int categoryId;
    private long shopCode;
    private String brandName;
    private String posm;
    private int inside;
    private int outside;
    private String image1;
    private String image2;
    private int projectId;
    private int userId;
    private String mobileTime;
    private int dailyRecordId;
    private int none;
    private String visitMonth;
    private long posmId;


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

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public long getShopCode() {
        return shopCode;
    }

    public void setShopCode(long shopCode) {
        this.shopCode = shopCode;
    }

    public String getPosm() {
        return posm;
    }

    public void setPosm(String posm) {
        this.posm = posm;
    }

    public int getInside() {
        return inside;
    }

    public void setInside(int inside) {
        this.inside = inside;
    }

    public int getOutside() {
        return outside;
    }

    public void setOutside(int outside) {
        this.outside = outside;
    }

    public String getImage1() {
        return image1;
    }

    public void setImage1(String image1) {
        this.image1 = image1;
    }

    public String getImage2() {
        return image2;
    }

    public void setImage2(String image2) {
        this.image2 = image2;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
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

    public int getNone() {
        return none;
    }

    public void setNone(int none) {
        this.none = none;
    }

    public String getVisitMonth() {
        return visitMonth;
    }

    public void setVisitMonth(String visitMonth) {
        this.visitMonth = visitMonth;
    }

    public long getPosmId() {
        return posmId;
    }

    public void setPosmId(long posmId) {
        this.posmId = posmId;
    }

    public static String TABLE_NAME = "tPOSM";
    public static String FIELD_ID = "Id";
    public static String FIELD_CAT_NAME = "CatName";
    public static String FIELD_CAT_ID = "CatId";
    public static String FIELD_SHOP_CODE = "shopCode";
    public static String FIELD_BRAND_NAME = "brandName";
    public static String FIELD_POSM = "posm";
    public static String FIELD_INSIDE = "Inside";
    public static String FIELD_OUTSIDE = "Outside";
    public static String FIELD_IMAGE1 = "Image1";
    public static String FIELD_IMAGE2 = "Image2";
    public static String FIELD_PROJECT_ID = "ProjectId";
    public static String FIELD_USER_ID = "UserId";
    public static String FIELD_MOBILE_TIME = "MobileTime";
    public static String FIELD_DAILY_RECORD_ID = "DailyRecordId";
    public static String FIELD_NONE = "None";
    public static String FIELD_VISIT_MONTH = "VisitMonth";
    public static String FIELD_POSM_ID= "PosmId";

    public static String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + FIELD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + FIELD_CAT_NAME + " INTEGER,"
            + FIELD_CAT_ID + " INTEGER,"
            + FIELD_SHOP_CODE + " INTEGER,"
            + FIELD_BRAND_NAME + " INTEGER,"
            + FIELD_POSM + " INTEGER,"
            + FIELD_INSIDE + " TEXT,"
            + FIELD_OUTSIDE + " TEXT,"
            + FIELD_IMAGE1 + " TEXT,"
            + FIELD_IMAGE2 + " TEXT,"
            + FIELD_PROJECT_ID + " INTEGER,"
            + FIELD_USER_ID + " INTEGER,"
            + FIELD_MOBILE_TIME + " TEXT,"
            + FIELD_DAILY_RECORD_ID + " INTEGER,"
            + FIELD_NONE + " INTEGER,"
            + FIELD_VISIT_MONTH + " TEXT,"
            + FIELD_POSM_ID + " INTEGER"
            + ")";

    public static String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;

    public static String ALTER_TABLE = "ALTER TABLE "+ TABLE_NAME+" ADD COLUMN "+FIELD_NONE+" INTEGER" ;

    public static String SELECT_QUERY = "SELECT * FROM " + TABLE_NAME;
    public static String getSurvey(long shopCode)
    {

        String QUERY = "SELECT * FROM " + TABLE_NAME + " WHERE " + FIELD_SHOP_CODE +" = "+ shopCode ;
        return QUERY;
    }
    public static Posm ConvertToEntity(Cursor cursor) {
        Posm posm = new Posm();
        try{
            AppLogger.i("DB cursor", ""+cursor.getColumnCount());
            posm.setId(cursor.getInt(0));
            posm.setCategoryName(cursor.getString(1));
            posm.setCategoryId(cursor.getInt(2));
            posm.setShopCode(cursor.getLong(3));
            posm.setBrandName(cursor.getString(4));
            posm.setPosm(cursor.getString(5));
            posm.setInside(cursor.getInt(6));
            posm.setOutside(cursor.getInt(7));
            posm.setImage1(cursor.getString(8));
            posm.setImage2(cursor.getString(9));
            posm.setProjectId(cursor.getInt(10));
            posm.setUserId(cursor.getInt(11));
            posm.setMobileTime(cursor.getString(12));
            posm.setDailyRecordId(cursor.getInt(13));
            posm.setNone(cursor.getInt(14));
            posm.setVisitMonth(cursor.getString(15));
            posm.setPosmId(cursor.getLong(16));
        }
        catch (Exception ex)
        {
             AppLogger.i("cursor Exception", ""+ex.getMessage().toString());
        }

        return posm;

    }

    public static ArrayList<Posm> ConvertToList(String json)
    {
        ArrayList<Posm> retailAudits = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Posm>>() {
            }.getType();
            retailAudits = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return retailAudits;

    }
}
