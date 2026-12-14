package com.example.footballdigest.ui.matches

import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.model.MatchStatus

enum class MatchFilter(val title: String) {
    UPCOMING("Предстоящие"),
    LIVE("Сейчас"),
    FINISHED("Прошедшие")
}

data class MatchesUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val allMatches: List<Match> = emptyList(),
    val filter: MatchFilter = MatchFilter.UPCOMING,
    val leagueCode: String = "PL"
) {
    val filteredMatches: List<Match>
        get() = when (filter) {
            MatchFilter.UPCOMING -> allMatches
                .filter {
                    it.status == MatchStatus.SCHEDULED || it.status == MatchStatus.TIMED
                }
                .sortedBy { it.utcDate }

            MatchFilter.LIVE -> allMatches
                .filter {
                    it.status == MatchStatus.LIVE ||
                            it.status == MatchStatus.IN_PLAY ||
                            it.status == MatchStatus.PAUSED
                }

            MatchFilter.FINISHED -> allMatches
                .filter { it.status == MatchStatus.FINISHED }
                .sortedByDescending { it.utcDate }
        }
}