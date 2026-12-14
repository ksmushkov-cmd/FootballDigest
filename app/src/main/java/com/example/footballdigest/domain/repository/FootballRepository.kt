package com.example.footballdigest.domain.repository

import com.example.footballdigest.domain.model.League
import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.model.MatchDetail
import kotlinx.coroutines.flow.Flow

interface FootballRepository {

    /** Список доступных лиг (из кэша, если есть, иначе из сети). */
    suspend fun getLeagues(): Result<List<League>>

    /** Матчи лиги по её коду (например, "PL"). */
    suspend fun getMatches(leagueCode: String): Result<List<Match>>

    /** Детали одного матча по id. */
    suspend fun getMatchById(matchId: Int): Result<MatchDetail>

    /** Избранные матчи (Room). */
    fun getFavoriteMatches(): Flow<List<Match>>

    /** Добавить/удалить матч из избранного. */
    suspend fun toggleFavorite(match: Match)
}