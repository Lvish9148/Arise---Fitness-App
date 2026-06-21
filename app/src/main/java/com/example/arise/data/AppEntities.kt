package com.example.arise.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1, // single user, fixed ID
    val name: String,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val gender: String,
    val activityLevel: String,
    val fitnessGoal: String
)

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val level: Int,
    val currentXP: Int,
    val xpToNextLevel: Int,
    val strength: Int,
    val vitality: Int,
    val agility: Int,
    val endurance: Int,
    val intelligence: Int,
    val streak: Int = 0,
    val lastCompletedDate: String = "",
    val skillPoints: Int = 0
)

@Entity(tableName = "daily_xp")
data class DailyXPEntity(
    @PrimaryKey val date: String, // "2026-06-15"
    val xpEarned: Int
)
@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val type: String,
    val xpReward: Int,
    val isCompleted: Boolean,
    val dateGenerated: String // e.g. "2026-06-13" - for daily reset
)
