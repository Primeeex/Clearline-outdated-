package me.preonic.clearline.data.backup

import me.preonic.clearline.domain.calculator.QuitStatsCalculator
import me.preonic.clearline.domain.model.ClearlineBackupBundle
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupSerializer {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodeToJson(bundle: ClearlineBackupBundle): String = json.encodeToString(bundle)

    fun decodeFromJson(raw: String): Result<ClearlineBackupBundle> = runCatching {
        val parsed = json.decodeFromString<ClearlineBackupBundle>(raw)
        require(parsed.schemaVersion >= 1) { "Unsupported Clearline backup schema version." }
        parsed
    }

    fun exportCravingsToCsv(bundle: ClearlineBackupBundle): String {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("Timestamp,Intensity,Outcome,Mood,Triggers,CopingTool,Note")
        for (c in bundle.cravings) {
            val ts = dateFmt.format(Date(c.timestampMillis))
            val triggers = csvEscape(c.triggers.joinToString("; "))
            val tool = csvEscape(c.copingTool)
            val note = csvEscape(c.note)
            sb.appendLine("$ts,${c.intensity},${c.outcome.name},${c.mood},$triggers,$tool,$note")
        }
        return sb.toString()
    }

    fun exportProgressReportToMarkdown(bundle: ClearlineBackupBundle, nowMillis: Long): String {
        val profile = bundle.preferences.profile
        val stats = QuitStatsCalculator.computeStats(profile, nowMillis, bundle.slips)
        val resistancePct = (QuitStatsCalculator.computeResistanceRate(bundle.cravings) * 100).toInt()
        val topTriggers = QuitStatsCalculator.computeTopTriggers(bundle.cravings).take(5)

        return buildString {
            appendLine("# Clearline Progress Report")
            appendLine()
            appendLine("- **Product:** ${profile.productType.displayName}")
            appendLine("- **Quit Mode:** ${profile.quitMode.displayName}")
            appendLine("- **Smoke-Free Duration:** ${stats.duration.years}y ${stats.duration.months}m ${stats.duration.days}d ${stats.duration.hours}h ${stats.duration.minutes}m")
            appendLine("- **Money Saved:** ${profile.currencySymbol}${"%.2f".format(Locale.US, stats.moneySaved)}")
            appendLine("- **Units Avoided:** ${stats.unitsAvoided.toInt()} ${profile.productType.unitPlural}")
            appendLine("- **Life Regained (est.):** ${QuitStatsCalculator.formatDurationCompact(stats.lifeRegainedMinutes)}")
            appendLine("- **Cravings Logged:** ${bundle.cravings.size} (${resistancePct}% resisted)")
            appendLine("- **Daily Pledges Completed:** ${bundle.pledges.count { it.morningCommittedAtMillis != null }}")
            appendLine()
            if (topTriggers.isNotEmpty()) {
                appendLine("## Top Craving Triggers")
                topTriggers.forEach { (trigger, count) ->
                    appendLine("- **$trigger** ($count) — ${QuitStatsCalculator.triggerCounterStrategy(trigger)}")
                }
                appendLine()
            }
            appendLine("## Personal Why")
            appendLine("> ${profile.personalLetter}")
        }
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
