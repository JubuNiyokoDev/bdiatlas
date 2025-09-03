package com.example.bdiatlas.data.local.dao

import androidx.room.*
import com.example.bdiatlas.data.local.entity.CommuneEntity
import com.example.bdiatlas.data.local.entity.ProvinceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProvinceDao {
    @Query("SELECT * FROM provinces ORDER BY name")
    fun observeAll(): Flow<List<ProvinceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ProvinceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ProvinceEntity)

    @Update
    suspend fun update(item: ProvinceEntity)

    @Delete
    suspend fun delete(item: ProvinceEntity)
}

@Dao
interface CommuneDao {
    @Query("SELECT * FROM communes WHERE provinceId = :provinceId ORDER BY name")
    fun observeByProvince(provinceId: Int): Flow<List<CommuneEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CommuneEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CommuneEntity)

    @Update
    suspend fun update(item: CommuneEntity)

    @Delete
    suspend fun delete(item: CommuneEntity)
}
