package com.example.bdiatlas.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.bdiatlas.data.local.dao.CommuneDao
import com.example.bdiatlas.data.local.dao.ProvinceDao
import com.example.bdiatlas.data.local.entity.CommuneEntity
import com.example.bdiatlas.data.local.entity.ProvinceEntity
@Database(
    entities = [ProvinceEntity::class, CommuneEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun provinceDao(): ProvinceDao
    abstract fun communeDao(): CommuneDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bdiatlas.db"
                )
                    // ⚠️ seulement en développement, supprime tout en cas de changement de schéma
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
    }
}
