package com.example.footballdigest.domain.model

data class Match(
    val id: Int,
    val utcDate: String,
    val status: MatchStatus,
    val homeTeam: Team,
    val awayTeam: Team,
    val homeScore: Int?,
    val awayScore: Int?,
    val competition: String,
    val leagueCode: String,
    val isFavorite: Boolean = false
)