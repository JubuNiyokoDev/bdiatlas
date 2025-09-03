package com.example.bdiatlas.ui

/**
 * Petit wrapper d’état générique pour l’UI.
 */
data class UiState<T>(
    val loading: Boolean = false,
    val data: T? = null,
    val error: String? = null
)
