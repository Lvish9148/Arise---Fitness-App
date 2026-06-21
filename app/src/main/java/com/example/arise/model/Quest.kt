package com.example.arise.model

data class Quest(
    val id: Int,
    val title: String,
    val description: String,
    val type: QuestType,
    val xpReward: Int,
    var isCompleted: Boolean = false
)

enum class QuestType {
    STRENGTH, CARDIO, FLEXIBILITY, NUTRITION, DISCIPLINE
}