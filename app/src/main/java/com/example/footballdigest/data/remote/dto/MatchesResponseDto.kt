package com.example.footballdigest.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MatchesResponseDto(
    @SerializedName("matches") val matches: List<MatchDto>
)

data class MatchDto(
    @SerializedName("id") val id: Int,
    @SerializedName("utcDate") val utcDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("homeTeam") val homeTeam: TeamDto,
    @SerializedName("awayTeam") val awayTeam: TeamDto,
    @SerializedName("score") val score: ScoreDto?,
    @SerializedName("competition") val competition: CompetitionDto?,
    @SerializedName("venue") val venue: String?
)

data class TeamDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("shortName") val shortName: String?,
    @SerializedName("crest") val crest: String?
)

data class ScoreDto(
    @SerializedName("fullTime") val fullTime: FullTimeScoreDto?
)

data class FullTimeScoreDto(
    @SerializedName("home") val home: Int?,
    @SerializedName("away") val away: Int?
)

data class CompetitionDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("emblem") val emblem: String?
)