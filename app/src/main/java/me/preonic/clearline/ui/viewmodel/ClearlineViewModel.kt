package me.preonic.clearline.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import me.preonic.clearline.data.backup.BackupSerializer
import me.preonic.clearline.data.repository.ClearlineRepository
import me.preonic.clearline.domain.calculator.AchievementEngine
import me.preonic.clearline.domain.calculator.MilestoneCalculator
import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.data.CbtLibraryData
import me.preonic.clearline.domain.model.AchievementProgress
import me.preonic.clearline.domain.model.AppPreferences
import me.preonic.clearline.domain.model.ChallengeCompletionRecord
import me.preonic.clearline.domain.model.CravingOutcome
import me.preonic.clearline.domain.model.CravingRecord
import me.preonic.clearline.domain.model.CustomTriggerRecord
import me.preonic.clearline.domain.model.DailyPledgeRecord
import me.preonic.clearline.domain.model.EmergencyContactRecord
import me.preonic.clearline.domain.model.LessonProgressRecord
import me.preonic.clearline.domain.model.MicroChallenge
import me.preonic.clearline.domain.model.MilestoneStatus
import me.preonic.clearline.domain.model.NotificationSettings
import me.preonic.clearline.domain.model.QuitAttemptRecord
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.QuitStats
import me.preonic.clearline.domain.model.RewardGoalRecord
import me.preonic.clearline.domain.model.SlipRecord
import me.preonic.clearline.domain.model.TaperLogRecord
import me.preonic.clearline.domain.model.ThemeMode
import me.preonic.clearline.domain.model.UnlockedBadgeRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class ClearlineUiState(
    val nowMillis: Long = System.currentTimeMillis(),
    val preferences: AppPreferences = AppPreferences(),
    val stats: QuitStats = QuitStatsCalculator.computeStats(AppPreferences().profile, System.currentTimeMillis()),
    val milestones: List<MilestoneStatus> = MilestoneCalculator.evaluateAll(System.currentTimeMillis(), System.currentTimeMillis()),
    val nextMilestone: MilestoneStatus = MilestoneCalculator.nextMilestone(System.currentTimeMillis(), System.currentTimeMillis()),
    val cravings: List<CravingRecord> = emptyList(),
    val slips: List<SlipRecord> = emptyList(),
    val quitAttempts: List<QuitAttemptRecord> = emptyList(),
    val pledges: List<DailyPledgeRecord> = emptyList(),
    val todayPledge: DailyPledgeRecord? = null,
    val pledgeStreak: Int = 0,
    val rewards: List<RewardGoalRecord> = emptyList(),
    val availableRewardBudget: Double = 0.0,
    val taperLogs: List<TaperLogRecord> = emptyList(),
    val emergencyContacts: List<EmergencyContactRecord> = emptyList(),
    val achievements: List<AchievementProgress> = emptyList(),
    val lessonProgress: Map<String, LessonProgressRecord> = emptyMap(),
    val todayChallenge: MicroChallenge = CbtLibraryData.challengeForDayOfYear(Calendar.getInstance().get(Calendar.DAY_OF_YEAR)),
    val isTodayChallengeDone: Boolean = false,
    val customTriggers: List<CustomTriggerRecord> = emptyList(),
    val hourlyRiskBuckets: IntArray = IntArray(24),
    val topTriggers: List<Pair<String, Int>> = emptyList(),
    val resistanceRate: Float = 1f
)

sealed interface ClearlineUiEvent {
    data class ShowMessage(val message: String) : ClearlineUiEvent
    data class BadgeUnlocked(val title: String, val description: String) : ClearlineUiEvent
}

private data class CoreDbSnapshot(
    val cravings: List<CravingRecord>,
    val slips: List<SlipRecord>,
    val attempts: List<QuitAttemptRecord>,
    val pledges: List<DailyPledgeRecord>,
    val rewards: List<RewardGoalRecord>
)

private data class AuxDbSnapshot(
    val taperLogs: List<TaperLogRecord>,
    val contacts: List<EmergencyContactRecord>,
    val badges: List<UnlockedBadgeRecord>,
    val lessons: List<LessonProgressRecord>,
    val challenges: List<ChallengeCompletionRecord>,
    val customTriggers: List<CustomTriggerRecord>
)

class ClearlineViewModel(private val repository: ClearlineRepository) : ViewModel() {

    private val _events = MutableSharedFlow<ClearlineUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<ClearlineUiEvent> = _events.asSharedFlow()

    private val announcedBadges = MutableStateFlow<Set<String>>(emptySet())

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    private val coreDbFlow = combine(
        repository.cravingsFlow,
        repository.slipsFlow,
        repository.quitAttemptsFlow,
        repository.pledgesFlow,
        repository.rewardsFlow
    ) { cravings, slips, attempts, pledges, rewards ->
        CoreDbSnapshot(cravings, slips, attempts, pledges, rewards)
    }

    private val auxDbPart1 = combine(
        repository.taperLogsFlow,
        repository.emergencyContactsFlow,
        repository.unlockedBadgesFlow
    ) { taper, contacts, badges -> Triple(taper, contacts, badges) }

    private val auxDbPart2 = combine(
        repository.lessonProgressFlow,
        repository.challengeCompletionsFlow,
        repository.customTriggersFlow
    ) { lessons, challenges, triggers -> Triple(lessons, challenges, triggers) }

    private val auxDbFlow = combine(auxDbPart1, auxDbPart2) { p1, p2 ->
        AuxDbSnapshot(p1.first, p1.second, p1.third, p2.first, p2.second, p2.third)
    }

    val uiState: StateFlow<ClearlineUiState> = combine(
        tickerFlow,
        repository.preferencesFlow,
        coreDbFlow,
        auxDbFlow
    ) { nowMillis, prefs, core, aux ->
        val todayKey = ClearlineRepository.todayDateKey(nowMillis)
        val todayTaper = aux.taperLogs.filter { it.dateKey == todayKey }
        val stats = QuitStatsCalculator.computeStats(prefs.profile, nowMillis, core.slips, todayTaper)
        val milestones = MilestoneCalculator.evaluateAll(prefs.profile.quitTimestampMillis, nowMillis)
        val nextMs = MilestoneCalculator.nextMilestone(prefs.profile.quitTimestampMillis, nowMillis)

        val badgeMap = aux.badges.associateBy { it.badgeId }
        val achievements = AchievementEngine.evaluate(stats, core.cravings, core.pledges, aux.lessons, badgeMap)

        // Persist newly unlocked badges quietly
        val newlyUnlocked = achievements.filter { it.isUnlocked && !badgeMap.containsKey(it.definition.id) }
        if (newlyUnlocked.isNotEmpty() && prefs.profile.onboardingCompleted) {
            newlyUnlocked.forEach { badge ->
                if (badge.definition.id !in announcedBadges.value) {
                    announcedBadges.value = announcedBadges.value + badge.definition.id
                    viewModelScope.launch {
                        repository.markBadgeUnlocked(badge.definition.id)
                        _events.emit(ClearlineUiEvent.BadgeUnlocked(badge.definition.title, badge.definition.description))
                    }
                }
            }
        }

        val spentRewards = core.rewards.filter { it.claimed }.sumOf { it.cost }
        val availableBudget = (stats.moneySaved - spentRewards).coerceAtLeast(0.0)

        val todayPledge = core.pledges.firstOrNull { it.dateKey == todayKey }
        val pledgeStreak = computePledgeStreak(core.pledges, nowMillis)

        val dayOfYear = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.DAY_OF_YEAR)
        val todayChallenge = CbtLibraryData.challengeForDayOfYear(dayOfYear)
        val isChallengeDone = aux.challenges.any { it.dateKey == todayKey && it.challengeId == todayChallenge.id }

        ClearlineUiState(
            nowMillis = nowMillis,
            preferences = prefs,
            stats = stats,
            milestones = milestones,
            nextMilestone = nextMs,
            cravings = core.cravings,
            slips = core.slips,
            quitAttempts = core.attempts,
            pledges = core.pledges,
            todayPledge = todayPledge,
            pledgeStreak = pledgeStreak,
            rewards = core.rewards,
            availableRewardBudget = availableBudget,
            taperLogs = aux.taperLogs,
            emergencyContacts = aux.contacts,
            achievements = achievements,
            lessonProgress = aux.lessons.associateBy { it.lessonId },
            todayChallenge = todayChallenge,
            isTodayChallengeDone = isChallengeDone,
            customTriggers = aux.customTriggers,
            hourlyRiskBuckets = QuitStatsCalculator.computeHourlyRiskHeatmap(core.cravings),
            topTriggers = QuitStatsCalculator.computeTopTriggers(core.cravings),
            resistanceRate = QuitStatsCalculator.computeResistanceRate(core.cravings)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ClearlineUiState())

    private fun computePledgeStreak(pledges: List<DailyPledgeRecord>, nowMillis: Long): Int {
        val committedKeys = pledges.filter { it.morningCommittedAtMillis != null }.map { it.dateKey }.toSet()
        var streak = 0
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        while (true) {
            val key = ClearlineRepository.todayDateKey(cal.timeInMillis)
            if (key in committedKeys) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else if (streak == 0) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val yesterdayKey = ClearlineRepository.todayDateKey(cal.timeInMillis)
                if (yesterdayKey in committedKeys) {
                    streak++
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                } else {
                    break
                }
            } else {
                break
            }
        }
        return streak
    }

    fun saveProfile(profile: QuitProfile) = viewModelScope.launch {
        repository.saveProfile(profile)
        _events.emit(ClearlineUiEvent.ShowMessage("Quit profile saved"))
    }

    fun attachMotivationPhoto(uri: Uri) = viewModelScope.launch {
        val savedPath = repository.saveMotivationPhotoFromUri(uri)
        if (savedPath != null) {
            val current = uiState.value.preferences.profile
            repository.saveProfile(current.copy(motivationPhotoPath = savedPath))
            _events.emit(ClearlineUiEvent.ShowMessage("Motivation photo saved privately on device"))
        } else {
            _events.emit(ClearlineUiEvent.ShowMessage("Could not import image"))
        }
    }

    fun commitDailyPledge() = viewModelScope.launch {
        repository.commitDailyPledge()
        _events.emit(ClearlineUiEvent.ShowMessage("Daily pledge locked in. You've got this."))
    }

    fun saveEveningReflection(reflection: String) = viewModelScope.launch {
        repository.saveEveningReflection(reflection)
        _events.emit(ClearlineUiEvent.ShowMessage("Evening reflection saved"))
    }

    fun logTaperSmoke(note: String = "") = viewModelScope.launch {
        repository.logTaperSmoke(1, note)
        _events.emit(ClearlineUiEvent.ShowMessage("Logged taper session — pacing updated"))
    }

    fun logCraving(
        intensity: Int,
        triggers: List<String>,
        mood: Int,
        copingTool: String,
        note: String,
        outcome: CravingOutcome
    ) = viewModelScope.launch {
        repository.logCraving(
            CravingRecord(
                timestampMillis = System.currentTimeMillis(),
                intensity = intensity.coerceIn(1, 10),
                triggers = triggers.ifEmpty { listOf("General") },
                mood = mood.coerceIn(1, 5),
                copingTool = copingTool,
                note = note,
                outcome = outcome
            )
        )
        val msg = if (outcome == CravingOutcome.RESISTED) "Craving defeated and logged!" else "Craving logged"
        _events.emit(ClearlineUiEvent.ShowMessage(msg))
    }

    fun deleteCraving(id: Long) = viewModelScope.launch {
        repository.deleteCraving(id)
    }

    fun logSingleSlip(unitsConsumed: Int, trigger: String, reflection: String) = viewModelScope.launch {
        repository.logSingleSlip(unitsConsumed, trigger, reflection)
        _events.emit(ClearlineUiEvent.ShowMessage("Single slip recorded. Your lifetime progress stays intact."))
    }

    fun performFullReset(trigger: String, reflection: String) = viewModelScope.launch {
        repository.performCompassionateFullReset(trigger, reflection)
        _events.emit(ClearlineUiEvent.ShowMessage("Previous attempt archived to Quit History. Fresh start begun."))
    }

    fun addReward(title: String, cost: Double, category: String) = viewModelScope.launch {
        repository.addReward(title, cost, category)
        _events.emit(ClearlineUiEvent.ShowMessage("Reward added to wishlist"))
    }

    fun toggleClaimReward(goal: RewardGoalRecord) = viewModelScope.launch {
        repository.toggleClaimReward(goal)
        _events.emit(ClearlineUiEvent.ShowMessage(if (!goal.claimed) "Reward claimed! Enjoy it." else "Reward moved back to active"))
    }

    fun deleteReward(id: Long) = viewModelScope.launch {
        repository.deleteReward(id)
    }

    fun addEmergencyContact(name: String, phone: String, relationship: String) = viewModelScope.launch {
        repository.addEmergencyContact(name, phone, relationship)
        _events.emit(ClearlineUiEvent.ShowMessage("Accountability buddy saved"))
    }

    fun deleteEmergencyContact(id: Long) = viewModelScope.launch {
        repository.deleteEmergencyContact(id)
    }

    fun addCustomTrigger(label: String) = viewModelScope.launch {
        repository.addCustomTrigger(label)
    }

    fun toggleLessonRead(lessonId: String) = viewModelScope.launch {
        val current = uiState.value.lessonProgress[lessonId]
        repository.updateLessonProgress(lessonId, isRead = !(current?.isRead ?: false), isBookmarked = current?.isBookmarked ?: false)
    }

    fun toggleLessonBookmark(lessonId: String) = viewModelScope.launch {
        val current = uiState.value.lessonProgress[lessonId]
        repository.updateLessonProgress(lessonId, isRead = current?.isRead ?: false, isBookmarked = !(current?.isBookmarked ?: false))
    }

    fun completeTodayChallenge() = viewModelScope.launch {
        repository.completeChallenge(uiState.value.todayChallenge.id)
        _events.emit(ClearlineUiEvent.ShowMessage("Daily micro-challenge completed!"))
    }

    fun updateTheme(mode: ThemeMode, dynamicColor: Boolean) = viewModelScope.launch {
        repository.updateTheme(mode, dynamicColor)
    }

    fun updateBiometricLock(enabled: Boolean) = viewModelScope.launch {
        repository.updateBiometricLock(enabled)
    }

    fun updateNotifications(settings: NotificationSettings) = viewModelScope.launch {
        repository.updateNotifications(settings)
        _events.emit(ClearlineUiEvent.ShowMessage("Notification schedule updated"))
    }

    suspend fun exportBackupJson(): String = BackupSerializer.encodeToJson(repository.buildBackupBundle())

    suspend fun exportCravingsCsv(): String = BackupSerializer.exportCravingsToCsv(repository.buildBackupBundle())

    suspend fun exportReportMarkdown(): String =
        BackupSerializer.exportProgressReportToMarkdown(repository.buildBackupBundle(), System.currentTimeMillis())

    fun restoreBackupJson(rawJson: String) = viewModelScope.launch {
        val result = repository.restoreFromBackupJson(rawJson)
        if (result.isSuccess) {
            _events.emit(ClearlineUiEvent.ShowMessage("Backup restored successfully"))
        } else {
            _events.emit(ClearlineUiEvent.ShowMessage("Invalid backup file: ${result.exceptionOrNull()?.message ?: "parse error"}"))
        }
    }

    fun resetAllData() = viewModelScope.launch {
        repository.resetAllData()
        _events.emit(ClearlineUiEvent.ShowMessage("All local data erased"))
    }

    class Factory(private val repository: ClearlineRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ClearlineViewModel(repository) as T
    }
}
