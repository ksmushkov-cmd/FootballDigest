package com.example.footballdigest.data.repository

import com.example.footballdigest.data.local.MatchDao
import com.example.footballdigest.data.local.MatchEntity
import com.example.footballdigest.data.remote.FootballApi
import com.example.footballdigest.data.remote.dto.MatchDetailDto
import com.example.footballdigest.data.remote.dto.MatchDto
import com.example.footballdigest.domain.model.League
import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.model.MatchDetail
import com.example.footballdigest.domain.model.MatchStatus
import com.example.footballdigest.domain.model.Referee
import com.example.footballdigest.domain.model.Team
import com.example.footballdigest.domain.repository.FootballRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FootballRepositoryImpl(
    private val api: FootballApi,
    private val dao: MatchDao
) : FootballRepository {

    override suspend fun getLeagues(): Result<List<League>> = Result.success(
        listOf(
            League("PL", "Premier League", null),
            League("BL1", "Bundesliga", null),
            League("SA", "Serie A", null),
            League("PD", "La Liga", null),
            League("FL1", "Ligue 1", null),
            League("CL", "Champions League", null)
        )
    )

    override suspend fun getMatches(leagueCode: String): Result<List<Match>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.getMatches(code = leagueCode)
                val domain = response.matches.map { it.toDomain(leagueCode) }

                val favoriteIds = dao.getFavoriteIds(leagueCode).toSet()
                val withFavorites = domain.map { match ->
                    match.copy(isFavorite = match.id in favoriteIds)
                }

                dao.clearLeague(leagueCode)
                dao.insertMatches(withFavorites.map { it.toEntity() })
                withFavorites
            }.recoverCatching {
                dao.getMatchesByLeagueOnce(leagueCode).map { it.toDomain() }
            }
        }

    override suspend fun getMatchById(matchId: Int): Result<MatchDetail> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dto = api.getMatchById(matchId)
                dto.toDomain()
            }
        }

    override fun getFavoriteMatches(): Flow<List<Match>> =
        dao.getFavoriteMatches().map { list -> list.map { it.toDomain() } }

    override suspend fun toggleFavorite(match: Match) {
        dao.setFavorite(match.id, !match.isFavorite)
    }
}

// ----- Маппинг MatchDto → Match -----
private fun MatchDto.toDomain(leagueCode: String): Match = Match(
    id = id,
    utcDate = utcDate,
    status = MatchStatus.fromString(status),
    homeTeam = homeTeam.toDomain(),
    awayTeam = awayTeam.toDomain(),
    homeScore = score?.fullTime?.home,
    awayScore = score?.fullTime?.away,
    competition = competition?.name ?: "Unknown",
    leagueCode = leagueCode
)

private fun com.example.footballdigest.data.remote.dto.TeamDto.toDomain(): Team = Team(
    id = id,
    name = name,
    shortName = shortName,
    crestUrl = crest
)

// ----- Маппинг Match → MatchEntity (Room) -----
private fun Match.toEntity(): MatchEntity = MatchEntity(
    id = id,
    utcDate = utcDate,
    status = status.name,
    homeTeamName = homeTeam.name,
    awayTeamName = awayTeam.name,
    homeTeamCrest = homeTeam.crestUrl,
    awayTeamCrest = awayTeam.crestUrl,
    homeScore = homeScore,
    awayScore = awayScore,
    competition = competition,
    leagueCode = leagueCode,
    isFavorite = isFavorite
)

// ----- Маппинг MatchEntity → Match -----
private fun MatchEntity.toDomain(): Match = Match(
    id = id,
    utcDate = utcDate,
    status = MatchStatus.fromString(status),
    homeTeam = Team(0, homeTeamName, null, homeTeamCrest),
    awayTeam = Team(0, awayTeamName, null, awayTeamCrest),
    homeScore = homeScore,
    awayScore = awayScore,
    competition = competition,
    leagueCode = leagueCode,
    isFavorite = isFavorite
)

// ----- Маппинг MatchDetailDto → MatchDetail -----
private fun MatchDetailDto.toDomain(): MatchDetail = MatchDetail(
    id = id,
    utcDate = utcDate,
    status = MatchStatus.fromString(status),
    matchday = matchday,
    stage = stage,
    homeTeam = homeTeam.toDomain(),
    awayTeam = awayTeam.toDomain(),
    homeScore = score?.fullTime?.home,
    awayScore = score?.fullTime?.away,
    competition = competition?.name ?: "Unknown",
    venue = venue,
    referees = referees?.map {
        Referee(
            name = it.name ?: "",
            type = it.type,
            nationality = it.nationality
        )
    } ?: emptyList()
)