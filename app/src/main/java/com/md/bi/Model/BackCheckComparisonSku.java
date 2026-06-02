package com.md.bi.Model;

import java.io.Serializable;

public class BackCheckComparisonSku implements Serializable {
    private int id;
    private int skuId;
    private String displayName;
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

    private String original_ND;
    private String backcheck_ND;

    private int original_stockFront;
    private int backcheck_stockFront;

    private int original_stockBack;
    private int backcheck_stockBack;

    private int original_facing;
    private int backcheck_facing;

    private int original_openUnits;
    private int backcheck_openUnits;

    private int original_quantity;
    private int backcheck_quantity;

    private int original_purchasePrice;
    private int backcheck_purchasePrice;

    private int original_consumerPrice;
    private int backcheck_consumerPrice;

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

    public BackCheckComparisonSku() {
    }

    /**
     * Method to initialize and populate the comparison object from original and backcheck SKUs.
     */
    public void populate(SKU original, SKU backcheck) {
        if (original != null) {
            this.skuId = original.getSkuId();
            this.displayName = original.getSkuDisplayName();
            this.tags = original.getTags();
            this.category = original.getCategory();
            this.subCategory = original.getSubCategory();
            this.companyRetail = original.getCompanyRetail();
            this.brand = original.getBrand();
            this.variant = original.getVariant();
            this.size = original.getSize();
            this.packType = original.getPackType();
            this.origin = original.getOrigin();
            this.setupCategoryId = original.getSetupCategoryId();
            this.setupSubCategoryId = original.getSetupSubCategoryId();
            this.setupCompanyRetailId = original.getSetupCompanyRetailId();
            this.setupBrandId = original.getSetupBrandId();
            this.setupVariantId = original.getSetupVariantId();
            this.setupSizeId = original.getSetupSizeId();
            this.setupPackTypeId = original.getSetupPackTypeId();
            this.setupOriginId = original.getSetupOriginId();
            this.originId = original.getOriginId();
            this.projectId = original.getProjectId();
            this.barCode = original.getBarCode();
            this.shopCode = original.getShopCode();
            this.dailyRecordId = original.getDailyRecordId();
            this.MRP = original.getMRP();
            this.guid = original.getGuid();
            this.visitMonth = original.getVisitMonth();
            this.retailAuditStockId = original.getRetailAuditStockId();
            
            this.original_ND = original.getND();
            this.original_stockFront = original.getStockFront();
            this.original_stockBack = original.getStockBack();
            this.original_facing = original.getFacing();
            this.original_openUnits = original.getOpenUnits();
            this.original_quantity = original.getQuantity();
            this.original_purchasePrice = original.getPurchasePrice();
            this.original_consumerPrice = original.getConsumerPrice();
        }

        if (backcheck != null) {
            this.backcheck_ND = backcheck.getND();
            this.backcheck_stockFront = backcheck.getStockFront();
            this.backcheck_stockBack = backcheck.getStockBack();
            this.backcheck_facing = backcheck.getFacing();
            this.backcheck_openUnits = backcheck.getOpenUnits();
            this.backcheck_quantity = backcheck.getQuantity();
            this.backcheck_purchasePrice = backcheck.getPurchasePrice();
            this.backcheck_consumerPrice = backcheck.getConsumerPrice();
            this.flag = backcheck.getFlag();
            this.mobileTime = backcheck.getMobileTime();
            this.userId = backcheck.getUserId();
            this.image1 = backcheck.getImage1();
            this.image2 = backcheck.getImage2();
            this.image3 = backcheck.getImage3();

            // If some fields were missing in original but available in backcheck
            if (this.skuId == 0) this.skuId = backcheck.getSkuId();
            if (this.displayName == null) this.displayName = backcheck.getSkuDisplayName();
            if (this.shopCode == 0) this.shopCode = backcheck.getShopCode();
            if (this.projectId == 0) this.projectId = backcheck.getProjectId();
            if (this.visitMonth == null) this.visitMonth = backcheck.getVisitMonth();
        }
    }

    @Override
    public String toString() {
        return "ComparisonSKU{" +
                "id=" + id +
                ", name='" + displayName + '\'' +
                ", flag=" + flag +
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
        return displayName;
    }

    public void setSkuDisplayName(String displayName) {
        this.displayName = displayName;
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

    public String getOriginal_ND() {
        return original_ND;
    }

    public void setOriginal_ND(String original_ND) {
        this.original_ND = original_ND;
    }

    public String getBackcheck_ND() {
        return backcheck_ND;
    }

    public void setBackcheck_ND(String backcheck_ND) {
        this.backcheck_ND = backcheck_ND;
    }

    public int getOriginal_stockFront() {
        return original_stockFront;
    }

    public void setOriginal_stockFront(int original_stockFront) {
        this.original_stockFront = original_stockFront;
    }

    public int getBackcheck_stockFront() {
        return backcheck_stockFront;
    }

    public void setBackcheck_stockFront(int backcheck_stockFront) {
        this.backcheck_stockFront = backcheck_stockFront;
    }

    public int getOriginal_stockBack() {
        return original_stockBack;
    }

    public void setOriginal_stockBack(int original_stockBack) {
        this.original_stockBack = original_stockBack;
    }

    public int getBackcheck_stockBack() {
        return backcheck_stockBack;
    }

    public void setBackcheck_stockBack(int backcheck_stockBack) {
        this.backcheck_stockBack = backcheck_stockBack;
    }

    public int getOriginal_facing() {
        return original_facing;
    }

    public void setOriginal_facing(int original_facing) {
        this.original_facing = original_facing;
    }

    public int getBackcheck_facing() {
        return backcheck_facing;
    }

    public void setBackcheck_facing(int backcheck_facing) {
        this.backcheck_facing = backcheck_facing;
    }

    public int getOriginal_openUnits() {
        return original_openUnits;
    }

    public void setOriginal_openUnits(int original_openUnits) {
        this.original_openUnits = original_openUnits;
    }

    public int getBackcheck_openUnits() {
        return backcheck_openUnits;
    }

    public void setBackcheck_openUnits(int backcheck_openUnits) {
        this.backcheck_openUnits = backcheck_openUnits;
    }

    public int getOriginal_quantity() {
        return original_quantity;
    }

    public void setOriginal_quantity(int original_quantity) {
        this.original_quantity = original_quantity;
    }

    public int getBackcheck_quantity() {
        return backcheck_quantity;
    }

    public void setBackcheck_quantity(int backcheck_quantity) {
        this.backcheck_quantity = backcheck_quantity;
    }

    public int getOriginal_purchasePrice() {
        return original_purchasePrice;
    }

    public void setOriginal_purchasePrice(int original_purchasePrice) {
        this.original_purchasePrice = original_purchasePrice;
    }

    public int getBackcheck_purchasePrice() {
        return backcheck_purchasePrice;
    }

    public void setBackcheck_purchasePrice(int backcheck_purchasePrice) {
        this.backcheck_purchasePrice = backcheck_purchasePrice;
    }

    public int getOriginal_consumerPrice() {
        return original_consumerPrice;
    }

    public void setOriginal_consumerPrice(int original_consumerPrice) {
        this.original_consumerPrice = original_consumerPrice;
    }

    public int getBackcheck_consumerPrice() {
        return backcheck_consumerPrice;
    }

    public void setBackcheck_consumerPrice(int backcheck_consumerPrice) {
        this.backcheck_consumerPrice = backcheck_consumerPrice;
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
}
