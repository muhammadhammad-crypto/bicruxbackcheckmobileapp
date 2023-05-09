package com.md.bi.Model;

import com.google.gson.Gson;
import com.md.bi.helper.JWTUtils;

import java.io.Serializable;


public class User implements Serializable {
    private int id;
    private String name;
    private String userName;
    private String avatarPath;
    private String roleGroup;
    private Integer companyId;
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    public String getRoleGroup() {
        return roleGroup;
    }

    public void setRoleGroup(String roleGroup) {
        this.roleGroup = roleGroup;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public static  User ConvertToUserEntityUser(String token)
    {
        User user = null;
        try {
           String json =  JWTUtils.decoded(token);
            user = new Gson().fromJson(json,User.class);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return user;

    }
}
