package com.example.arise.model


data class User(
    val name: String,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val gender: Gender,
    val activityLevel: ActivityLevel,
    val fitnessGoal: FitnessGoal
)

enum class Gender { MALE, FEMALE, OTHER }

enum class ActivityLevel {
    SEDENTARY,      // little to no exercise
    LIGHT,          // 1-3 days/week
    MODERATE,       // 3-5 days/week
    ACTIVE,         // 6-7 days/week
    VERY_ACTIVE     // intense daily training
}

enum class FitnessGoal {
    LOSE_WEIGHT,
    BUILD_MUSCLE,
    IMPROVE_ENDURANCE,
    GENERAL_FITNESS
}