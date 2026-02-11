package com.md.bi.Database.DBDao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;
import com.md.bi.Database.DBEntity.AssetEntity;

@Dao
public interface AssetDao {
    @Insert
    void insert(AssetEntity asset);

    @Query("SELECT * FROM assets_table WHERE survey_id = :surveyId")
    List<AssetEntity> getAssetsBySurveyId(String surveyId);

    @Query("SELECT * FROM assets_table")
    List<AssetEntity> getAllAssets();

    @Delete
    void delete(AssetEntity asset);
}
