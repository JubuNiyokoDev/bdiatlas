package com.example.bdiatlas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.bdiatlas.data.Repository
import com.example.bdiatlas.data.local.entity.CommuneEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CommunesViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = Repository(app)

    private val provinceId = MutableStateFlow<Int?>(null)

    val communes: StateFlow<UiState<List<CommuneEntity>>> =
        provinceId.filterNotNull().flatMapLatest { id ->
            repo.observeCommunes(id).map { UiState(loading = false, data = it) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState(loading = true))

    fun setProvince(id: Int) {
        provinceId.value = id
        refresh(id) // appel direct à l’API
    }

    fun refresh(id: Int) = viewModelScope.launch {
        try {
            repo.refreshCommunesForProvinceSafe(id)
        } catch (_: Exception) { }
    }
}
