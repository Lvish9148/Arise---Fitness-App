package com.example.arise.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.arise.data.*
import com.example.arise.logic.*
import com.example.arise.model.*
import com.example.arise.network.WeatherData
import com.example.arise.network.WeatherService
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).appDao()

    var quests = mutableStateOf<List<Quest>>(emptyList())
    var progress = mutableStateOf(PlayerProgress())
    var stats = mutableStateOf(Stats(10, 10, 10, 10, 10))
    var rank = mutableStateOf(Rank.E)
    var isLoading = mutableStateOf(true)
    var hasProfile = mutableStateOf(false)

    var rankUpEvent = mutableStateOf<Rank?>(null)
    var levelUpEvent = mutableStateOf<Int?>(null)
    var streakBonusEvent = mutableStateOf<Int?>(null)
    var penaltyEvent = mutableStateOf(false)

    fun clearPenaltyEvent() {
        penaltyEvent.value = false
    }

    var monthlyXP = mutableStateOf<Map<String, Int>>(emptyMap())

    fun clearStreakBonusEvent() {
        streakBonusEvent.value = null
    }

    var allQuestsCompletedToday = mutableStateOf(false)

    init {
        loadData()
        loadMonthlyXP()
    }

    // Weather data
    var weatherData = mutableStateOf<WeatherData?>(null)

    fun fetchWeather(lat: Double, lon: Double) {
        viewModelScope.launch {
            weatherData.value = WeatherService.getWeather(lat, lon)
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            val profile = dao.getUserProfile()
            val savedProgress = dao.getPlayerProgress()
            val today = DateUtil.today()
            val todayQuests = dao.getQuestsForDate(today)

            if (profile != null && savedProgress != null) {
                stats.value = Stats(
                    savedProgress.strength,
                    savedProgress.vitality,
                    savedProgress.agility,
                    savedProgress.endurance,
                    savedProgress.intelligence
                )
                progress.value = PlayerProgress(
                    savedProgress.level,
                    savedProgress.currentXP,
                    savedProgress.xpToNextLevel,
                    savedProgress.streak,
                    savedProgress.skillPoints
                )
                rank.value = StatCalculator.calculateRank(stats.value)
                hasProfile.value = true

                if (todayQuests.isNotEmpty()) {
                    quests.value = todayQuests.map {
                        Quest(it.id, it.title, it.description, QuestType.valueOf(it.type), it.xpReward, it.isCompleted)
                    }
                } else {
                    val yesterday = DateUtil.yesterday()
                    val yesterdayQuests = dao.getQuestsForDate(yesterday)

                    if (yesterdayQuests.isNotEmpty()) {
                        val allCompletedYesterday = yesterdayQuests.all { it.isCompleted }
                        if (!allCompletedYesterday) {
                            applyMissedQuestPenalty()
                        }
                    }

                    val user = entityToUser(profile)
                    val generated = QuestGenerator.generateDailyQuests(user, stats.value)
                    quests.value = generated
                    saveQuests(generated)
                    dao.deleteOldQuests(today)
                }
            }
            isLoading.value = false
        }
    }

    fun initializeUser(user: User) {
        viewModelScope.launch {
            val initialStats = StatCalculator.calculateInitialStats(user)
            stats.value = initialStats
            rank.value = StatCalculator.calculateRank(initialStats)
            progress.value = PlayerProgress()

            val generated = QuestGenerator.generateDailyQuests(user, initialStats)
            quests.value = generated

            dao.saveUserProfile(userToEntity(user))
            saveProgress()
            saveQuests(generated)

            hasProfile.value = true
        }
    }

    fun toggleQuest(quest: Quest) {
        val updatedQuests = quests.value.map {
            if (it.id == quest.id) it.copy(isCompleted = !it.isCompleted) else it
        }
        quests.value = updatedQuests

        val xpChange = if (!quest.isCompleted) quest.xpReward else -quest.xpReward
        val oldLevel = progress.value.level
        val oldRank = rank.value
        var newProgress = LevelingSystem.addXP(progress.value, xpChange)

        if (newProgress.level > oldLevel) {
            stats.value = LevelingSystem.applyLevelUpBonus(stats.value, oldLevel, newProgress.level)
            levelUpEvent.value = newProgress.level

            val levelsGained = newProgress.level - oldLevel
            newProgress = newProgress.copy(skillPoints = newProgress.skillPoints + levelsGained)
        }

        val newRank = StatCalculator.calculateRank(stats.value)
        if (newRank != oldRank) {
            rank.value = newRank
            rankUpEvent.value = newRank
        }

        val allDone = updatedQuests.all { it.isCompleted }
        val shouldUpdateStreak = allDone && !allQuestsCompletedToday.value

        if (shouldUpdateStreak) {
            newProgress = LevelingSystem.addXP(newProgress, 50)
            allQuestsCompletedToday.value = true
        } else if (!allDone) {
            allQuestsCompletedToday.value = false
        }

        // Apply fully calculated progress FIRST, before any async work
        progress.value = newProgress

        // Run all database operations sequentially in ONE coroutine to avoid race conditions
        viewModelScope.launch {
            dao.updateQuestCompletion(quest.id, !quest.isCompleted, DateUtil.today())

            if (shouldUpdateStreak) {
                updateStreak()
            }

            if (!quest.isCompleted) {
                val today = DateUtil.today()
                val existing = dao.getDailyXP(today)
                val newXP = (existing?.xpEarned ?: 0) + quest.xpReward
                dao.saveDailyXP(DailyXPEntity(today, newXP))
                loadMonthlyXP()
            }

            saveProgress()
        }
    }

    private suspend fun applyMissedQuestPenalty() {
        val current = stats.value
        val penalized = current.copy(
            strength = (current.strength - 1).coerceAtLeast(1),
            vitality = (current.vitality - 1).coerceAtLeast(1),
            agility = (current.agility - 1).coerceAtLeast(1),
            endurance = (current.endurance - 1).coerceAtLeast(1),
            intelligence = (current.intelligence - 1).coerceAtLeast(1)
        )
        stats.value = penalized
        rank.value = StatCalculator.calculateRank(penalized)
        penaltyEvent.value = true

        saveProgress()
    }

    private suspend fun updateStreak() {
        val today = DateUtil.today()
        val saved = dao.getPlayerProgress()
        val yesterday = DateUtil.yesterday()

        val newStreak = when {
            saved?.lastCompletedDate == yesterday -> (saved.streak + 1)
            saved?.lastCompletedDate == today -> saved.streak
            else -> 1
        }

        val oldStreak = saved?.streak ?: 0
        val bonusPoints = if (newStreak % 10 == 0 && newStreak > oldStreak) 5 else 0
        if (bonusPoints > 0) {
            progress.value = progress.value.copy(
                skillPoints = progress.value.skillPoints + bonusPoints
            )
            streakBonusEvent.value = newStreak
        }

        progress.value = progress.value.copy(streak = newStreak)

        dao.savePlayerProgress(
            PlayerProgressEntity(
                level = progress.value.level,
                currentXP = progress.value.currentXP,
                xpToNextLevel = progress.value.xpToNextLevel,
                strength = stats.value.strength,
                vitality = stats.value.vitality,
                agility = stats.value.agility,
                endurance = stats.value.endurance,
                intelligence = stats.value.intelligence,
                streak = newStreak,
                lastCompletedDate = today,
                skillPoints = progress.value.skillPoints
            )
        )
    }

    fun clearLevelUpEvent() {
        levelUpEvent.value = null
    }

    fun clearRankUpEvent() {
        rankUpEvent.value = null
    }

    private suspend fun saveProgress() {
        val existing = dao.getPlayerProgress()
        dao.savePlayerProgress(
            PlayerProgressEntity(
                level = progress.value.level,
                currentXP = progress.value.currentXP,
                xpToNextLevel = progress.value.xpToNextLevel,
                strength = stats.value.strength,
                vitality = stats.value.vitality,
                agility = stats.value.agility,
                endurance = stats.value.endurance,
                intelligence = stats.value.intelligence,
                streak = progress.value.streak,
                lastCompletedDate = existing?.lastCompletedDate ?: "",
                skillPoints = progress.value.skillPoints
            )
        )
    }

    private suspend fun saveQuests(questList: List<Quest>) {
        val today = DateUtil.today()
        dao.saveQuests(questList.map {
            QuestEntity(it.id, it.title, it.description, it.type.name, it.xpReward, it.isCompleted, today)
        })
    }

    private fun userToEntity(user: User) = UserProfileEntity(
        name = user.name,
        age = user.age,
        heightCm = user.heightCm,
        weightKg = user.weightKg,
        gender = user.gender.name,
        activityLevel = user.activityLevel.name,
        fitnessGoal = user.fitnessGoal.name
    )

    private fun entityToUser(entity: UserProfileEntity) = User(
        name = entity.name,
        age = entity.age,
        heightCm = entity.heightCm,
        weightKg = entity.weightKg,
        gender = Gender.valueOf(entity.gender),
        activityLevel = ActivityLevel.valueOf(entity.activityLevel),
        fitnessGoal = FitnessGoal.valueOf(entity.fitnessGoal)
    )

    fun allocateSkillPoint(statIndex: Int) {
        if (progress.value.skillPoints <= 0) return

        val current = stats.value
        val updated = when (statIndex) {
            0 -> current.copy(strength = current.strength + 1)
            1 -> current.copy(vitality = current.vitality + 1)
            2 -> current.copy(agility = current.agility + 1)
            3 -> current.copy(endurance = current.endurance + 1)
            4 -> current.copy(intelligence = current.intelligence + 1)
            else -> current
        }

        stats.value = updated
        rank.value = StatCalculator.calculateRank(updated)
        progress.value = progress.value.copy(skillPoints = progress.value.skillPoints - 1)

        viewModelScope.launch { saveProgress() }
    }

    fun loadMonthlyXP() {
        viewModelScope.launch {
            val monthPrefix = DateUtil.currentMonthPrefix()
            val entries = dao.getMonthlyXP(monthPrefix)
            monthlyXP.value = entries.associate { it.date to it.xpEarned }
        }
    }
}