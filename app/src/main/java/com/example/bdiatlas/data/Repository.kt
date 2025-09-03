package com.example.bdiatlas.data

import android.content.Context
import android.util.Log
import com.example.bdiatlas.data.local.AppDatabase
import com.example.bdiatlas.data.local.entity.CommuneEntity
import com.example.bdiatlas.data.local.entity.ProvinceEntity
import com.example.bdiatlas.data.remote.RemoteModule
import com.example.bdiatlas.data.remote.dto.CommuneCreateBody
import com.example.bdiatlas.data.remote.dto.ProvinceCreateBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class Repository(context: Context) {
    private val db = AppDatabase.get(context)
    private val api = RemoteModule.api

    // --- Observables (toujours non null côté UI)
    fun observeProvinces(): Flow<List<ProvinceEntity>> = db.provinceDao().observeAll()
    fun observeCommunes(provinceId: Int): Flow<List<CommuneEntity>> =
        db.communeDao().observeByProvince(provinceId)

    // --- Refresh depuis API (robuste)
    suspend fun refreshProvincesSafe() = withContext(Dispatchers.IO) {
        try {
            val remote = api.getProvinces().provinces
            val mapped = remote.map { ProvinceEntity(id = it.id, name = it.name) }
            db.provinceDao().upsertAll(mapped)
        } catch (t: Exception) {
            Log.e("Repository", "❌ refreshProvincesSafe failed", t)
        }
    }

    suspend fun refreshCommunesForProvinceSafe(provinceId: Int) = withContext(Dispatchers.IO) {
        try {
            val remote = api.getCommunesByProvince(provinceId).communes
            val mapped = remote.map { c ->
                CommuneEntity(
                    id = c.id,
                    name = c.name,
                    provinceId = c.province?.id ?: provinceId
                )
            }
            db.communeDao().upsertAll(mapped)
        } catch (t: Exception) {
            Log.e("Repository", "❌ refreshCommunesForProvinceSafe failed", t)
        }
    }

    // --- CRUD LOCAL (IDs auto par Room si non fournis)
    suspend fun addProvinceLocal(name: String) =
        db.provinceDao().insert(ProvinceEntity(name = name))

    suspend fun updateProvinceLocal(item: ProvinceEntity) =
        db.provinceDao().update(item)

    suspend fun deleteProvinceLocal(item: ProvinceEntity) =
        db.provinceDao().delete(item)

    suspend fun addCommuneLocal(name: String, provinceId: Int) =
        db.communeDao().insert(CommuneEntity(name = name, provinceId = provinceId))

    suspend fun updateCommuneLocal(item: CommuneEntity) =
        db.communeDao().update(item)

    suspend fun deleteCommuneLocal(item: CommuneEntity) =
        db.communeDao().delete(item)

    // --- CRUD API (création immédiate + sync locale) ---
    suspend fun createProvinceApi(name: String) = withContext(Dispatchers.IO) {
        try {
            val created = api.createProvince(ProvinceCreateBody(name))
            // Insert/Update local pour affichage instantané
            db.provinceDao().upsertAll(listOf(ProvinceEntity(id = created.id, name = created.name)))
            true
        } catch (t: Exception) {
            Log.e("Repository", "❌ createProvinceApi failed", t)
            false
        }
    }

    suspend fun createCommuneApi(name: String, provinceId: Int) = withContext(Dispatchers.IO) {
        try {
            val created = api.createCommune(
                CommuneCreateBody(name = name, provinceId = provinceId)
            )

            // Utiliser province?.id sinon fallback sur provinceId
            val entity = CommuneEntity(
                id = created.id,
                name = created.name,
                provinceId = created.province?.id ?: provinceId
            )

            db.communeDao().upsertAll(listOf(entity))
            true
        } catch (t: Exception) {
            Log.e("Repository", "❌ createCommuneApi failed", t)
            false
        }
    }


    // --- DELETE API (si exposé par le backend) ---
    suspend fun deleteProvinceApi(id: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            api.deleteProvince(id)
            db.provinceDao().delete(ProvinceEntity(id = id, name = "")) // suppr locale
            true
        } catch (t: Exception) {
            Log.e("Repository", "❌ deleteProvinceApi failed", t)
            false
        }
    }

    suspend fun deleteCommuneApi(id: Int, provinceId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            api.deleteCommune(id)
            db.communeDao().delete(CommuneEntity(id = id, name = "", provinceId = provinceId))
            true
        } catch (t: Exception) {
            Log.e("Repository", "❌ deleteCommuneApi failed", t)
            false
        }
    }
}
