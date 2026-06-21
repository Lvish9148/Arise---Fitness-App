package com.example.arise.logic

import com.example.arise.model.*

object QuestGenerator {

    fun generateDailyQuests(user: User, stats: Stats): List<Quest> {
        val quests = mutableListOf<Quest>()
        var idCounter = 1

        // Base quests everyone gets (scaled by current stats)
        quests.add(
            Quest(
                id = idCounter++,
                title = "Push-Ups",
                description = "${calculateReps(stats.strength, base = 10)} push-ups",
                type = QuestType.STRENGTH,
                xpReward = 15
            )
        )

        quests.add(
            Quest(
                id = idCounter++,
                title = "Squats",
                description = "${calculateReps(stats.strength, base = 15)} squats",
                type = QuestType.STRENGTH,
                xpReward = 15
            )
        )

        quests.add(
            Quest(
                id = idCounter++,
                title = "Sit-Ups",
                description = "${calculateReps(stats.vitality, base = 15)} sit-ups",
                type = QuestType.STRENGTH,
                xpReward = 10
            )
        )

        quests.add(
            Quest(
                id = idCounter++,
                title = "Running",
                description = "Run ${calculateDistance(stats.endurance)} km",
                type = QuestType.CARDIO,
                xpReward = 20
            )
        )

        quests.add(
            Quest(
                id = idCounter++,
                title = "Stretching",
                description = "10 minutes of stretching / mobility work",
                type = QuestType.FLEXIBILITY,
                xpReward = 10
            )
        )

        quests.add(
            Quest(
                id = idCounter++,
                title = "Hydration",
                description = "Drink at least 2.5 liters of water",
                type = QuestType.NUTRITION,
                xpReward = 10
            )
        )

        // Goal-specific quests
        when (user.fitnessGoal) {
            FitnessGoal.LOSE_WEIGHT -> {
                quests.add(
                    Quest(
                        id = idCounter++,
                        title = "Calorie Discipline",
                        description = "Stay within your daily calorie target",
                        type = QuestType.NUTRITION,
                        xpReward = 25
                    )
                )
            }
            FitnessGoal.BUILD_MUSCLE -> {
                quests.add(
                    Quest(
                        id = idCounter++,
                        title = "Protein Intake",
                        description = "Consume at least ${(user.weightKg * 1.6).toInt()}g of protein",
                        type = QuestType.NUTRITION,
                        xpReward = 25
                    )
                )
            }
            FitnessGoal.IMPROVE_ENDURANCE -> {
                quests.add(
                    Quest(
                        id = idCounter++,
                        title = "Cardio Session",
                        description = "30 minutes of continuous cardio",
                        type = QuestType.CARDIO,
                        xpReward = 25
                    )
                )
            }
            FitnessGoal.GENERAL_FITNESS -> {
                quests.add(
                    Quest(
                        id = idCounter++,
                        title = "Active Recovery",
                        description = "20-minute walk or light activity",
                        type = QuestType.CARDIO,
                        xpReward = 15
                    )
                )
            }
        }

        // Discipline quest - always present (System's "penalty" theme)
        quests.add(
            Quest(
                id = idCounter++,
                title = "Daily Check-In",
                description = "Log your weight and complete all quests before midnight",
                type = QuestType.DISCIPLINE,
                xpReward = 15
            )
        )

        return quests
    }

    private fun calculateReps(stat: Int, base: Int): Int {
        // Higher stat = slightly higher target, scales gradually
        return base + (stat - 10).coerceAtLeast(0) * 2
    }

    private fun calculateDistance(stat: Int): Float {
        // Endurance stat determines running distance, min 1km
        val km = 1f + (stat - 10).coerceAtLeast(0) * 0.2f
        return (km * 10).toInt() / 10f // round to 1 decimal
    }
}