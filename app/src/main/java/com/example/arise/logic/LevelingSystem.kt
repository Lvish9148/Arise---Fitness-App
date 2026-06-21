package com.example.arise.logic

import com.example.arise.model.Stats

data class PlayerProgress(
    val level: Int = 1,
    val currentXP: Int = 0,
    val xpToNextLevel: Int = 100,
    val streak: Int = 0,
    val skillPoints: Int = 0
)

object LevelingSystem {

    fun addXP(progress: PlayerProgress, xpGained: Int): PlayerProgress {
        var newXP = progress.currentXP + xpGained
        var newLevel = progress.level
        var newXpToNext = progress.xpToNextLevel

        // Handle level-ups (possibly multiple at once)
        while (newXP >= newXpToNext) {
            newXP -= newXpToNext
            newLevel++
            newXpToNext = xpRequiredForLevel(newLevel)
        }

        return PlayerProgress(newLevel, newXP, newXpToNext)
    }

    private fun xpRequiredForLevel(level: Int): Int {
        // XP requirement increases each level
        return 100 + (level - 1) * 20
    }

    // Every 5 levels, increase a stat slightly (simulates growth from training)
    fun applyLevelUpBonus(stats: Stats, oldLevel: Int, newLevel: Int): Stats {
        if (newLevel <= oldLevel) return stats

        var s = stats
        for (lvl in (oldLevel + 1)..newLevel) {
            if (lvl % 5 == 0) {
                s = s.copy(
                    strength = s.strength + 1,
                    vitality = s.vitality + 1,
                    agility = s.agility + 1,
                    endurance = s.endurance + 1,
                    intelligence = s.intelligence + 1
                )
            }
        }
        return s
    }
}