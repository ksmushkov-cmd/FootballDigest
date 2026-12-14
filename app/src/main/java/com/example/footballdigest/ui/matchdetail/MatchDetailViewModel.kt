package com.example.footballdigest.ui.matchdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.footballdigest.domain.usecase.GetMatchByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatchDetailViewModel(
    private val getMatchByIdUseCase: GetMatchByIdUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val matchId: Int = savedStateHandle.get<String>("matchId")?.toIntOrNull() ?: 0

    private val _uiState = MutableStateFlow(MatchDetailUiState())
    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    init {
        loadMatch()
    }

    fun onEvent(event: MatchDetailEvent) {
        when (event) {
            MatchDetailEvent.Retry -> loadMatch()
        }
    }

    private fun loadMatch() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            getMatchByIdUseCase(matchId)
                .onSuccess { match ->
                    _uiState.value = MatchDetailUiState(isLoading = false, match = match)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Не удалось загрузить матч"
                    )
                }
        }
    }
}

sealed interface MatchDetailEvent {
    data object Retry : MatchDetailEvent
}