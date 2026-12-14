package com.example.footballdigest.data.remote

import com.example.footballdigest.data.remote.dto.MatchDetailDto
import com.example.footballdigest.data.remote.dto.MatchesResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FootballApi {

    @GET("competitions/{code}/matches")
    suspend fun getMatches(
        @Path("code") code: String,
        @Query("status") status: String? = null
    ): MatchesResponseDto

    @GET("matches/{id}")
    suspend fun getMatchById(@Path("id") matchId: Int): MatchDetailDto
}