package com.example.arise.logic


import com.example.arise.model.*
import kotlin.math.pow

object StatCalculator {

    fun calculateInitialStats(user: User): Stats {
        val bmi = calculateBMI(user.heightCm, user.weightKg)

        // Base stats start low (E-rank territory)
        var strength = 10
        var vitality = 10
        var agility = 10
        var endurance = 10
        var intelligence = 10

        // Adjust based on activity level
        when (user.activityLevel) {
            ActivityLevel.SEDENTARY -> {
                strength -= 3; vitality -= 3; agility -= 3; endurance -= 3
            }
            ActivityLevel.LIGHT -> {
                strength -= 1; vitality -= 1; agility -= 1; endurance -= 1
            }
            ActivityLevel.MODERATE -> {
                // no change, baseline
            }
            ActivityLevel.ACTIVE -> {
                strength += 3; vitality += 3; agility += 3; endurance += 3
            }
            ActivityLevel.VERY_ACTIVE -> {
                strength += 6; vitality += 6; agility += 6; endurance += 6
            }
        }

        // Adjust based on BMI (affects vitality and agility)
        when {
            bmi < 18.5 -> {
                vitality -= 2 // underweight, lower vitality
                agility += 2 // but often more agile
            }
            bmi in 18.5..24.9 -> {
                // healthy range, slight bonus
                vitality += 2
                agility += 1
            }
            bmi in 25.0..29.9 -> {
                // overweight
                agility -= 2
                vitality -= 1
            }
            else -> {
                // obese
                agility -= 4
                vitality -= 2
                endurance -= 2
            }
        }

        // Adjust based on age (peak physical stats ~20-30)
        when {
            user.age < 18 -> {
                strength -= 1; vitality += 1
            }
            user.age in 18..30 -> {
                // peak, no penalty
            }
            user.age in 31..45 -> {
                strength -= 1; agility -= 1
            }
            user.age in 46..60 -> {
                strength -= 2; agility -= 2; endurance -= 1
            }
            else -> {
                strength -= 3; agility -= 3; endurance -= 2
            }
        }

        // Intelligence represents discipline - starts neutral, grows through quest completion
        intelligence = 10

        // Ensure no stat goes below 1
        strength = strength.coerceAtLeast(1)
        vitality = vitality.coerceAtLeast(1)
        agility = agility.coerceAtLeast(1)
        endurance = endurance.coerceAtLeast(1)
        intelligence = intelligence.coerceAtLeast(1)

        return Stats(strength, vitality, agility, endurance, intelligence)
    }

    fun calculateBMI(heightCm: Float, weightKg: Float): Float {
        val heightM = heightCm / 100f
        return weightKg / heightM.pow(2)
    }

    fun calculateRank(stats: Stats): Rank {
        val total = stats.total()
        return when {
            total < 40 -> Rank.E
            total < 55 -> Rank.D
            total < 70 -> Rank.C
            total < 85 -> Rank.B
            total < 100 -> Rank.A
            else -> Rank.S
        }
    }
}