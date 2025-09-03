package com.example.bdiatlas.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bdiatlas.data.Repository
import com.example.bdiatlas.data.local.entity.ProvinceEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ProvincesViewModel(private val repo: Repository) : ViewModel() {

    // on observe la liste des provinces depuis la DB locale
    val provinces: StateFlow<List<ProvinceEntity>> =
        repo.observeProvinces().stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            emptyList()
        )

    // méthode pour rafraîchir depuis l’API
    suspend fun refresh() {
        repo.refreshProvincesSafe()
    }
}
