package com.example.footballdigest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {

    @Query("SELECT * FROM matches WHERE leagueCode = :leagueCode ORDER BY utcDate ASC")
    fun getMatchesByLeague(leagueCode: String): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE isFavorite = 1 ORDER BY utcDate ASC")
    fun getFavoriteMatches(): Flow<List<MatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)

    @Query("UPDATE matches SET isFavorite = :isFavorite WHERE id = :matchId")
    suspend fun setFavorite(matchId: Int, isFavorite: Boolean)

    @Query("DELETE FROM matches WHERE leagueCode = :leagueCode")
    suspend fun clearLeague(leagueCode: String)

    @Query("SELECT COUNT(*) FROM matches WHERE leagueCode = :leagueCode")
    suspend fun countByLeague(leagueCode: String): Int

    @Query("SELECT * FROM matches WHERE leagueCode = :leagueCode ORDER BY utcDate ASC")
    suspend fun getMatchesByLeagueOnce(leagueCode: String): List<MatchEntity>

    @Query("SELECT id FROM matches WHERE leagueCode = :leagueCode AND isFavorite = 1")
    suspend fun getFavoriteIds(leagueCode: String): List<Int>
}