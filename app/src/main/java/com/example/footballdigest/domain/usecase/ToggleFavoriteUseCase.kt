package com.example.footballdigest.domain.usecase

import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.repository.FootballRepository

class ToggleFavoriteUseCase(
    private val repository: FootballRepository
) {
    suspend operator fun invoke(match: Match) = repository.toggleFavorite(match)
}