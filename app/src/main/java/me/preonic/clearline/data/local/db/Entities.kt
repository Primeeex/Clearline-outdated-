package me.preonic.clearline.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import me.preonic.clearline.domain.model.CravingOutcome

@Entity(tableName = "cravings")
data class CravingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val intensity: Int,
    val triggersCsv: String,
    val mood: Int,
    val copingTool: String,
    val note: String,
    val outcome: CravingOutcome
)

@Entity(tableName = "slips")
data class SlipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val unitsConsumed: Int,
    val trigger: String,
    val reflection: String,
    val causedReset: Boolean
)

@Entity(tableName = "quit_attempts")
data class QuitAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTimestampMillis: Long,
    val endTimestampMillis: Long,
    val durationSeconds: Long,
    val moneySaved: Double,
    val unitsAvoided: Double,
    val note: String
)

@Entity(tableName = "daily_pledges")
data class DailyPledgeEntity(
    @PrimaryKey val dateKey: String,
    val morningCommittedAtMillis: Long?,
    val eveningReflection: String?,
    val eveningCompletedAtMillis: Long?
)

@Entity(tableName = "reward_goals")
data class RewardGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val cost: Double,
    val category: String,
    val createdAtMillis: Long,
    val claimed: Boolean,
    val claimedAtMillis: Long?
)

@Entity(tableName = "taper_logs")
data class TaperLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val dateKey: String,
    val units: Int,
    val note: String
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val relationship: String
)

@Entity(tableName = "unlocked_badges")
data class UnlockedBadgeEntity(
    @PrimaryKey val badgeId: String,
    val unlockedAtMillis: Long
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val isRead: Boolean,
    val isBookmarked: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "challenge_completions")
data class ChallengeCompletionEntity(
    @PrimaryKey val dateKey: String,
    val challengeId: String,
    val completedAtMillis: Long
)

@Entity(tableName = "custom_triggers")
data class CustomTriggerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String
)
