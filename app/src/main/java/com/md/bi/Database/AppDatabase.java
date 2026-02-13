package com.md.bi.Database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.md.bi.Database.DBDao.AssetDao;
import com.md.bi.Database.DBDao.AssetInfoDao;
import com.md.bi.Database.DBEntity.AssetEntity;
import com.md.bi.Database.DBEntity.AssetInfoEntity;

@Database(entities = {AssetEntity.class, AssetInfoEntity.class}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract AssetDao assetDao();
    public abstract AssetInfoDao assetInfoDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "bi_crux_room_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}