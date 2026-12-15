package me.preonic.clearline.domain.calculator

import me.preonic.clearline.domain.model.AchievementCategory
import me.preonic.clearline.domain.model.AchievementDefinition
import me.preonic.clearline.domain.model.AchievementProgress
import me.preonic.clearline.domain.model.CravingOutcome
import me.preonic.clearline.domain.model.CravingRecord
import me.preonic.clearline.domain.model.DailyPledgeRecord
import me.preonic.clearline.domain.model.LessonProgressRecord
import me.preonic.clearline.domain.model.QuitStats
import me.preonic.clearline.domain.model.UnlockedBadgeRecord

object AchievementEngine {

    val allAchievements: List<AchievementDefinition> = listOf(
        // Time Smoke-Free (8)
        AchievementDefinition("time_1h", "First Hour Free", "Stay nicotine-free for 1 full hour.", AchievementCategory.TIME_SMOKE_FREE, 3600.0, "hrs"),
        AchievementDefinition("time_24h", "Day One Champion", "Complete your first 24 hours smoke-free.", AchievementCategory.TIME_SMOKE_FREE, 86400.0, "days"),
        AchievementDefinition("time_72h", "Nicotine Cleared", "Pass the 72-hour physical withdrawal crest.", AchievementCategory.TIME_SMOKE_FREE, 259200.0, "days"),
        AchievementDefinition("time_7d", "One Full Week", "7 consecutive days without smoking.", AchievementCategory.TIME_SMOKE_FREE, 604800.0, "days"),
        AchievementDefinition("time_14d", "Fortnight of Clarity", "14 days of cleaner breathing and circulation.", AchievementCategory.TIME_SMOKE_FREE, 1209600.0, "days"),
        AchievementDefinition("time_30d", "30-Day Milestone", "One full month smoke-free.", AchievementCategory.TIME_SMOKE_FREE, 2592000.0, "days"),
        AchievementDefinition("time_90d", "Quarter-Year Strong", "90 days smoke-free with stronger lungs.", AchievementCategory.TIME_SMOKE_FREE, 7776000.0, "days"),
        AchievementDefinition("time_365d", "One Year Free", "365 days smoke-free — heart risk halved.", AchievementCategory.TIME_SMOKE_FREE, 31536000.0, "days"),

        // Money Saved (6)
        AchievementDefinition("money_25", "First Pocket Win", "Save 25 in your local currency.", AchievementCategory.MONEY_SAVED, 25.0, "saved"),
        AchievementDefinition("money_100", "Century Saver", "Keep 100 in your pocket instead of smoke.", AchievementCategory.MONEY_SAVED, 100.0, "saved"),
        AchievementDefinition("money_250", "Quarter Grand", "Accumulate 250 in smoke-free savings.", AchievementCategory.MONEY_SAVED, 250.0, "saved"),
        AchievementDefinition("money_500", "Half-Thousand Club", "Save 500 toward your wishlist goals.", AchievementCategory.MONEY_SAVED, 500.0, "saved"),
        AchievementDefinition("money_1000", "Four-Figure Freedom", "Save 1,000 by staying smoke-free.", AchievementCategory.MONEY_SAVED, 1000.0, "saved"),
        AchievementDefinition("money_2500", "Financial Turning Point", "Save 2,500 in cumulative smoke-free wealth.", AchievementCategory.MONEY_SAVED, 2500.0, "saved"),

        // Units Avoided (6)
        AchievementDefinition("units_10", "Ten Turned Down", "Avoid 10 cigarettes or sessions.", AchievementCategory.UNITS_AVOIDED, 10.0, "units"),
        AchievementDefinition("units_50", "Fifty Skipped", "Avoid 50 units.", AchievementCategory.UNITS_AVOIDED, 50.0, "units"),
        AchievementDefinition("units_100", "Hundred Unlit", "Avoid 100 units.", AchievementCategory.UNITS_AVOIDED, 100.0, "units"),
        AchievementDefinition("units_500", "Five Hundred Strong", "Avoid 500 units.", AchievementCategory.UNITS_AVOIDED, 500.0, "units"),
        AchievementDefinition("units_1000", "One Thousand Avoided", "Avoid 1,000 units.", AchievementCategory.UNITS_AVOIDED, 1000.0, "units"),
        AchievementDefinition("units_5000", "Five Thousand Free", "Avoid 5,000 units.", AchievementCategory.UNITS_AVOIDED, 5000.0, "units"),

        // Cravings Defeated (6)
        AchievementDefinition("crave_1", "First Wave Surfed", "Resist your first logged craving.", AchievementCategory.CRAVINGS_DEFEATED, 1.0, "cravings"),
        AchievementDefinition("crave_5", "Steady Under Pressure", "Defeat 5 cravings.", AchievementCategory.CRAVINGS_DEFEATED, 5.0, "cravings"),
        AchievementDefinition("crave_15", "Urge Surfer", "Defeat 15 cravings.", AchievementCategory.CRAVINGS_DEFEATED, 15.0, "cravings"),
        AchievementDefinition("crave_30", "Habit Rewirer", "Defeat 30 cravings.", AchievementCategory.CRAVINGS_DEFEATED, 30.0, "cravings"),
        AchievementDefinition("crave_50", "Calm Commander", "Defeat 50 cravings.", AchievementCategory.CRAVINGS_DEFEATED, 50.0, "cravings"),
        AchievementDefinition("crave_100", "Master of Impulse", "Defeat 100 cravings.", AchievementCategory.CRAVINGS_DEFEATED, 100.0, "cravings"),

        // Daily Pledges (5)
        AchievementDefinition("pledge_1", "Promise Kept", "Complete your first daily morning pledge.", AchievementCategory.DAILY_PLEDGES, 1.0, "pledges"),
        AchievementDefinition("pledge_3", "Three-Day Rhythm", "Complete 3 daily pledges.", AchievementCategory.DAILY_PLEDGES, 3.0, "pledges"),
        AchievementDefinition("pledge_7", "Weekly Vow", "Complete 7 daily pledges.", AchievementCategory.DAILY_PLEDGES, 7.0, "pledges"),
        AchievementDefinition("pledge_14", "Two-Week Anchor", "Complete 14 daily pledges.", AchievementCategory.DAILY_PLEDGES, 14.0, "pledges"),
        AchievementDefinition("pledge_30", "Monthly Commitment", "Complete 30 daily pledges.", AchievementCategory.DAILY_PLEDGES, 30.0, "pledges"),

        // Mindfulness & CBT (5)
        AchievementDefinition("mind_1", "Curious Mind", "Complete your first CBT lesson.", AchievementCategory.MINDFULNESS, 1.0, "lessons"),
        AchievementDefinition("mind_5", "Behavior Architect", "Read 5 evidence-based CBT lessons.", AchievementCategory.MINDFULNESS, 5.0, "lessons"),
        AchievementDefinition("mind_10", "Trigger Scholar", "Read 10 CBT lessons.", AchievementCategory.MINDFULNESS, 10.0, "lessons"),
        AchievementDefinition("mind_20", "Mindful Non-Smoker", "Read 20 CBT lessons.", AchievementCategory.MINDFULNESS, 20.0, "lessons"),
        AchievementDefinition("mind_30", "CBT Library Graduate", "Read 30 CBT lessons.", AchievementCategory.MINDFULNESS, 30.0, "lessons")
    )

    fun evaluate(
        stats: QuitStats,
        cravings: List<CravingRecord>,
        pledges: List<DailyPledgeRecord>,
        lessonProgress: List<LessonProgressRecord>,
        unlockedMap: Map<String, UnlockedBadgeRecord>
    ): List<AchievementProgress> {
        val elapsedSec = if (stats.duration.isFuture) 0.0 else stats.duration.totalSeconds.toDouble()
        val resistedCount = cravings.count { it.outcome == CravingOutcome.RESISTED }.toDouble()
        val pledgeCount = pledges.count { it.morningCommittedAtMillis != null }.toDouble()
        val readCount = lessonProgress.count { it.isRead }.toDouble()

        return allAchievements.map { def ->
            val current = when (def.category) {
                AchievementCategory.TIME_SMOKE_FREE -> elapsedSec
                AchievementCategory.MONEY_SAVED -> stats.moneySaved
                AchievementCategory.UNITS_AVOIDED -> stats.unitsAvoided
                AchievementCategory.CRAVINGS_DEFEATED -> resistedCount
                AchievementCategory.DAILY_PLEDGES -> pledgeCount
                AchievementCategory.MINDFULNESS -> readCount
            }
            val progress = if (def.targetValue <= 0.0) 1f else (current / def.targetValue).toFloat().coerceIn(0f, 1f)
            val stored = unlockedMap[def.id]
            val isUnlocked = stored != null || current >= def.targetValue
            AchievementProgress(
                definition = def,
                currentValue = current,
                progress = progress,
                isUnlocked = isUnlocked,
                unlockedAtMillis = stored?.unlockedAtMillis
            )
        }
    }
}
