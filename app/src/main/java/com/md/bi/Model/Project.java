package com.md.bi.Model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Project implements Serializable {
    private int id;
    private String projectName;
    private String projectDescription;
    private String startingDate;
    private String endingDate;
    private String sampleQuotaAllocation;
    private String projectCode;
    private String studyType;
    private String projectURI;
    private String projectGUID;
    private int projectTypeId;
    private int companyId;
    private int regionsGroupingId;
    private int projectClassificationTypeId;
    private String projectType;
    private String projectClassificationType;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public String getStartingDate() {
        return startingDate;
    }

    public void setStartingDate(String startingDate) {
        this.startingDate = startingDate;
    }

    public String getEndingDate() {
        return endingDate;
    }

    public void setEndingDate(String endingDate) {
        this.endingDate = endingDate;
    }

    public String getSampleQuotaAllocation() {
        return sampleQuotaAllocation;
    }

    public void setSampleQuotaAllocation(String sampleQuotaAllocation) {
        this.sampleQuotaAllocation = sampleQuotaAllocation;
    }

    public String getProjectCode() {
        return projectCode;
    }

    public void setProjectCode(String projectCode) {
        this.projectCode = projectCode;
    }

    public String getStudyType() {
        return studyType;
    }

    public void setStudyType(String studyType) {
        this.studyType = studyType;
    }

    public String getProjectURI() {
        return projectURI;
    }

    public void setProjectURI(String projectURI) {
        this.projectURI = projectURI;
    }

    public String getProjectGUID() {
        return projectGUID;
    }

    public void setProjectGUID(String projectGUID) {
        this.projectGUID = projectGUID;
    }

    public int getProjectTypeId() {
        return projectTypeId;
    }

    public void setProjectTypeId(int projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public int getRegionsGroupingId() {
        return regionsGroupingId;
    }

    public void setRegionsGroupingId(int regionsGroupingId) {
        this.regionsGroupingId = regionsGroupingId;
    }

    public int getProjectClassificationTypeId() {
        return projectClassificationTypeId;
    }

    public void setProjectClassificationTypeId(int projectClassificationTypeId) {
        this.projectClassificationTypeId = projectClassificationTypeId;
    }

    public String getProjectType() {
        return projectType;
    }

    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public String getProjectClassificationType() {
        return projectClassificationType;
    }

    public void setProjectClassificationType(String projectClassificationType) {
        this.projectClassificationType = projectClassificationType;
    }

    public static ArrayList<Project> ConvertToProjectsEntity(String json)
    {
        ArrayList<Project> projects = null;
        try {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<Project>>() {
            }.getType();
            projects = gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return projects;

    }
    public static Project getProjectById(String json,int projectId) {
        List<Project> projectList = Project.ConvertToProjectsEntity(json);
        Project project = null;
        for (Project item : projectList) {
            if (item.getId() == projectId) {
                project = item;
                break;
            }
        }
        return project;
    }
}
