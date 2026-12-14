package com.example.footballdigest.domain.usecase

import com.example.footballdigest.domain.model.MatchDetail
import com.example.footballdigest.domain.repository.FootballRepository

class GetMatchByIdUseCase(
    private val repository: FootballRepository
) {
    suspend operator fun invoke(matchId: Int): Result<MatchDetail> =
        repository.getMatchById(matchId)
}