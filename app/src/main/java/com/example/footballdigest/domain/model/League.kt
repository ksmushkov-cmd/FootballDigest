package com.example.footballdigest.domain.model

data class League(
    val id: String,          // "PL", "BL1", "SA", "PD", "FL1", "CL"
    val name: String,        // "Premier League"
    val emblemUrl: String?   // ссылка на эмблему
)