package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class DisplayMeta implements Serializable {

//    private String shopName;
//    private String contactNumber;
//    private String channelType;
//    private String address;
//
//    public String getShopName() {
//        return shopName;
//    }
//
//    public void setShopName(String shopName) {
//        this.shopName = shopName;
//    }
//
//    public String getContactNumber() {
//        return contactNumber;
//    }
//
//    public void setContactNumber(String contactNumber) {
//        this.contactNumber = contactNumber;
//    }
//
//    public String getChannelType() {
//        return channelType;
//    }
//
//    public void setChannelType(String channelType) {
//        this.channelType = channelType;
//    }
//
//    public String getAddress() {
//        return address;
//    }
//
//    public void setAddress(String address) {
//        this.address = address;
//    }
//
//
//    public static DisplayMeta convertToEntity(String JSON)
//    {
//        DisplayMeta displayMeta = new DisplayMeta();
//        String address = "";
//        try {
//            JSONArray jsonArray = new JSONArray(JSON);
//
//            for (int k =0; k < jsonArray.length(); k++)
//            {
//                if (jsonArray.getJSONObject(k).getJSONArray("result").getJSONObject(0).has("Shop_Name")) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(k).getJSONArray("result").
//                            getJSONObject(0).getJSONObject("Shop_Name");
//                    displayMeta.setShopName(jsonObject.getString("text"));
//                }
//                if (jsonArray.getJSONObject(k).getJSONArray("result").getJSONObject(0).has("StoreType")) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(k).getJSONArray("result").
//                            getJSONObject(0).getJSONObject("StoreType");
//                    displayMeta.setChannelType(jsonObject.getString("text"));
//                }
//                if (jsonArray.getJSONObject(k).getJSONArray("result").getJSONObject(0).has("ContactNo_Owner")) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(k).getJSONArray("result").
//                            getJSONObject(0).getJSONObject("ContactNo_Owner");
//                    displayMeta.setContactNumber(jsonObject.getString("text"));
//                }
//
//                if (jsonArray.getJSONObject(k).getJSONArray("result").getJSONObject(0).has("Building_Name")) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(k).getJSONArray("result").
//                            getJSONObject(0).getJSONObject("Building_Name");
//                    address += jsonObject.getString("text") + " ";
//                }
//                if (jsonArray.getJSONObject(k).getJSONArray("result").getJSONObject(0).has("Street_Name")) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(k).getJSONArray("result").
//                            getJSONObject(0).getJSONObject("Street_Name");
//                    address += jsonObject.getString("text")+ " ";
//                }
//                if (jsonArray.getJSONObject(k).getJSONArray("result").getJSONObject(0).has("Landmark")) {
//                    JSONObject jsonObject = jsonArray.getJSONObject(k).getJSONArray("result").
//                            getJSONObject(0).getJSONObject("Landmark");
//                    address += jsonObject.getString("text")+ " ";
//                    displayMeta.setAddress(address);
//                }
//            }
//
//
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
//        return displayMeta;
//    }
private String displayLabel;
    private String dispalyValue;

    public String getDisplayLabel() {
        return displayLabel;
    }

    public void setDisplayLabel(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    public String getDispalyValue() {
        return dispalyValue;
    }

    public void setDispalyValue(String dispalyValue) {
        this.dispalyValue = dispalyValue;
    }

    public static String getDisplayMeta(List<ProjectMetaData> projectMetaData) {
        List<DisplayMeta> displayMetas = new ArrayList<>();
        for (int i = 0; i < projectMetaData.size(); i++) {
            DisplayMeta displayMeta = new DisplayMeta();
            displayMeta.setDisplayLabel(projectMetaData.get(i).getDisplaylabel());
            displayMeta.setDispalyValue(projectMetaData.get(i).getSelectedValue());
            displayMetas.add(displayMeta);
        }
        return new Gson().toJson(displayMetas);
    }


    public static ArrayList<DisplayMeta> ConvertToEntity(String json)
    {
        ArrayList<DisplayMeta> displayMetaArrayList = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<DisplayMeta>>() {
            }.getType();
            displayMetaArrayList = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return displayMetaArrayList;

    }
}
