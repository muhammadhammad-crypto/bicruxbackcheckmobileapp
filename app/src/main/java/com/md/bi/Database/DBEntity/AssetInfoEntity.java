package com.md.bi.Database.DBEntity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import static androidx.room.ForeignKey.CASCADE;


@Entity(
        tableName = "asset_info_table",
        foreignKeys = @ForeignKey(
                entity = AssetEntity.class,
                parentColumns = "id",
                childColumns = "asset_id",
                onDelete = CASCADE
        ),
        indices = {@Index("asset_id")}
)
public class AssetInfoEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "asset_id")
    public long assetId;

    @ColumnInfo(name = "survey_guid")
    public String surveyGuid;

    // RENAMED COLUMN
    @ColumnInfo(name = "project_id")
    public String projectId;

    @ColumnInfo(name = "file_size")
    public String fileSize;

    @ColumnInfo(name = "start_date")
    public String startDate;

    @ColumnInfo(name = "end_date")
    public String endDate;

    @ColumnInfo(name = "start_time")
    public String startTime;

    @ColumnInfo(name = "end_time")
    public String endTime;

    @ColumnInfo(name = "loi")
    public String loi;

    @ColumnInfo(name = "latitude")
    public String latitude;

    @ColumnInfo(name = "longitude")
    public String longitude;

    @ColumnInfo(name = "sync_status")
    public String syncStatus;

    public AssetInfoEntity() {
    }

    // Updated Constructor
    public AssetInfoEntity(long assetId, String surveyGuid, String projectId, String fileSize,
                           String startDate, String endDate, String startTime, String endTime,
                           String loi, String latitude, String longitude, String syncStatus) {
        this.assetId = assetId;
        this.surveyGuid = surveyGuid;
        this.projectId = projectId; // Renamed
        this.fileSize = fileSize;
        this.startDate = startDate;
        this.endDate = endDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.loi = loi;
        this.latitude = latitude;
        this.longitude = longitude;
        this.syncStatus = syncStatus;
    }
}