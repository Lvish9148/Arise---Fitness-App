package com.example.arise.model

data class Stats(
    val strength: Int,
    val vitality: Int,
    val agility: Int,
    val endurance: Int,
    val intelligence: Int  // could represent discipline/consistency
) {
    fun total(): Int = strength + vitality + agility + endurance + intelligence
}

enum class Rank {
    E, D, C, B, A, S
}