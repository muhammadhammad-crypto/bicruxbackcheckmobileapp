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

    @ColumnInfo(name = "project_name")
    public String projectName;

    @ColumnInfo(name = "response_code")
    public String responseCode;

    @ColumnInfo(name = "asset_name")
    public String assetName;

    @ColumnInfo(name = "asset_value")
    public String assetValue;

    @ColumnInfo(name = "file_name")
    public String fileName;

    @ColumnInfo(name = "file_path")
    public String filePath;

    @ColumnInfo(name = "type")
    public String type;

    @ColumnInfo(name = "created_date")
    public String createdDate;

    @ColumnInfo(name = "bcq_response_id")
    public int bcqResponseId;

    public AssetEntity() {
    }

    public AssetEntity(int userId, int projectId, String projectName, String responseCode, String assetName, String assetValue, String fileName, String filePath, String type, String createdDate) {
        this.userId = userId;
        this.projectId = projectId;
        this.projectName = projectName;
        this.responseCode = responseCode;
        this.assetName = assetName;
        this.assetValue = assetValue;
        this.fileName = fileName;
        this.filePath = filePath;
        this.type = type;
        this.createdDate = createdDate;
        this.bcqResponseId = 0;
    }

    public String getAssetName() { return assetName; }
    public String getAssetValue() { return assetValue; }
    public String getProjectName() { return projectName; }
    public String getResponseCode() { return responseCode; }
    public int getProjectId() { return projectId; }
    public String getType() { return type; }
    public String getFileName() { return fileName; }
    public String getFilePath() { return filePath; }
    public int getBcqResponseId() { return bcqResponseId; }
    public void setBcqResponseId(int bcqResponseId) { this.bcqResponseId = bcqResponseId; }
}