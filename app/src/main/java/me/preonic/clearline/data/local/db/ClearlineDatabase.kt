package me.preonic.clearline.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import me.preonic.clearline.domain.model.CravingOutcome

class ClearlineTypeConverters {
    @TypeConverter
    fun fromOutcome(value: CravingOutcome): String = value.name

    @TypeConverter
    fun toOutcome(value: String): CravingOutcome =
        runCatching { CravingOutcome.valueOf(value) }.getOrDefault(CravingOutcome.RESISTED)
}

@Database(
    entities = [
        CravingEntity::class,
        SlipEntity::class,
        QuitAttemptEntity::class,
        DailyPledgeEntity::class,
        RewardGoalEntity::class,
        TaperLogEntity::class,
        EmergencyContactEntity::class,
        UnlockedBadgeEntity::class,
        LessonProgressEntity::class,
        ChallengeCompletionEntity::class,
        CustomTriggerEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(ClearlineTypeConverters::class)
abstract class ClearlineDatabase : RoomDatabase() {
    abstract fun cravingDao(): CravingDao
    abstract fun slipDao(): SlipDao
    abstract fun quitAttemptDao(): QuitAttemptDao
    abstract fun dailyPledgeDao(): DailyPledgeDao
    abstract fun rewardGoalDao(): RewardGoalDao
    abstract fun taperLogDao(): TaperLogDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun unlockedBadgeDao(): UnlockedBadgeDao
    abstract fun lessonProgressDao(): LessonProgressDao
    abstract fun challengeCompletionDao(): ChallengeCompletionDao
    abstract fun customTriggerDao(): CustomTriggerDao

    companion object {
        fun build(context: Context): ClearlineDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                ClearlineDatabase::class.java,
                "clearline_offline.db"
            ).build()
    }
}
