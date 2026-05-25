package com.md.bi.Model;

import com.google.gson.Gson;
import java.io.Serializable;

public class BackCheckSKUSetting implements Serializable {
    private GridData gridData;
    private BackcheckSettings backcheckSettings;

    public GridData getGridData() {
        return gridData;
    }

    public void setGridData(GridData gridData) {
        this.gridData = gridData;
    }

    public BackcheckSettings getBackcheckSettings() {
        return backcheckSettings;
    }

    public void setBackcheckSettings(BackcheckSettings backcheckSettings) {
        this.backcheckSettings = backcheckSettings;
    }

    public static class GridData implements Serializable {
        private String facing;
        private String quantity;
        private String openUnits;
        private String stockBack;
        private String noOfFacing;
        private String stockFront;
        private String consumerPrice;
        private String purchasePrice;

        public int getFacing() {
            return parseSafeInt(facing);
        }

        public void setFacing(String facing) {
            this.facing = facing;
        }

        public int getQuantity() {
            return parseSafeInt(quantity);
        }

        public void setQuantity(String quantity) {
            this.quantity = quantity;
        }

        public int getOpenUnits() {
            return parseSafeInt(openUnits);
        }

        public void setOpenUnits(String openUnits) {
            this.openUnits = openUnits;
        }

        public int getStockBack() {
            return parseSafeInt(stockBack);
        }

        public void setStockBack(String stockBack) {
            this.stockBack = stockBack;
        }

        public int getNoOfFacing() {
            return parseSafeInt(noOfFacing);
        }

        public void setNoOfFacing(String noOfFacing) {
            this.noOfFacing = noOfFacing;
        }

        public int getStockFront() {
            return parseSafeInt(stockFront);
        }

        public void setStockFront(String stockFront) {
            this.stockFront = stockFront;
        }

        public int getConsumerPrice() {
            return parseSafeInt(consumerPrice);
        }

        public void setConsumerPrice(String consumerPrice) {
            this.consumerPrice = consumerPrice;
        }

        public int getPurchasePrice() {
            return parseSafeInt(purchasePrice);
        }

        public void setPurchasePrice(String purchasePrice) {
            this.purchasePrice = purchasePrice;
        }

        private int parseSafeInt(String value) {
            if (value == null || value.isEmpty()) {
                return 0;
            }
            try {
                return (int) Double.parseDouble(value);
            } catch (Exception e) {
                return 0;
            }
        }
    }

    public static class BackcheckSettings implements Serializable {
       private String  addNewSKU;
        private String skuSegment;
        private String skuThreshold;
        public int getAddNewSku() {
            if (addNewSKU == null || addNewSKU.isEmpty()) return 0;
            try {
                return (int) Double.parseDouble(addNewSKU);
            } catch (Exception e) {
                return 0;
            }
        }
        public void setAddNewSKU(String newSkuCunt) {  this.addNewSKU = skuSegment;}


        public String getSkuSegment() {
            return skuSegment;
        }

        public void setSkuSegment(String skuSegment) {
            this.skuSegment = skuSegment;
        }

        public int getSkuThreshold() {
            if (skuThreshold == null || skuThreshold.isEmpty()) return 0;
            try {
                return (int) Double.parseDouble(skuThreshold);
            } catch (Exception e) {
                return 0;
            }
        }

        public void setSkuThreshold(String skuThreshold) {
            this.skuThreshold = skuThreshold;
        }
    }

    public static BackCheckSKUSetting convertToBackCheckSKUSetting(String json) {
        try {
            return new Gson().fromJson(json, BackCheckSKUSetting.class);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
