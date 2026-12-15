package me.preonic.clearline.domain.calculator

import me.preonic.clearline.domain.model.CravingOutcome
import me.preonic.clearline.domain.model.CravingRecord
import me.preonic.clearline.domain.model.DurationBreakdown
import me.preonic.clearline.domain.model.QuitMode
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.QuitStats
import me.preonic.clearline.domain.model.SlipRecord
import me.preonic.clearline.domain.model.TaperCurve
import me.preonic.clearline.domain.model.TaperLogRecord
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

object QuitStatsCalculator {

    private const val SECONDS_PER_MINUTE = 60L
    private const val SECONDS_PER_HOUR = 3_600L
    private const val SECONDS_PER_DAY = 86_400L
    private const val DAYS_PER_MONTH = 30.4375
    private const val DAYS_PER_YEAR = 365.25
    const val LIFE_MINUTES_PER_UNIT = 11.0

    fun computeStats(
        profile: QuitProfile,
        nowMillis: Long,
        slips: List<SlipRecord> = emptyList(),
        taperLogsToday: List<TaperLogRecord> = emptyList()
    ): QuitStats {
        val diffMillis = nowMillis - profile.quitTimestampMillis
        val isFuture = diffMillis < 0L
        val absSeconds = kotlin.math.abs(diffMillis) / 1000L
        val duration = breakDownSeconds(absSeconds, isFuture)

        val safePackSize = max(1, profile.unitsPerPack)
        val safeUnitsPerDay = max(0.0, profile.unitsPerDay)
        val safeCostPerPack = max(0.0, profile.costPerPack)
        val costPerUnit = safeCostPerPack / safePackSize.toDouble()
        val dailySavingsRate = safeUnitsPerDay * costPerUnit

        val elapsedDays = if (isFuture) 0.0 else absSeconds.toDouble() / SECONDS_PER_DAY.toDouble()
        val slipUnitsAfterQuit = slips
            .filter { !it.causedReset && it.timestampMillis >= profile.quitTimestampMillis }
            .sumOf { max(0, it.unitsConsumed) }

        val taperSmokedToday = taperLogsToday.sumOf { max(0, it.units) }
        val taperAllowanceToday = computeTaperAllowance(profile, nowMillis)
        val taperCooldownMinutes = computeTaperCooldownMinutes(taperAllowanceToday, taperLogsToday, nowMillis)

        val rawUnitsAvoided = if (profile.quitMode == QuitMode.GRADUAL_TAPER) {
            val taperElapsedDays = max(0.0, (nowMillis - profile.taperStartTimestampMillis).toDouble() / 86_400_000.0)
            val expectedBaseline = taperElapsedDays * max(0, profile.taperStartDailyUnits)
            max(0.0, expectedBaseline - slipUnitsAfterQuit - taperSmokedToday)
        } else {
            max(0.0, elapsedDays * safeUnitsPerDay - slipUnitsAfterQuit)
        }

        val moneySaved = rawUnitsAvoided * costPerUnit
        val lifeRegainedMinutes = rawUnitsAvoided * LIFE_MINUTES_PER_UNIT
        val timeReclaimedMinutes = rawUnitsAvoided * max(0.0, profile.minutesPerUnit)
        val nicotineAvoidedMg = rawUnitsAvoided * max(0.0, profile.nicotineMgPerUnit)
        val tarAvoidedGrams = (rawUnitsAvoided * max(0.0, profile.tarMgPerUnit)) / 1000.0

        return QuitStats(
            duration = duration,
            unitsAvoided = rawUnitsAvoided,
            moneySaved = moneySaved,
            lifeRegainedMinutes = lifeRegainedMinutes,
            timeReclaimedMinutes = timeReclaimedMinutes,
            nicotineAvoidedMg = nicotineAvoidedMg,
            tarAvoidedGrams = tarAvoidedGrams,
            dailySavingsRate = dailySavingsRate,
            taperAllowanceToday = taperAllowanceToday,
            taperSmokedToday = taperSmokedToday,
            taperCooldownMinutes = taperCooldownMinutes
        )
    }

    fun breakDownSeconds(totalSeconds: Long, isFuture: Boolean): DurationBreakdown {
        val safeTotal = max(0L, totalSeconds)
        val totalDays = safeTotal / SECONDS_PER_DAY
        val years = floor(totalDays / DAYS_PER_YEAR).toInt()
        val remAfterYears = totalDays - floor(years * DAYS_PER_YEAR).toLong()
        val months = floor(remAfterYears / DAYS_PER_MONTH).toInt()
        val days = max(0L, remAfterYears - floor(months * DAYS_PER_MONTH).toLong()).toInt()
        val remSeconds = safeTotal % SECONDS_PER_DAY
        val hours = (remSeconds / SECONDS_PER_HOUR).toInt()
        val minutes = ((remSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE).toInt()
        val seconds = (remSeconds % SECONDS_PER_MINUTE).toInt()

        return DurationBreakdown(
            isFuture = isFuture,
            totalSeconds = safeTotal,
            years = years,
            months = months,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds
        )
    }

    fun computeTaperAllowance(profile: QuitProfile, nowMillis: Long): Int {
        if (profile.quitMode != QuitMode.GRADUAL_TAPER) return 0
        val startUnits = max(0, profile.taperStartDailyUnits)
        if (startUnits == 0) return 0

        val totalSpanMillis = max(86_400_000L, profile.taperTargetTimestampMillis - profile.taperStartTimestampMillis)
        val elapsedMillis = (nowMillis - profile.taperStartTimestampMillis).coerceIn(0L, totalSpanMillis)
        val progress = elapsedMillis.toDouble() / totalSpanMillis.toDouble()

        if (nowMillis >= profile.taperTargetTimestampMillis) return 0

        return when (profile.taperCurve) {
            TaperCurve.LINEAR -> {
                ceil(startUnits * (1.0 - progress)).toInt().coerceIn(0, startUnits)
            }
            TaperCurve.STEP_DOWN -> {
                val totalWeeks = max(1, ceil(totalSpanMillis.toDouble() / (7.0 * 86_400_000.0)).toInt())
                val currentWeek = floor(elapsedMillis.toDouble() / (7.0 * 86_400_000.0)).toInt().coerceIn(0, totalWeeks)
                val stepFraction = currentWeek.toDouble() / totalWeeks.toDouble()
                ceil(startUnits * (1.0 - stepFraction)).toInt().coerceIn(0, startUnits)
            }
        }
    }

    fun computeTaperCooldownMinutes(
        allowanceToday: Int,
        taperLogsToday: List<TaperLogRecord>,
        nowMillis: Long
    ): Int {
        if (allowanceToday <= 0) return 0
        val wakingMinutes = 16 * 60
        val spacingMinutes = max(15, (wakingMinutes.toDouble() / allowanceToday.toDouble()).roundToInt())
        val lastLog = taperLogsToday.maxByOrNull { it.timestampMillis } ?: return 0
        val elapsedMinutes = ((nowMillis - lastLog.timestampMillis) / 60_000L).toInt()
        return max(0, spacingMinutes - elapsedMinutes)
    }

    /**
     * Future value of regular monthly contributions compounded monthly.
     * FV = P * (((1 + r)^n - 1) / r)
     */
    fun computeCompoundInvestmentValue(
        dailySavingsRate: Double,
        annualReturnPercent: Double,
        years: Int
    ): Double {
        if (dailySavingsRate <= 0.0 || years <= 0) return 0.0
        val monthlyContribution = dailySavingsRate * (DAYS_PER_YEAR / 12.0)
        val months = years * 12
        val monthlyRate = (annualReturnPercent / 100.0) / 12.0
        if (monthlyRate <= 0.0) return monthlyContribution * months
        return monthlyContribution * (((1.0 + monthlyRate).pow(months) - 1.0) / monthlyRate)
    }

    fun computeHourlyRiskHeatmap(
        cravings: List<CravingRecord>,
        timeZone: TimeZone = TimeZone.getDefault()
    ): IntArray {
        val buckets = IntArray(24)
        val calendar = Calendar.getInstance(timeZone)
        for (entry in cravings) {
            calendar.timeInMillis = entry.timestampMillis
            val hour = calendar.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
            buckets[hour] = buckets[hour] + 1
        }
        return buckets
    }

    fun computePeakRiskHour(cravings: List<CravingRecord>, timeZone: TimeZone = TimeZone.getDefault()): Int? {
        if (cravings.isEmpty()) return null
        val buckets = computeHourlyRiskHeatmap(cravings, timeZone)
        val maxCount = buckets.maxOrNull() ?: 0
        if (maxCount == 0) return null
        return buckets.indexOfFirst { it == maxCount }
    }

    fun computeTopTriggers(cravings: List<CravingRecord>): List<Pair<String, Int>> {
        val counts = mutableMapOf<String, Int>()
        for (entry in cravings) {
            for (trigger in entry.triggers) {
                val key = trigger.trim()
                if (key.isNotEmpty()) {
                    counts[key] = (counts[key] ?: 0) + 1
                }
            }
        }
        return counts.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    fun computeResistanceRate(cravings: List<CravingRecord>): Float {
        if (cravings.isEmpty()) return 1f
        val resisted = cravings.count { it.outcome == CravingOutcome.RESISTED }
        return (resisted.toFloat() / cravings.size.toFloat()).coerceIn(0f, 1f)
    }

    fun triggerCounterStrategy(trigger: String): String = when (trigger.lowercase()) {
        "stress" -> "Take 3 cycles of 4-7-8 breathing; stress drops faster without nicotine's heart-rate spike."
        "coffee" -> "Switch mugs, drink a tall glass of cold water first, or move to a different chair during coffee."
        "alcohol" -> "Alternate every alcoholic drink with sparkling water and step outside only with non-smoking friends."
        "after meal" -> "Brush your teeth, chew mint gum, or take a brisk 5-minute walk immediately after eating."
        "social" -> "Keep your hands occupied with a cold glass or phone and practice saying 'I'm a non-smoker now.'"
        "boredom" -> "Open Zen Bubble Pop or Pattern Memory for 2 minutes until the dopamine wave crests."
        "driving" -> "Keep cinnamon toothpicks or mints in the center console and play an engaging podcast."
        "waking up" -> "Drink 300ml of water immediately upon waking and commit to your Clearline Daily Pledge."
        "work" -> "Take a 3-minute stretch break away from your desk rather than stepping out to smoke."
        else -> "Delay 5 minutes, take deep breaths, drink cold water, and shift your physical environment."
    }

    fun formatDurationCompact(minutes: Double): String {
        val totalMinutes = max(0L, floor(minutes).toLong())
        val days = totalMinutes / (60 * 24)
        val hours = (totalMinutes % (60 * 24)) / 60
        val mins = totalMinutes % 60
        return when {
            days > 0 -> "${days}d ${hours}h"
            hours > 0 -> "${hours}h ${mins}m"
            else -> "${mins}m"
        }
    }
}
