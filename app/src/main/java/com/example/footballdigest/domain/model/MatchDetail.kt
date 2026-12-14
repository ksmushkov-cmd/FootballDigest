package com.example.footballdigest.domain.model

data class MatchDetail(
    val id: Int,
    val utcDate: String,
    val status: MatchStatus,
    val matchday: Int?,
    val stage: String?,
    val homeTeam: Team,
    val awayTeam: Team,
    val homeScore: Int?,
    val awayScore: Int?,
    val competition: String,
    val venue: String?,
    val referees: List<Referee>
)

data class Referee(
    val name: String,
    val type: String?,
    val nationality: String?
)