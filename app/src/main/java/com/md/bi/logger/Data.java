package com.md.bi.logger;

import android.content.Context;

import com.google.gson.Gson;
import com.md.bi.Model.User;
import com.md.bi.helper.SystemHelper;
import com.md.bi.helper.Utility;


public class Data {
    private  int processId;
    private String ipAddress;
    private String macAddress;
    private String UserName;
    private int userId;
    private String deviceId;
    private String deviceName;
    private String timestamp;
    private String source;
    private String actionDetail;
    private String actionType;

    public int getProcessId() {
        return processId;
    }

    public void setProcessId(int processId) {
        this.processId = processId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getActionDetail() {
        return actionDetail;
    }

    public void setActionDetail(String actionDetail) {
        this.actionDetail = actionDetail;
    }

    public String getMacAddress() {
        return macAddress;
    }

    public void setMacAddress(String macAddress) {
        this.macAddress = macAddress;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public static String setData(Context context, String source,String actionType, String action) {
        String ipAddress = SystemHelper.getIpAddress(context);
        String macAddress = SystemHelper.getMacAddress(context);
        int processId = Utility.getProcessID();
        User user =  Utility.getUser(context);
      //  String deviceId = Utility.getDeviceInfo(context);

        Data data = new Data();
      //  data.setDeviceName(SystemHelper.getSystemInformation(context).getModel());
      //  data.setDeviceId(deviceId);
        data.setMacAddress(macAddress);
        data.setIpAddress(ipAddress);
        data.setProcessId(processId);

        if (user!=null) {
            data.setUserName(user.getUserName());
            data.setUserId(user.getId());

        }
        data.setTimestamp(Utility.getCurrentDateTime());
        data.setSource(source);
        data.setActionDetail(action);
        data.setActionType(actionType);
        String json =  new Gson().toJson(data);
        return json;
    }
}
