package com.md.bi.Database.DBDao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
import com.md.bi.Database.DBEntity.AssetEntity;

@Dao
public interface AssetDao {
    @Insert
    void insert(AssetEntity asset);

    @Delete
    void delete(AssetEntity asset);

    @Update
    void update(AssetEntity asset);

    @Query("SELECT * FROM assets_table WHERE response_code = :responseCode")
    List<AssetEntity> getAssetsByResponseCode(String responseCode);

    @Query("SELECT * FROM assets_table")
    List<AssetEntity> getAllAssets();
}