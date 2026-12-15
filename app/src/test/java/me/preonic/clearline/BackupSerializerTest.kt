package me.preonic.clearline

import me.preonic.clearline.data.backup.BackupSerializer
import me.preonic.clearline.domain.model.AppPreferences
import me.preonic.clearline.domain.model.ClearlineBackupBundle
import me.preonic.clearline.domain.model.CravingOutcome
import me.preonic.clearline.domain.model.CravingRecord
import me.preonic.clearline.domain.model.DailyPledgeRecord
import me.preonic.clearline.domain.model.EmergencyContactRecord
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.RewardGoalRecord
import me.preonic.clearline.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    @Test
    fun losslessJsonRoundTripPreservesAllRecords() {
        val bundle = ClearlineBackupBundle(
            schemaVersion = 1,
            exportedAtMillis = 1_700_000_000_000L,
            preferences = AppPreferences(
                profile = QuitProfile(
                    onboardingCompleted = true,
                    unitsPerDay = 18.0,
                    costPerPack = 12.50,
                    personalLetter = "Breathing free every day."
                ),
                themeMode = ThemeMode.AMOLED,
                biometricLockEnabled = true
            ),
            cravings = listOf(
                CravingRecord(1, 1_700_000_000_000L, 7, listOf("Coffee", "Stress"), 3, "4-7-8 Breathing", "Walked outside", CravingOutcome.RESISTED)
            ),
            slips = emptyList(),
            quitAttempts = emptyList(),
            pledges = listOf(DailyPledgeRecord("2026-12-15", 1_700_000_000_000L, "Felt steady", 1_700_040_000_000L)),
            rewards = listOf(RewardGoalRecord(1, "Running Shoes", 140.0, "Fitness", 1_700_000_000_000L, false, null)),
            taperLogs = emptyList(),
            emergencyContacts = listOf(EmergencyContactRecord(1, "Alex", "+15550100", "Friend")),
            unlockedBadges = emptyList(),
            lessonProgress = emptyList(),
            challengeCompletions = emptyList(),
            customTriggers = emptyList()
        )

        val json = BackupSerializer.encodeToJson(bundle)
        val decoded = BackupSerializer.decodeFromJson(json)
        assertTrue(decoded.isSuccess)
        assertEquals(bundle, decoded.getOrThrow())
    }

    @Test
    fun invalidJsonFailsGracefully() {
        val result = BackupSerializer.decodeFromJson("{not valid json")
        assertTrue(result.isFailure)
    }
}
