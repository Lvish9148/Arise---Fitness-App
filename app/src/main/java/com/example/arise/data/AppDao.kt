package com.example.arise.data

import androidx.room.*

@Dao
interface AppDao {

    // User profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfileEntity)

    // Player progress
    @Query("SELECT * FROM player_progress WHERE id = 1")
    suspend fun getPlayerProgress(): PlayerProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayerProgress(progress: PlayerProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDailyXP(entry: DailyXPEntity)
    @Query("SELECT * FROM daily_xp WHERE date = :date")
    suspend fun getDailyXP(date: String): DailyXPEntity?

    @Query("SELECT * FROM daily_xp WHERE date LIKE :monthPrefix || '%' ORDER BY date ASC")
    suspend fun getMonthlyXP(monthPrefix: String): List<DailyXPEntity>

    //Check yesterday's quest completion
    @Query("SELECT * FROM quests WHERE dateGenerated = :date")
    suspend fun getQuestsForDateSync(date: String): List<QuestEntity>

    // Quests
    @Query("SELECT * FROM quests WHERE dateGenerated = :date")
    suspend fun getQuestsForDate(date: String): List<QuestEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveQuests(quests: List<QuestEntity>)

    @Query("UPDATE quests SET isCompleted = :isCompleted WHERE id = :questId AND dateGenerated = :date")
    suspend fun updateQuestCompletion(questId: Int, isCompleted: Boolean, date: String)

    @Query("DELETE FROM quests WHERE dateGenerated != :currentDate")
    suspend fun deleteOldQuests(currentDate: String)


}