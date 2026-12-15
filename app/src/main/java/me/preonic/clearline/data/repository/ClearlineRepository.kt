package me.preonic.clearline.data.repository

import android.content.Context
import android.net.Uri
import me.preonic.clearline.data.backup.BackupSerializer
import me.preonic.clearline.data.local.db.ChallengeCompletionEntity
import me.preonic.clearline.data.local.db.ClearlineDatabase
import me.preonic.clearline.data.local.db.CravingEntity
import me.preonic.clearline.data.local.db.CustomTriggerEntity
import me.preonic.clearline.data.local.db.DailyPledgeEntity
import me.preonic.clearline.data.local.db.EmergencyContactEntity
import me.preonic.clearline.data.local.db.LessonProgressEntity
import me.preonic.clearline.data.local.db.QuitAttemptEntity
import me.preonic.clearline.data.local.db.RewardGoalEntity
import me.preonic.clearline.data.local.db.SlipEntity
import me.preonic.clearline.data.local.db.TaperLogEntity
import me.preonic.clearline.data.local.db.UnlockedBadgeEntity
import me.preonic.clearline.data.prefs.UserPreferencesRepository
import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.AppPreferences
import me.preonic.clearline.domain.model.ChallengeCompletionRecord
import me.preonic.clearline.domain.model.ClearlineBackupBundle
import me.preonic.clearline.domain.model.CravingRecord
import me.preonic.clearline.domain.model.CustomTriggerRecord
import me.preonic.clearline.domain.model.DailyPledgeRecord
import me.preonic.clearline.domain.model.EmergencyContactRecord
import me.preonic.clearline.domain.model.LessonProgressRecord
import me.preonic.clearline.domain.model.NotificationSettings
import me.preonic.clearline.domain.model.QuitAttemptRecord
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.RewardGoalRecord
import me.preonic.clearline.domain.model.SlipRecord
import me.preonic.clearline.domain.model.TaperLogRecord
import me.preonic.clearline.domain.model.ThemeMode
import me.preonic.clearline.domain.model.UnlockedBadgeRecord
import me.preonic.clearline.notifications.ClearlineWorkScheduler
import me.preonic.clearline.widget.ClearlineWidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ClearlineRepository(
    private val context: Context,
    private val db: ClearlineDatabase,
    private val prefs: UserPreferencesRepository
) {

    val preferencesFlow: Flow<AppPreferences> = prefs.preferencesFlow

    val cravingsFlow: Flow<List<CravingRecord>> = db.cravingDao().observeAll().map { list ->
        list.map { e ->
            CravingRecord(
                id = e.id,
                timestampMillis = e.timestampMillis,
                intensity = e.intensity,
                triggers = e.triggersCsv.split("|").filter { it.isNotBlank() },
                mood = e.mood,
                copingTool = e.copingTool,
                note = e.note,
                outcome = e.outcome
            )
        }
    }

    val slipsFlow: Flow<List<SlipRecord>> = db.slipDao().observeAll().map { list ->
        list.map { SlipRecord(it.id, it.timestampMillis, it.unitsConsumed, it.trigger, it.reflection, it.causedReset) }
    }

    val quitAttemptsFlow: Flow<List<QuitAttemptRecord>> = db.quitAttemptDao().observeAll().map { list ->
        list.map { QuitAttemptRecord(it.id, it.startTimestampMillis, it.endTimestampMillis, it.durationSeconds, it.moneySaved, it.unitsAvoided, it.note) }
    }

    val pledgesFlow: Flow<List<DailyPledgeRecord>> = db.dailyPledgeDao().observeAll().map { list ->
        list.map { DailyPledgeRecord(it.dateKey, it.morningCommittedAtMillis, it.eveningReflection, it.eveningCompletedAtMillis) }
    }

    val rewardsFlow: Flow<List<RewardGoalRecord>> = db.rewardGoalDao().observeAll().map { list ->
        list.map { RewardGoalRecord(it.id, it.title, it.cost, it.category, it.createdAtMillis, it.claimed, it.claimedAtMillis) }
    }

    val taperLogsFlow: Flow<List<TaperLogRecord>> = db.taperLogDao().observeAll().map { list ->
        list.map { TaperLogRecord(it.id, it.timestampMillis, it.dateKey, it.units, it.note) }
    }

    val emergencyContactsFlow: Flow<List<EmergencyContactRecord>> = db.emergencyContactDao().observeAll().map { list ->
        list.map { EmergencyContactRecord(it.id, it.name, it.phoneNumber, it.relationship) }
    }

    val unlockedBadgesFlow: Flow<List<UnlockedBadgeRecord>> = db.unlockedBadgeDao().observeAll().map { list ->
        list.map { UnlockedBadgeRecord(it.badgeId, it.unlockedAtMillis) }
    }

    val lessonProgressFlow: Flow<List<LessonProgressRecord>> = db.lessonProgressDao().observeAll().map { list ->
        list.map { LessonProgressRecord(it.lessonId, it.isRead, it.isBookmarked, it.updatedAtMillis) }
    }

    val challengeCompletionsFlow: Flow<List<ChallengeCompletionRecord>> = db.challengeCompletionDao().observeAll().map { list ->
        list.map { ChallengeCompletionRecord(it.dateKey, it.challengeId, it.completedAtMillis) }
    }

    val customTriggersFlow: Flow<List<CustomTriggerRecord>> = db.customTriggerDao().observeAll().map { list ->
        list.map { CustomTriggerRecord(it.id, it.label) }
    }

    suspend fun saveProfile(profile: QuitProfile) {
        prefs.saveProfile(profile)
        refreshBackgroundJobsAndWidgets()
    }

    suspend fun updateTheme(mode: ThemeMode, dynamicColor: Boolean) {
        prefs.updateTheme(mode, dynamicColor)
    }

    suspend fun updateBiometricLock(enabled: Boolean) {
        prefs.updateBiometricLock(enabled)
    }

    suspend fun updateNotifications(settings: NotificationSettings) {
        prefs.updateNotifications(settings)
        refreshBackgroundJobsAndWidgets()
    }

    suspend fun saveMotivationPhotoFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "motivation_photos").apply { mkdirs() }
            val outFile = File(dir, "motivation_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            }
            outFile.absolutePath
        }.getOrNull()
    }

    suspend fun logCraving(record: CravingRecord) {
        db.cravingDao().insert(
            CravingEntity(
                timestampMillis = record.timestampMillis,
                intensity = record.intensity,
                triggersCsv = record.triggers.joinToString("|"),
                mood = record.mood,
                copingTool = record.copingTool,
                note = record.note,
                outcome = record.outcome
            )
        )
        refreshBackgroundJobsAndWidgets()
    }

    suspend fun deleteCraving(id: Long) {
        db.cravingDao().deleteById(id)
    }

    suspend fun logSingleSlip(unitsConsumed: Int, trigger: String, reflection: String) {
        db.slipDao().insert(
            SlipEntity(
                timestampMillis = System.currentTimeMillis(),
                unitsConsumed = unitsConsumed.coerceAtLeast(1),
                trigger = trigger,
                reflection = reflection,
                causedReset = false
            )
        )
        refreshBackgroundJobsAndWidgets()
    }

    suspend fun performCompassionateFullReset(trigger: String, reflection: String) {
        val now = System.currentTimeMillis()
        val currentPrefs = prefs.getPreferencesOnce()
        val profile = currentPrefs.profile
        val slips = db.slipDao().getAllOnce().map {
            SlipRecord(it.id, it.timestampMillis, it.unitsConsumed, it.trigger, it.reflection, it.causedReset)
        }
        val stats = QuitStatsCalculator.computeStats(profile, now, slips)

        if (!stats.duration.isFuture && stats.duration.totalSeconds > 0L) {
            db.quitAttemptDao().insert(
                QuitAttemptEntity(
                    startTimestampMillis = profile.quitTimestampMillis,
                    endTimestampMillis = now,
                    durationSeconds = stats.duration.totalSeconds,
                    moneySaved = stats.moneySaved,
                    unitsAvoided = stats.unitsAvoided,
                    note = reflection.ifBlank { "Trigger: $trigger" }
                )
            )
        }
        db.slipDao().insert(
            SlipEntity(
                timestampMillis = now,
                unitsConsumed = 1,
                trigger = trigger,
                reflection = reflection,
                causedReset = true
            )
        )
        prefs.saveProfile(profile.copy(quitTimestampMillis = now))
        refreshBackgroundJobsAndWidgets()
    }

    suspend fun commitDailyPledge(dateKey: String = todayDateKey()) {
        val existing = db.dailyPledgeDao().getByDate(dateKey)
        db.dailyPledgeDao().upsert(
            DailyPledgeEntity(
                dateKey = dateKey,
                morningCommittedAtMillis = existing?.morningCommittedAtMillis ?: System.currentTimeMillis(),
                eveningReflection = existing?.eveningReflection,
                eveningCompletedAtMillis = existing?.eveningCompletedAtMillis
            )
        )
    }

    suspend fun saveEveningReflection(reflection: String, dateKey: String = todayDateKey()) {
        val existing = db.dailyPledgeDao().getByDate(dateKey)
        db.dailyPledgeDao().upsert(
            DailyPledgeEntity(
                dateKey = dateKey,
                morningCommittedAtMillis = existing?.morningCommittedAtMillis ?: System.currentTimeMillis(),
                eveningReflection = reflection,
                eveningCompletedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun logTaperSmoke(units: Int = 1, note: String = "") {
        val now = System.currentTimeMillis()
        db.taperLogDao().insert(
            TaperLogEntity(
                timestampMillis = now,
                dateKey = todayDateKey(now),
                units = units.coerceAtLeast(1),
                note = note
            )
        )
        refreshBackgroundJobsAndWidgets()
    }

    suspend fun addReward(title: String, cost: Double, category: String) {
        db.rewardGoalDao().insert(
            RewardGoalEntity(
                title = title,
                cost = cost.coerceAtLeast(0.01),
                category = category,
                createdAtMillis = System.currentTimeMillis(),
                claimed = false,
                claimedAtMillis = null
            )
        )
    }

    suspend fun toggleClaimReward(goal: RewardGoalRecord) {
        db.rewardGoalDao().update(
            RewardGoalEntity(
                id = goal.id,
                title = goal.title,
                cost = goal.cost,
                category = goal.category,
                createdAtMillis = goal.createdAtMillis,
                claimed = !goal.claimed,
                claimedAtMillis = if (!goal.claimed) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun deleteReward(id: Long) = db.rewardGoalDao().deleteById(id)

    suspend fun addEmergencyContact(name: String, phone: String, relationship: String) {
        db.emergencyContactDao().insert(
            EmergencyContactEntity(name = name, phoneNumber = phone, relationship = relationship)
        )
    }

    suspend fun deleteEmergencyContact(id: Long) = db.emergencyContactDao().deleteById(id)

    suspend fun addCustomTrigger(label: String) {
        if (label.isNotBlank()) {
            db.customTriggerDao().insert(CustomTriggerEntity(label = label.trim()))
        }
    }

    suspend fun markBadgeUnlocked(badgeId: String) {
        db.unlockedBadgeDao().insertIgnore(
            UnlockedBadgeEntity(badgeId = badgeId, unlockedAtMillis = System.currentTimeMillis())
        )
    }

    suspend fun updateLessonProgress(lessonId: String, isRead: Boolean, isBookmarked: Boolean) {
        db.lessonProgressDao().upsert(
            LessonProgressEntity(
                lessonId = lessonId,
                isRead = isRead,
                isBookmarked = isBookmarked,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun completeChallenge(challengeId: String, dateKey: String = todayDateKey()) {
        db.challengeCompletionDao().upsert(
            ChallengeCompletionEntity(
                dateKey = dateKey,
                challengeId = challengeId,
                completedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun buildBackupBundle(): ClearlineBackupBundle = withContext(Dispatchers.IO) {
        ClearlineBackupBundle(
            exportedAtMillis = System.currentTimeMillis(),
            preferences = prefs.getPreferencesOnce(),
            cravings = db.cravingDao().getAllOnce().map {
                CravingRecord(it.id, it.timestampMillis, it.intensity, it.triggersCsv.split("|").filter { t -> t.isNotBlank() }, it.mood, it.copingTool, it.note, it.outcome)
            },
            slips = db.slipDao().getAllOnce().map { SlipRecord(it.id, it.timestampMillis, it.unitsConsumed, it.trigger, it.reflection, it.causedReset) },
            quitAttempts = db.quitAttemptDao().getAllOnce().map { QuitAttemptRecord(it.id, it.startTimestampMillis, it.endTimestampMillis, it.durationSeconds, it.moneySaved, it.unitsAvoided, it.note) },
            pledges = db.dailyPledgeDao().getAllOnce().map { DailyPledgeRecord(it.dateKey, it.morningCommittedAtMillis, it.eveningReflection, it.eveningCompletedAtMillis) },
            rewards = db.rewardGoalDao().getAllOnce().map { RewardGoalRecord(it.id, it.title, it.cost, it.category, it.createdAtMillis, it.claimed, it.claimedAtMillis) },
            taperLogs = db.taperLogDao().getAllOnce().map { TaperLogRecord(it.id, it.timestampMillis, it.dateKey, it.units, it.note) },
            emergencyContacts = db.emergencyContactDao().getAllOnce().map { EmergencyContactRecord(it.id, it.name, it.phoneNumber, it.relationship) },
            unlockedBadges = db.unlockedBadgeDao().getAllOnce().map { UnlockedBadgeRecord(it.badgeId, it.unlockedAtMillis) },
            lessonProgress = db.lessonProgressDao().getAllOnce().map { LessonProgressRecord(it.lessonId, it.isRead, it.isBookmarked, it.updatedAtMillis) },
            challengeCompletions = db.challengeCompletionDao().getAllOnce().map { ChallengeCompletionRecord(it.dateKey, it.challengeId, it.completedAtMillis) },
            customTriggers = db.customTriggerDao().getAllOnce().map { CustomTriggerRecord(it.id, it.label) }
        )
    }

    suspend fun restoreFromBackupJson(rawJson: String): Result<Unit> = withContext(Dispatchers.IO) {
        BackupSerializer.decodeFromJson(rawJson).map { bundle ->
            clearAllLocalDataInternal()
            prefs.saveAppPreferences(bundle.preferences)
            bundle.cravings.forEach { c ->
                db.cravingDao().insert(CravingEntity(0, c.timestampMillis, c.intensity, c.triggers.joinToString("|"), c.mood, c.copingTool, c.note, c.outcome))
            }
            bundle.slips.forEach { s ->
                db.slipDao().insert(SlipEntity(0, s.timestampMillis, s.unitsConsumed, s.trigger, s.reflection, s.causedReset))
            }
            bundle.quitAttempts.forEach { a ->
                db.quitAttemptDao().insert(QuitAttemptEntity(0, a.startTimestampMillis, a.endTimestampMillis, a.durationSeconds, a.moneySaved, a.unitsAvoided, a.note))
            }
            bundle.pledges.forEach { p ->
                db.dailyPledgeDao().upsert(DailyPledgeEntity(p.dateKey, p.morningCommittedAtMillis, p.eveningReflection, p.eveningCompletedAtMillis))
            }
            bundle.rewards.forEach { r ->
                db.rewardGoalDao().insert(RewardGoalEntity(0, r.title, r.cost, r.category, r.createdAtMillis, r.claimed, r.claimedAtMillis))
            }
            bundle.taperLogs.forEach { t ->
                db.taperLogDao().insert(TaperLogEntity(0, t.timestampMillis, t.dateKey, t.units, t.note))
            }
            bundle.emergencyContacts.forEach { e ->
                db.emergencyContactDao().insert(EmergencyContactEntity(0, e.name, e.phoneNumber, e.relationship))
            }
            bundle.unlockedBadges.forEach { b ->
                db.unlockedBadgeDao().insertIgnore(UnlockedBadgeEntity(b.badgeId, b.unlockedAtMillis))
            }
            bundle.lessonProgress.forEach { l ->
                db.lessonProgressDao().upsert(LessonProgressEntity(l.lessonId, l.isRead, l.isBookmarked, l.updatedAtMillis))
            }
            bundle.challengeCompletions.forEach { ch ->
                db.challengeCompletionDao().upsert(ChallengeCompletionEntity(ch.dateKey, ch.challengeId, ch.completedAtMillis))
            }
            bundle.customTriggers.forEach { ct ->
                db.customTriggerDao().insert(CustomTriggerEntity(0, ct.label))
            }
            refreshBackgroundJobsAndWidgets()
        }
    }

    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        clearAllLocalDataInternal()
        prefs.clearAll()
        refreshBackgroundJobsAndWidgets()
    }

    private suspend fun clearAllLocalDataInternal() {
        db.cravingDao().clearAll()
        db.slipDao().clearAll()
        db.quitAttemptDao().clearAll()
        db.dailyPledgeDao().clearAll()
        db.rewardGoalDao().clearAll()
        db.taperLogDao().clearAll()
        db.emergencyContactDao().clearAll()
        db.unlockedBadgeDao().clearAll()
        db.lessonProgressDao().clearAll()
        db.challengeCompletionDao().clearAll()
        db.customTriggerDao().clearAll()
    }

    suspend fun refreshBackgroundJobsAndWidgets() {
        val currentPrefs = prefs.getPreferencesOnce()
        val cravings = db.cravingDao().getAllOnce().map {
            CravingRecord(it.id, it.timestampMillis, it.intensity, it.triggersCsv.split("|").filter { t -> t.isNotBlank() }, it.mood, it.copingTool, it.note, it.outcome)
        }
        ClearlineWorkScheduler.scheduleAll(context, currentPrefs, cravings)
        ClearlineWidgetUpdater.updateAll(context)
    }

    companion object {
        fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))
    }
}

class AppContainer(context: Context) {
    val database: ClearlineDatabase = ClearlineDatabase.build(context)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(context)
    val repository: ClearlineRepository = ClearlineRepository(context, database, preferencesRepository)
}
