package me.preonic.clearline.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ProductType(val displayName: String, val unitSingular: String, val unitPlural: String, val containerLabel: String) {
    CIGARETTES("Cigarettes", "cigarette", "cigarettes", "Pack"),
    VAPING("Vaping / E-Cigarettes", "puff", "puffs", "Pod / Bottle"),
    HEATED_TOBACCO("Heated Tobacco", "stick", "sticks", "Pack"),
    CUSTOM("Custom Product", "unit", "units", "Pack")
}

@Serializable
enum class QuitMode(val displayName: String) {
    COLD_TURKEY("Cold Turkey"),
    GRADUAL_TAPER("Gradual Taper")
}

@Serializable
enum class TaperCurve(val displayName: String) {
    LINEAR("Linear Daily Reduction"),
    STEP_DOWN("Weekly Step-Down")
}

@Serializable
enum class ThemeMode(val displayName: String) {
    SYSTEM("System Default"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED("Pure AMOLED Black")
}

@Serializable
enum class CravingOutcome {
    RESISTED,
    SLIPPED
}

@Serializable
enum class AchievementCategory(val displayName: String) {
    TIME_SMOKE_FREE("Time Smoke-Free"),
    MONEY_SAVED("Money Saved"),
    UNITS_AVOIDED("Units Avoided"),
    CRAVINGS_DEFEATED("Cravings Defeated"),
    DAILY_PLEDGES("Daily Pledges"),
    MINDFULNESS("Journaling & CBT")
}

@Serializable
data class QuitProfile(
    val onboardingCompleted: Boolean = false,
    val productType: ProductType = ProductType.CIGARETTES,
    val customProductName: String = "",
    val quitMode: QuitMode = QuitMode.COLD_TURKEY,
    val quitTimestampMillis: Long = System.currentTimeMillis(),
    val taperStartTimestampMillis: Long = System.currentTimeMillis(),
    val taperTargetTimestampMillis: Long = System.currentTimeMillis() + 30L * 86_400_000L,
    val taperStartDailyUnits: Int = 20,
    val taperCurve: TaperCurve = TaperCurve.LINEAR,
    val unitsPerDay: Double = 15.0,
    val unitsPerPack: Int = 20,
    val costPerPack: Double = 10.50,
    val currencySymbol: String = "$",
    val yearsSmoked: Int = 5,
    val nicotineMgPerUnit: Double = 1.2,
    val tarMgPerUnit: Double = 10.0,
    val minutesPerUnit: Double = 6.0,
    val motivations: List<String> = listOf("Health", "Money", "Freedom"),
    val personalLetter: String = "I am choosing clear lungs, steady energy, and freedom from nicotine.",
    val motivationPhotoPath: String? = null
)

@Serializable
data class NotificationSettings(
    val milestoneAlertsEnabled: Boolean = true,
    val morningPledgeEnabled: Boolean = true,
    val morningPledgeHour: Int = 8,
    val morningPledgeMinute: Int = 30,
    val eveningReflectionEnabled: Boolean = true,
    val eveningReflectionHour: Int = 21,
    val eveningReflectionMinute: Int = 0,
    val highRiskNudgeEnabled: Boolean = true,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7
)

@Serializable
data class AppPreferences(
    val profile: QuitProfile = QuitProfile(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val biometricLockEnabled: Boolean = false,
    val notifications: NotificationSettings = NotificationSettings()
)

data class DurationBreakdown(
    val isFuture: Boolean,
    val totalSeconds: Long,
    val years: Int,
    val months: Int,
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val seconds: Int
)

data class QuitStats(
    val duration: DurationBreakdown,
    val unitsAvoided: Double,
    val moneySaved: Double,
    val lifeRegainedMinutes: Double,
    val timeReclaimedMinutes: Double,
    val nicotineAvoidedMg: Double,
    val tarAvoidedGrams: Double,
    val dailySavingsRate: Double,
    val taperAllowanceToday: Int,
    val taperSmokedToday: Int,
    val taperCooldownMinutes: Int
)

data class HealthMilestone(
    val id: String,
    val title: String,
    val timeframeLabel: String,
    val durationSeconds: Long,
    val summary: String,
    val scienceNote: String,
    val sourceCitation: String
)

data class MilestoneStatus(
    val milestone: HealthMilestone,
    val progress: Float,
    val isUnlocked: Boolean,
    val unlockTimestampMillis: Long,
    val remainingSeconds: Long
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val targetValue: Double,
    val unitLabel: String
)

data class AchievementProgress(
    val definition: AchievementDefinition,
    val currentValue: Double,
    val progress: Float,
    val isUnlocked: Boolean,
    val unlockedAtMillis: Long?
)

data class CbtLesson(
    val id: String,
    val title: String,
    val category: String,
    val readTimeMinutes: Int,
    val summary: String,
    val body: String,
    val actionTip: String
)

data class MicroChallenge(
    val id: String,
    val title: String,
    val description: String,
    val category: String
)

@Serializable
data class CravingRecord(
    val id: Long = 0,
    val timestampMillis: Long,
    val intensity: Int,
    val triggers: List<String>,
    val mood: Int,
    val copingTool: String,
    val note: String,
    val outcome: CravingOutcome
)

@Serializable
data class SlipRecord(
    val id: Long = 0,
    val timestampMillis: Long,
    val unitsConsumed: Int,
    val trigger: String,
    val reflection: String,
    val causedReset: Boolean
)

@Serializable
data class QuitAttemptRecord(
    val id: Long = 0,
    val startTimestampMillis: Long,
    val endTimestampMillis: Long,
    val durationSeconds: Long,
    val moneySaved: Double,
    val unitsAvoided: Double,
    val note: String
)

@Serializable
data class DailyPledgeRecord(
    val dateKey: String,
    val morningCommittedAtMillis: Long?,
    val eveningReflection: String?,
    val eveningCompletedAtMillis: Long?
)

@Serializable
data class RewardGoalRecord(
    val id: Long = 0,
    val title: String,
    val cost: Double,
    val category: String,
    val createdAtMillis: Long,
    val claimed: Boolean = false,
    val claimedAtMillis: Long? = null
)

@Serializable
data class TaperLogRecord(
    val id: Long = 0,
    val timestampMillis: Long,
    val dateKey: String,
    val units: Int = 1,
    val note: String = ""
)

@Serializable
data class EmergencyContactRecord(
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val relationship: String
)

@Serializable
data class UnlockedBadgeRecord(
    val badgeId: String,
    val unlockedAtMillis: Long
)

@Serializable
data class LessonProgressRecord(
    val lessonId: String,
    val isRead: Boolean,
    val isBookmarked: Boolean,
    val updatedAtMillis: Long
)

@Serializable
data class ChallengeCompletionRecord(
    val dateKey: String,
    val challengeId: String,
    val completedAtMillis: Long
)

@Serializable
data class CustomTriggerRecord(
    val id: Long = 0,
    val label: String
)

@Serializable
data class ClearlineBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val appVersion: String = "1.0.0",
    val preferences: AppPreferences,
    val cravings: List<CravingRecord>,
    val slips: List<SlipRecord>,
    val quitAttempts: List<QuitAttemptRecord>,
    val pledges: List<DailyPledgeRecord>,
    val rewards: List<RewardGoalRecord>,
    val taperLogs: List<TaperLogRecord>,
    val emergencyContacts: List<EmergencyContactRecord>,
    val unlockedBadges: List<UnlockedBadgeRecord>,
    val lessonProgress: List<LessonProgressRecord>,
    val challengeCompletions: List<ChallengeCompletionRecord>,
    val customTriggers: List<CustomTriggerRecord>
)
