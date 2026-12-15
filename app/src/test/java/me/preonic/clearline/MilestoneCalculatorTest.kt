package me.preonic.clearline

import me.preonic.clearline.domain.calculator.MilestoneCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MilestoneCalculatorTest {

    @Test
    fun allFourteenMilestonesExistAndClampProgressProperly() {
        assertEquals(14, MilestoneCalculator.milestones.size)

        val quit = 1_700_000_000_000L
        val beforeQuit = quit - 60_000L
        val beforeStatuses = MilestoneCalculator.evaluateAll(quit, beforeQuit)
        beforeStatuses.forEach {
            assertEquals(0f, it.progress, 0.0001f)
            assertFalse(it.isUnlocked)
        }

        val afterTwentyYears = quit + 20L * 365L * 86_400_000L
        val afterStatuses = MilestoneCalculator.evaluateAll(quit, afterTwentyYears)
        afterStatuses.forEach {
            assertEquals(1f, it.progress, 0.0001f)
            assertTrue(it.isUnlocked)
        }
    }

    @Test
    fun halfwayThroughFirstMilestoneReportsFiftyPercent() {
        val quit = 1_700_000_000_000L
        val tenMinutesLater = quit + 10L * 60_000L
        val statuses = MilestoneCalculator.evaluateAll(quit, tenMinutesLater)
        assertEquals(0.5f, statuses.first().progress, 0.001f)
        assertFalse(statuses.first().isUnlocked)
    }
}
