package me.preonic.clearline.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CravingDao {
    @Query("SELECT * FROM cravings ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<CravingEntity>>

    @Query("SELECT * FROM cravings ORDER BY timestampMillis DESC")
    suspend fun getAllOnce(): List<CravingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CravingEntity): Long

    @Query("DELETE FROM cravings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cravings")
    suspend fun clearAll()
}

@Dao
interface SlipDao {
    @Query("SELECT * FROM slips ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<SlipEntity>>

    @Query("SELECT * FROM slips ORDER BY timestampMillis DESC")
    suspend fun getAllOnce(): List<SlipEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SlipEntity): Long

    @Query("DELETE FROM slips")
    suspend fun clearAll()
}

@Dao
interface QuitAttemptDao {
    @Query("SELECT * FROM quit_attempts ORDER BY endTimestampMillis DESC")
    fun observeAll(): Flow<List<QuitAttemptEntity>>

    @Query("SELECT * FROM quit_attempts ORDER BY endTimestampMillis DESC")
    suspend fun getAllOnce(): List<QuitAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: QuitAttemptEntity): Long

    @Query("DELETE FROM quit_attempts")
    suspend fun clearAll()
}

@Dao
interface DailyPledgeDao {
    @Query("SELECT * FROM daily_pledges ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<DailyPledgeEntity>>

    @Query("SELECT * FROM daily_pledges ORDER BY dateKey DESC")
    suspend fun getAllOnce(): List<DailyPledgeEntity>

    @Query("SELECT * FROM daily_pledges WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getByDate(dateKey: String): DailyPledgeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyPledgeEntity)

    @Query("DELETE FROM daily_pledges")
    suspend fun clearAll()
}

@Dao
interface RewardGoalDao {
    @Query("SELECT * FROM reward_goals ORDER BY claimed ASC, cost ASC")
    fun observeAll(): Flow<List<RewardGoalEntity>>

    @Query("SELECT * FROM reward_goals ORDER BY createdAtMillis ASC")
    suspend fun getAllOnce(): List<RewardGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RewardGoalEntity): Long

    @Update
    suspend fun update(entity: RewardGoalEntity)

    @Query("DELETE FROM reward_goals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM reward_goals")
    suspend fun clearAll()
}

@Dao
interface TaperLogDao {
    @Query("SELECT * FROM taper_logs ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<TaperLogEntity>>

    @Query("SELECT * FROM taper_logs WHERE dateKey = :dateKey ORDER BY timestampMillis DESC")
    fun observeByDate(dateKey: String): Flow<List<TaperLogEntity>>

    @Query("SELECT * FROM taper_logs ORDER BY timestampMillis DESC")
    suspend fun getAllOnce(): List<TaperLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TaperLogEntity): Long

    @Query("DELETE FROM taper_logs")
    suspend fun clearAll()
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY name ASC")
    fun observeAll(): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts ORDER BY name ASC")
    suspend fun getAllOnce(): List<EmergencyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: EmergencyContactEntity): Long

    @Query("DELETE FROM emergency_contacts WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM emergency_contacts")
    suspend fun clearAll()
}

@Dao
interface UnlockedBadgeDao {
    @Query("SELECT * FROM unlocked_badges ORDER BY unlockedAtMillis DESC")
    fun observeAll(): Flow<List<UnlockedBadgeEntity>>

    @Query("SELECT * FROM unlocked_badges")
    suspend fun getAllOnce(): List<UnlockedBadgeEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(entity: UnlockedBadgeEntity)

    @Query("DELETE FROM unlocked_badges")
    suspend fun clearAll()
}

@Dao
interface LessonProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAll(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress")
    suspend fun getAllOnce(): List<LessonProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: LessonProgressEntity)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearAll()
}

@Dao
interface ChallengeCompletionDao {
    @Query("SELECT * FROM challenge_completions ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<ChallengeCompletionEntity>>

    @Query("SELECT * FROM challenge_completions")
    suspend fun getAllOnce(): List<ChallengeCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ChallengeCompletionEntity)

    @Query("DELETE FROM challenge_completions")
    suspend fun clearAll()
}

@Dao
interface CustomTriggerDao {
    @Query("SELECT * FROM custom_triggers ORDER BY label ASC")
    fun observeAll(): Flow<List<CustomTriggerEntity>>

    @Query("SELECT * FROM custom_triggers")
    suspend fun getAllOnce(): List<CustomTriggerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomTriggerEntity): Long

    @Query("DELETE FROM custom_triggers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM custom_triggers")
    suspend fun clearAll()
}
