package com.example.footballdigest.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.footballdigest.domain.usecase.GetFavoritesUseCase
import com.example.footballdigest.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.example.footballdigest.domain.model.Match

class FavoritesViewModel(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getFavoritesUseCase().collectLatest { matches ->
                _uiState.value = FavoritesUiState(
                    isLoading = false,
                    matches = matches
                )
            }
        }
    }

    fun onRemoveFavorite(match: Match) {
        viewModelScope.launch {
            toggleFavoriteUseCase(match)
        }
    }
}