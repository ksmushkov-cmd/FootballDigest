package com.example.footballdigest.domain.usecase

import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.repository.FootballRepository

class GetMatchesUseCase(
    private val repository: FootballRepository
) {
    suspend operator fun invoke(leagueCode: String): Result<List<Match>> =
        repository.getMatches(leagueCode)
}