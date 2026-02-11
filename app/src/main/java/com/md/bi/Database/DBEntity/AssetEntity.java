package com.md.bi.Database.DBEntity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "assets_table")
public class AssetEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "user_id")
    public int userId;

    @ColumnInfo(name = "project_id")
    public int projectId;

    @ColumnInfo(name = "survey_id")
    public String surveyId;

    @ColumnInfo(name = "file_name")
    public String fileName;

    @ColumnInfo(name = "file_path")
    public String filePath;

    @ColumnInfo(name = "type")
    public String type;

    @ColumnInfo(name = "created_date")
    public String createdDate;

    public AssetEntity() {
    }

    public String getSurveyId() {
        return surveyId;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getType() {
        return type;
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public int getUserId() {
        return userId;
    }

    public AssetEntity(int userId, int projectId, String surveyId, String fileName, String filePath, String type, String createdDate) {
        this.userId = userId;
        this.projectId = projectId;
        this.surveyId = surveyId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.type = type;
        this.createdDate = createdDate;
    }
}