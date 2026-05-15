package com.md.bi.Model;

import android.database.Cursor;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class    SKU implements Serializable {
    private int id;
    private int skuId;
    private String skuDisplayName;
    private String tags;
    private String category;
    private String subCategory;
    private String companyRetail;
    private String brand;
    private String variant;
    private String size;
    private String packType;
    private String origin;
    private int setupCategoryId;
    private int setupSubCategoryId;
    private int setupCompanyRetailId;
    private int setupBrandId;
    private int setupVariantId;
    private int setupSizeId;
    private int setupPackTypeId;
    private int setupOriginId;
    private int originId;
    private int projectId;
    private String barCode;
    private String ND;
    private int stockFront;
    private int stockBack;
    private int facing;
    private int openUnits;

    private int quantity;
    private int purchasePrice;
    private int consumerPrice;
    private boolean flag;
    private String mobileTime;
    private int userId;
    private String image1;
    private long shopCode;
    private int dailyRecordId;
    private String image2;
    private String image3;
    private int MRP;
    private String guid;
    private String skuStatus;
    private String visitMonth;
    private long retailAuditStockId;
    @Override
    public String toString() {
        return "SKU{" +
                "id='" + id + '\'' +
                ", name='" + skuDisplayName + '\'' +
                ", price=" + purchasePrice +
                '}';
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSkuId() {
        return skuId;
    }

    public void setSkuId(int skuId) {
        this.skuId = skuId;
    }

    public String getSkuDisplayName() {
        return skuDisplayName;
    }

    public void setSkuDisplayName(String displayName) {
        this.skuDisplayName = displayName;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getCompanyRetail() {
        return companyRetail;
    }

    public void setCompanyRetail(String companyRetail) {
        this.companyRetail = companyRetail;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getVariant() {
        return variant;
    }

    public void setVariant(String variant) {
        this.variant = variant;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getPackType() {
        return packType;
    }

    public void setPackType(String packType) {
        this.packType = packType;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public int getSetupCategoryId() {
        return setupCategoryId;
    }

    public void setSetupCategoryId(int setupCategoryId) {
        this.setupCategoryId = setupCategoryId;
    }

    public int getSetupSubCategoryId() {
        return setupSubCategoryId;
    }

    public void setSetupSubCategoryId(int setupSubCategoryId) {
        this.setupSubCategoryId = setupSubCategoryId;
    }

    public int getSetupCompanyRetailId() {
        return setupCompanyRetailId;
    }

    public void setSetupCompanyRetailId(int setupCompanyRetailId) {
        this.setupCompanyRetailId = setupCompanyRetailId;
    }

    public int getSetupBrandId() {
        return setupBrandId;
    }

    public void setSetupBrandId(int setupBrandId) {
        this.setupBrandId = setupBrandId;
    }

    public int getSetupVariantId() {
        return setupVariantId;
    }

    public void setSetupVariantId(int setupVariantId) {
        this.setupVariantId = setupVariantId;
    }

    public int getSetupSizeId() {
        return setupSizeId;
    }

    public void setSetupSizeId(int setupSizeId) {
        this.setupSizeId = setupSizeId;
    }

    public int getSetupPackTypeId() {
        return setupPackTypeId;
    }

    public void setSetupPackTypeId(int setupPackTypeId) {
        this.setupPackTypeId = setupPackTypeId;
    }

    public int getSetupOriginId() {
        return setupOriginId;
    }

    public void setSetupOriginId(int setupOriginId) {
        this.setupOriginId = setupOriginId;
    }

    public int getOriginId() {
        return originId;
    }

    public void setOriginId(int originId) {
        this.originId = originId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }

    public String getND() {
        return ND;
    }

    public void setND(String ND) {
        this.ND = ND;
    }

    public int getStockFront() {
        return stockFront;
    }

    public void setStockFront(int stockFront) {
        this.stockFront = stockFront;
    }
public void setOpenUnits(int openUnits){this.openUnits= openUnits;}
    public int getOpenUnits(){return openUnits;}

    public int getStockBack() {
        return stockBack;
    }

    public void setStockBack(int stockBack) {
        this.stockBack = stockBack;
    }

    public int getFacing() {
        return facing;
    }

    public void setFacing(int facing) {
        this.facing = facing;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(int purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public int getConsumerPrice() {
        return consumerPrice;
    }

    public void setConsumerPrice(int consumerPrice) {
        this.consumerPrice = consumerPrice;
    }

    public boolean getFlag() {
        return flag;
    }

    public void setFlag(boolean flag) {
        this.flag = flag;
    }



    public String getMobileTime() {
        return mobileTime;
    }

    public void setMobileTime(String mobileTime) {
        this.mobileTime = mobileTime;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }


    public long getShopCode() {
        return shopCode;
    }

    public void setShopCode(long shopCode) {
        this.shopCode = shopCode;
    }

    public int getDailyRecordId() {
        return dailyRecordId;
    }

    public void setDailyRecordId(int dailyRecordId) {
        this.dailyRecordId = dailyRecordId;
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

    public String getImage3() {
        return image3;
    }

    public void setImage3(String image3) {
        this.image3 = image3;
    }

    public int getMRP() {
        return MRP;
    }

    public void setMRP(int MRP) {
        this.MRP = MRP;
    }

    public String getGuid() {
        return guid;
    }

    public void setGuid(String guid) {
        this.guid = guid;
    }

    public String getSkuStatus() {
        return skuStatus;
    }

    public void setSkuStatus(String skuStatus) {
        this.skuStatus = skuStatus;
    }
    public String getVisitMonth() {
        return visitMonth;
    }

    public void setVisitMonth(String visitMonth) {
        this.visitMonth = visitMonth;
    }

    public long getRetailAuditStockId() {
        return retailAuditStockId;
    }

    public void setRetailAuditStockId(long retailAuditStockId) {
        this.retailAuditStockId = retailAuditStockId;
    }

    public static String TABLE_NAME = "tSKU";
    public static String FIELD_ID = "Id";
    public static String FIELD_SHOP_CODE = "ShopCode";
    public static String FIELD_DISPLAY_NAME = "DisplayName";
    public static String FIELD_TAG_NAME = "TagName";
    public static String FIELD_SKU_ID = "SkuId";
    public static String FIELD_CATEGORY = "category";
    public static String FIELD_SUBCATEGORY = "subcategory";;
    public static String FIELD_COMPANY_RETAIL = "company";;
    public static String FIELD_BRAND = "brand";;
    public static String FIELD_VARIANT = "variant";;
    public static String FIELD_SIZE = "size";;
    public static String FIELD_PACK_TYPE = "packType";;
    public static String FIELD_ORIGIN = "origin";
    public static String FIELD_SETUP_CATEGORY_ID = "SetupCategoryId";
    public static String FIELD_SETUP_SUBCATEGORY_ID = "SetupSubCategoryId";
    public static String FIELD_SETUP_COMPANY_RETAIL_ID = "SetupCompanyRetailId";
    public static String FIELD_SETUP_BRAND_ID = "SetupBrandID";
    public static String FIELD_SETUP_VARIANT_ID = "SetupVariantId";
    public static String FIELD_SETUP_SIZE_ID = "SetupSizeId";
    public static String FIELD_SETUP_PACK_TYPE_ID = "SetupPackTypeId";
    public static String FIELD_SETUP_ORIGIN_ID = "SetupOrginId";
    public static String FIELD_ORIGIN_ID = "orginId";
    public static String FIELD_ND = "nd";
    public static String FIELD_STOCK_FRONT = "stockF";
    public static String FIELD_STOCK_BACK = "stockB";
    public static String FIELD_FACING = "Facing";
    public static String FIELD_QUANTITY = "Quantity";
    public static String FIELD_PURCHASE_PRICE = "purchasePrice";
    public static String FIELD_CONSUMER_PRICE = "ConsumerPrice";
    public static String FIELD_FLAG = "flag";
    public static String FIELD_BARCODE = "BarCode";
    public static String FIELD_MOBILE_TIME = "MobileTime";
    public static String FIELD_USER_ID = "UserId";
    public static String FIELD_PROJECT_ID = "ProjectId";
    public static String FIELD_IMAGE_1 = "Image1";
    public static String FIELD_IMAGE_2 = "Image2";
    public static String FIELD_IMAGE_3 = "Image3";
    public static String FIELD_MRP = "MRP";
    public static String FIELD_DAILY_RECORD_ID = "dailyRecordId";
    public static String FIELD_GUID = "guid";
    public static String FIELD_SKU_STATUS = "skuStatus";
    public static String FIELD_VISIT_MONTH = "VisitMonth";
    public static String FIELD_RETAIL_AUDIT_ID = "retailAuditId";

    public static String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
            + FIELD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
            + FIELD_SHOP_CODE + " INTEGER,"
            + FIELD_DISPLAY_NAME + " TEXT,"
            + FIELD_TAG_NAME + " TEXT,"
            + FIELD_SKU_ID + " INTEGER,"
            + FIELD_CATEGORY + " TEXT,"
            + FIELD_SUBCATEGORY + " TEXT,"
            + FIELD_COMPANY_RETAIL + " TEXT,"
            + FIELD_BRAND + " TEXT,"
            + FIELD_VARIANT + " TEXT,"
            + FIELD_SIZE + " TEXT,"
            + FIELD_PACK_TYPE + " TEXT,"
            + FIELD_ORIGIN + " TEXT,"
            + FIELD_SETUP_CATEGORY_ID + " INTEGER,"
            + FIELD_SETUP_SUBCATEGORY_ID + " INTEGER,"
            + FIELD_SETUP_COMPANY_RETAIL_ID + " INTEGER,"
            + FIELD_SETUP_BRAND_ID + " INTEGER,"
            + FIELD_SETUP_VARIANT_ID + " INTEGER,"
            + FIELD_SETUP_SIZE_ID + " INTEGER,"
            + FIELD_SETUP_PACK_TYPE_ID+ " INTEGER,"
            + FIELD_SETUP_ORIGIN_ID + " INTEGER,"
            + FIELD_ORIGIN_ID + " INTEGER,"
            + FIELD_ND + " TEXT,"
            + FIELD_STOCK_FRONT + " INTEGER,"
            + FIELD_STOCK_BACK + " INTEGER,"
            + FIELD_FACING + " INTEGER,"
            + FIELD_QUANTITY + " INTEGER,"
            + FIELD_PURCHASE_PRICE + " INTEGER,"
            + FIELD_CONSUMER_PRICE + " INTEGER,"
            + FIELD_FLAG + " INTEGER,"
            + FIELD_BARCODE + " INTEGER,"
            + FIELD_MOBILE_TIME + " TEXT,"
            + FIELD_USER_ID + " INTEGER,"
            + FIELD_PROJECT_ID + " INTEGER,"
            + FIELD_IMAGE_1 + " TEXT,"
            + FIELD_IMAGE_2 + " TEXT,"
            + FIELD_IMAGE_3 + " TEXT,"
            + FIELD_MRP + " INTEGER,"
            + FIELD_DAILY_RECORD_ID + " INTEGER,"
            + FIELD_GUID+ " TEXT,"
            + FIELD_SKU_STATUS + " TEXT,"
            + FIELD_VISIT_MONTH + " TEXT,"
            + FIELD_RETAIL_AUDIT_ID + " INTEGER"
            + ")";

    public static String DROP_TABLE = "DROP TABLE IF EXISTS " + TABLE_NAME;


    public static String SELECT_QUERY = "SELECT * FROM " + TABLE_NAME;


    public static String getDataByShopCode(long shopCode)
    {

        String QUERY = "SELECT * FROM " + TABLE_NAME + " WHERE " + FIELD_SHOP_CODE +" = "+ shopCode ;
        return QUERY;
    }
    public static String getDataByShopCodeByCategory(long shopCode,int categoryId)
    {

        String QUERY = "SELECT * FROM " + TABLE_NAME + " WHERE " + FIELD_SHOP_CODE +" = "+ shopCode +
                " AND " + FIELD_SETUP_CATEGORY_ID +" = " + categoryId;
        return QUERY;
    }

    public static SKU ConvertToEntity(Cursor cursor) {
        SKU sku = new SKU();
        try{
            // AppLogger.i("DB cursor", ""+cursor.getColumnCount());
            sku.setId(cursor.getInt(0));
            sku.setShopCode(cursor.getLong(1));
            sku.setSkuDisplayName(cursor.getString(2));
            sku.setTags(cursor.getString(3));
            sku.setSkuId(cursor.getInt(4));
            sku.setCategory(cursor.getString(5));
            sku.setSubCategory(cursor.getString(6));
            sku.setCompanyRetail(cursor.getString(7));
            sku.setBrand(cursor.getString(8));
            sku.setVariant(cursor.getString(9));
            sku.setSize(cursor.getString(10));
            sku.setPackType(cursor.getString(11  ));
            sku.setOrigin(cursor.getString(12));
            sku.setSetupCategoryId(cursor.getInt(13));
            sku.setSetupSubCategoryId(cursor.getInt(14));
            sku.setSetupCompanyRetailId(cursor.getInt(15));
            sku.setSetupBrandId(cursor.getInt(16));
            sku.setSetupVariantId(cursor.getInt(17));
            sku.setSetupSizeId(cursor.getInt(18));
            sku.setSetupPackTypeId(cursor.getInt(19));
            sku.setSetupOriginId(cursor.getInt(20));
            sku.setOriginId(cursor.getInt(21));
            sku.setND(cursor.getString(22));
            sku.setStockFront(cursor.getInt(23));
            sku.setStockBack(cursor.getInt(24));
            sku.setFacing(cursor.getInt(25));
            sku.setQuantity(cursor.getInt(26));
            sku.setPurchasePrice(cursor.getInt(27));
            sku.setConsumerPrice(cursor.getInt(28));
            sku.setFlag(cursor.getInt(29) == 1);
            sku.setBarCode(cursor.getString(30));
            sku.setMobileTime(cursor.getString(31));
            sku.setUserId(cursor.getInt(32));
            sku.setProjectId(cursor.getInt(33));
            sku.setImage1(cursor.getString(34));
            sku.setImage2(cursor.getString(35));
            sku.setImage3(cursor.getString(36));
            sku.setMRP(cursor.getInt(37));
            sku.setDailyRecordId(cursor.getInt(38));
            sku.setGuid(cursor.getString(39));
            sku.setSkuStatus(cursor.getString(40));
            sku.setVisitMonth(cursor.getString(41));
            sku.setRetailAuditStockId(cursor.getLong(42));
        }
        catch (Exception ex)
        {
            //  AppLogger.i("cursor Exception", ""+ex.getMessage().toString());
        }

        return sku;

    }
    public static ArrayList<SKU> ConvertToList(String json  )
    {
        ArrayList<SKU> skuArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<SKU>>() {
            }.getType();
            skuArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return skuArrayList;

    }



    public  static  SKU getSKU(String barcode, String skuJSON)
    {

        SKU skuFind = null;
        ArrayList<SKU> skuArrayList =  SKU.ConvertToList(skuJSON);
        for(SKU sku : skuArrayList){
            if(sku.getBarCode()!=null && sku.getBarCode().equalsIgnoreCase(barcode))
            {
                skuFind =  sku;
                break;

            }
            //something here
        }
        return skuFind;
    }
}
