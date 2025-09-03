package com.example.bdiatlas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bdiatlas.data.Repository
import com.example.bdiatlas.data.local.entity.CommuneEntity
import com.example.bdiatlas.data.local.entity.ProvinceEntity
import kotlinx.coroutines.launch

class LocalCrudViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)

    // Pas besoin de passer l'id → il est auto-généré
    fun addProvince(name: String) = viewModelScope.launch {
        repo.addProvinceLocal(name)
    }

    fun updateProvince(item: ProvinceEntity) = viewModelScope.launch {
        repo.updateProvinceLocal(item)
    }

    fun deleteProvince(item: ProvinceEntity) = viewModelScope.launch {
        repo.deleteProvinceLocal(item)
    }

    fun addCommune(name: String, provinceId: Int) = viewModelScope.launch {
        repo.addCommuneLocal(name, provinceId)
    }

    fun updateCommune(item: CommuneEntity) = viewModelScope.launch {
        repo.updateCommuneLocal(item)
    }

    fun deleteCommune(item: CommuneEntity) = viewModelScope.launch {
        repo.deleteCommuneLocal(item)
    }
}
