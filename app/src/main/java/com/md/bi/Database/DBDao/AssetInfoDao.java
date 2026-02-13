package com.md.bi.Database.DBDao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.md.bi.Database.DBEntity.AssetInfoEntity;

@Dao
public interface AssetInfoDao {
    @Insert
    void insert(AssetInfoEntity assetInfo);

    @Query("SELECT * FROM asset_info_table WHERE asset_id = :assetId")
    AssetInfoEntity getInfoByAssetId(long assetId);
}