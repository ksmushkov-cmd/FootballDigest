package com.example.footballdigest.domain.usecase

import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.repository.FootballRepository
import kotlinx.coroutines.flow.Flow

class GetFavoritesUseCase(
    private val repository: FootballRepository
) {
    operator fun invoke(): Flow<List<Match>> = repository.getFavoriteMatches()
}