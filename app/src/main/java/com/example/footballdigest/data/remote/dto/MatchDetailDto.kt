package com.example.footballdigest.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MatchDetailDto(
    @SerializedName("id") val id: Int,
    @SerializedName("utcDate") val utcDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("matchday") val matchday: Int?,
    @SerializedName("stage") val stage: String?,
    @SerializedName("homeTeam") val homeTeam: TeamDto,
    @SerializedName("awayTeam") val awayTeam: TeamDto,
    @SerializedName("score") val score: ScoreDto?,
    @SerializedName("competition") val competition: CompetitionDto?,
    @SerializedName("venue") val venue: String?,
    @SerializedName("referees") val referees: List<RefereeDto>?
)

data class RefereeDto(
    @SerializedName("id") val id: Int?,
    @SerializedName("name") val name: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("nationality") val nationality: String?
)