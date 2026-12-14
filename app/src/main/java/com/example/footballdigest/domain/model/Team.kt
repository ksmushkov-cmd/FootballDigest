package com.example.footballdigest.domain.model

data class Team(
    val id: Int,
    val name: String,
    val shortName: String?,
    val crestUrl: String?   // эмблема клуба
)