package com.example.footballdigest.ui.matches

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.usecase.GetMatchesUseCase
import com.example.footballdigest.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatchesViewModel(
    private val getMatchesUseCase: GetMatchesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MatchesUiState(leagueCode = savedStateHandle.get<String>("leagueCode") ?: "PL")
    )
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    init {
        loadMatches()
    }

    fun onEvent(event: MatchesEvent) {
        when (event) {
            is MatchesEvent.SelectFilter -> {
                _uiState.value = _uiState.value.copy(filter = event.filter)
            }
            MatchesEvent.Retry -> loadMatches()
        }
    }

    fun onFavoriteClick(match: Match) {
        viewModelScope.launch {
            toggleFavoriteUseCase(match)
            // Обновляем локально, чтобы сердечко сразу перекрасилось
            val updated = _uiState.value.allMatches.map {
                if (it.id == match.id) it.copy(isFavorite = !it.isFavorite) else it
            }
            _uiState.value = _uiState.value.copy(allMatches = updated)
        }
    }

    private fun loadMatches() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            getMatchesUseCase(_uiState.value.leagueCode)
                .onSuccess { matches ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        allMatches = matches
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Не удалось загрузить матчи"
                    )
                }
        }
    }
}

sealed interface MatchesEvent {
    data class SelectFilter(val filter: MatchFilter) : MatchesEvent
    data object Retry : MatchesEvent
}