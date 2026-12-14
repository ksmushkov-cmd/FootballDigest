package com.example.footballdigest.ui.matchdetail

import com.example.footballdigest.domain.model.MatchDetail

data class MatchDetailUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val match: MatchDetail? = null
)