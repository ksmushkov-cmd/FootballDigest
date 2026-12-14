package com.example.footballdigest.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: Int,
    val utcDate: String,
    val status: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val homeTeamCrest: String?,
    val awayTeamCrest: String?,
    val homeScore: Int?,
    val awayScore: Int?,
    val competition: String,
    val leagueCode: String,
    val isFavorite: Boolean = false
)