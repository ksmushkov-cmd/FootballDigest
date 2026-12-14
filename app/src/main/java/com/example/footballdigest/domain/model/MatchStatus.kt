package com.example.footballdigest.domain.model

enum class MatchStatus {
    SCHEDULED,
    TIMED,
    LIVE,
    IN_PLAY,
    PAUSED,
    FINISHED,
    POSTPONED,
    SUSPENDED,
    CANCELED,
    UNKNOWN;

    companion object {
        fun fromString(value: String): MatchStatus = when (value) {
            "SCHEDULED" -> SCHEDULED
            "TIMED" -> TIMED
            "LIVE" -> LIVE
            "IN_PLAY" -> IN_PLAY
            "PAUSED" -> PAUSED
            "FINISHED" -> FINISHED
            "POSTPONED" -> POSTPONED
            "SUSPENDED" -> SUSPENDED
            "CANCELED" -> CANCELED
            else -> UNKNOWN
        }
    }
}