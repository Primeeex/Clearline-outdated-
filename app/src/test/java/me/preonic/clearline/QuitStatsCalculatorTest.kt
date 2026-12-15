package me.preonic.clearline

import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.QuitMode
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.SlipRecord
import me.preonic.clearline.domain.model.TaperCurve
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuitStatsCalculatorTest {

    @Test
    fun coldTurkeyStatsComputeMoneyUnitsAndLifeRegainedAccurately() {
        val now = 1_700_000_000_000L
        val tenDaysAgo = now - 10L * 86_400_000L
        val profile = QuitProfile(
            onboardingCompleted = true,
            quitMode = QuitMode.COLD_TURKEY,
            quitTimestampMillis = tenDaysAgo,
            unitsPerDay = 20.0,
            unitsPerPack = 20,
            costPerPack = 10.0,
            minutesPerUnit = 6.0,
            nicotineMgPerUnit = 1.2,
            tarMgPerUnit = 10.0
        )

        val stats = QuitStatsCalculator.computeStats(profile, now)
        assertFalse(stats.duration.isFuture)
        assertEquals(10, stats.duration.days)
        assertEquals(200.0, stats.unitsAvoided, 0.01)
        assertEquals(100.0, stats.moneySaved, 0.01)
        assertEquals(2200.0, stats.lifeRegainedMinutes, 0.01)
        assertEquals(1200.0, stats.timeReclaimedMinutes, 0.01)
        assertEquals(240.0, stats.nicotineAvoidedMg, 0.01)
        assertEquals(2.0, stats.tarAvoidedGrams, 0.01)
    }

    @Test
    fun futureQuitDateProducesCountdownAndZeroSavings() {
        val now = 1_700_000_000_000L
        val inFiveDays = now + 5L * 86_400_000L
        val profile = QuitProfile(quitTimestampMillis = inFiveDays, unitsPerDay = 15.0, costPerPack = 12.0)

        val stats = QuitStatsCalculator.computeStats(profile, now)
        assertTrue(stats.duration.isFuture)
        assertEquals(5, stats.duration.days)
        assertEquals(0.0, stats.unitsAvoided, 0.001)
        assertEquals(0.0, stats.moneySaved, 0.001)
    }

    @Test
    fun singleSlipSubtractsUnitsWithoutResettingTimer() {
        val now = 1_700_000_000_000L
        val twoDaysAgo = now - 2L * 86_400_000L
        val profile = QuitProfile(quitTimestampMillis = twoDaysAgo, unitsPerDay = 10.0, unitsPerPack = 20, costPerPack = 10.0)
        val slips = listOf(
            SlipRecord(id = 1, timestampMillis = now - 3_600_000L, unitsConsumed = 2, trigger = "Stress", reflection = "Paused", causedReset = false)
        )

        val stats = QuitStatsCalculator.computeStats(profile, now, slips)
        assertEquals(18.0, stats.unitsAvoided, 0.01)
        assertEquals(9.0, stats.moneySaved, 0.01)
    }

    @Test
    fun zeroValuesDoNotDivideByZero() {
        val now = 1_700_000_000_000L
        val profile = QuitProfile(quitTimestampMillis = now - 86_400_000L, unitsPerDay = 0.0, unitsPerPack = 0, costPerPack = 0.0)
        val stats = QuitStatsCalculator.computeStats(profile, now)
        assertEquals(0.0, stats.moneySaved, 0.001)
        assertEquals(0.0, stats.unitsAvoided, 0.001)
    }

    @Test
    fun compoundInterestExceedsLinearSavings() {
        val linearTenYear = 10.0 * 365.25 * 10
        val investedTenYear = QuitStatsCalculator.computeCompoundInvestmentValue(10.0, 8.0, 10)
        assertTrue("Expected $investedTenYear > $linearTenYear", investedTenYear > linearTenYear)
    }

    @Test
    fun taperAllowanceReducesForLinearAndStepDown() {
        val start = 1_700_000_000_000L
        val target = start + 28L * 86_400_000L
        val midpoint = start + 14L * 86_400_000L

        val linearProfile = QuitProfile(
            quitMode = QuitMode.GRADUAL_TAPER,
            taperStartTimestampMillis = start,
            taperTargetTimestampMillis = target,
            taperStartDailyUnits = 20,
            taperCurve = TaperCurve.LINEAR
        )
        assertEquals(10, QuitStatsCalculator.computeTaperAllowance(linearProfile, midpoint))
        assertEquals(0, QuitStatsCalculator.computeTaperAllowance(linearProfile, target + 1000L))

        val stepProfile = linearProfile.copy(taperCurve = TaperCurve.STEP_DOWN)
        assertEquals(10, QuitStatsCalculator.computeTaperAllowance(stepProfile, midpoint))
    }
}
