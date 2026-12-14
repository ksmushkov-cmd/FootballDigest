package com.example.footballdigest.ui.favorites

import com.example.footballdigest.domain.model.Match

data class FavoritesUiState(
    val isLoading: Boolean = true,
    val matches: List<Match> = emptyList()
)