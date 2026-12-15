package me.preonic.clearline.domain.calculator

import me.preonic.clearline.domain.model.HealthMilestone
import me.preonic.clearline.domain.model.MilestoneStatus
import kotlin.math.max

object MilestoneCalculator {

    val milestones: List<HealthMilestone> = listOf(
        HealthMilestone(
            id = "m_20m",
            title = "Heart Rate & Blood Pressure Drop",
            timeframeLabel = "20 Minutes",
            durationSeconds = 20L * 60L,
            summary = "Elevated pulse and peripheral blood pressure begin returning toward resting baseline.",
            scienceNote = "Nicotine stimulates adrenal epinephrine release, constricting peripheral vessels and accelerating pulse. Within 20 minutes of stopping, acute sympathetic stimulation starts easing.",
            sourceCitation = "WHO / American Heart Association"
        ),
        HealthMilestone(
            id = "m_8h",
            title = "Carbon Monoxide Levels Halve",
            timeframeLabel = "8 Hours",
            durationSeconds = 8L * 3_600L,
            summary = "Blood carbon monoxide drops by half and oxygen saturation climbs back toward normal.",
            scienceNote = "Carbon monoxide binds hemoglobin ~200x more tightly than oxygen. After 8 smoke-free hours, clearance frees hemoglobin sites so tissues receive healthier oxygen delivery.",
            sourceCitation = "CDC / NHS Tobacco Cessation"
        ),
        HealthMilestone(
            id = "m_24h",
            title = "Carbon Monoxide Eliminated",
            timeframeLabel = "24 Hours",
            durationSeconds = 24L * 3_600L,
            summary = "Carbon monoxide is cleared from the bloodstream and acute heart attack risk starts falling.",
            scienceNote = "Within one full day without smoke, blood CO reaches non-smoker levels and the lungs begin mobilizing mucus and particulate debris.",
            sourceCitation = "WHO / American Cancer Society"
        ),
        HealthMilestone(
            id = "m_48h",
            title = "Nicotine Cleared & Senses Sharpen",
            timeframeLabel = "48 Hours",
            durationSeconds = 48L * 3_600L,
            summary = "Free nicotine leaves the body; olfactory and taste nerve endings begin regenerating.",
            scienceNote = "Nicotine's biological half-life is ~2 hours. By 48 hours, circulating nicotine is eliminated and damaged chemoreceptors in the nose and tongue start recovering sensitivity.",
            sourceCitation = "American Cancer Society"
        ),
        HealthMilestone(
            id = "m_72h",
            title = "Bronchial Tubes Relax & Energy Rises",
            timeframeLabel = "72 Hours",
            durationSeconds = 72L * 3_600L,
            summary = "Airways relax, breathing feels deeper, and physical withdrawal begins passing its peak.",
            scienceNote = "Smooth muscle tone in the bronchial tree loosens once repeated airway irritation halts, lowering airflow resistance and improving oxygen exchange.",
            sourceCitation = "CDC / American Lung Association"
        ),
        HealthMilestone(
            id = "m_2w",
            title = "Circulation & Exercise Tolerance Improve",
            timeframeLabel = "2 Weeks",
            durationSeconds = 14L * 86_400L,
            summary = "Microvascular blood flow improves, making brisk walking and workouts noticeably easier.",
            scienceNote = "Endothelial function recovers steadily over the first 2 to 12 weeks, increasing peripheral perfusion and reducing exercise-induced breathlessness.",
            sourceCitation = "WHO / Surgeon General Report"
        ),
        HealthMilestone(
            id = "m_1m",
            title = "Lung Cilia Regenerate",
            timeframeLabel = "1 Month",
            durationSeconds = 30L * 86_400L,
            summary = "Microscopic cilia regain normal sweeping motion; coughing and shortness of breath decrease.",
            scienceNote = "Ciliated epithelial cells lining the bronchi recover from smoke paralysis, restoring mucociliary clearance and lowering susceptibility to lower-respiratory infections.",
            sourceCitation = "CDC / American Cancer Society"
        ),
        HealthMilestone(
            id = "m_3m",
            title = "Lung Function Increases Up to 30%",
            timeframeLabel = "3 Months",
            durationSeconds = 90L * 86_400L,
            summary = "Forced expiratory capacity and aerobic stamina improve substantially.",
            scienceNote = "Reduced airway inflammation and restored ciliary transport combine with improved vascular tone to boost measurable pulmonary efficiency.",
            sourceCitation = "American Lung Association"
        ),
        HealthMilestone(
            id = "m_6m",
            title = "Lower Airway Mucus & Steadier Stress Response",
            timeframeLabel = "6 Months",
            durationSeconds = 182L * 86_400L,
            summary = "Sinus congestion drops markedly and baseline stress regulation stabilizes without nicotine spikes.",
            scienceNote = "Nicotinic acetylcholine receptor density normalizes back toward non-smoker levels, ending the chronic mini-withdrawal cycle that mimicked anxiety.",
            sourceCitation = "CDC / Behavioral Health Research"
        ),
        HealthMilestone(
            id = "m_9m",
            title = "Deep Lung Healing & Fewer Infections",
            timeframeLabel = "9 Months",
            durationSeconds = 274L * 86_400L,
            summary = "Delicate airway linings have substantially healed, reducing fatigue and sinus infections.",
            scienceNote = "Persistent inflammation subsides across small airways, significantly decreasing chronic bronchitis symptoms and boosting everyday energy.",
            sourceCitation = "WHO / American Cancer Society"
        ),
        HealthMilestone(
            id = "m_1y",
            title = "Coronary Heart Disease Risk Halved",
            timeframeLabel = "1 Year",
            durationSeconds = 365L * 86_400L,
            summary = "Your excess risk of coronary heart disease is cut roughly in half compared to continuing to smoke.",
            scienceNote = "A full smoke-free year dramatically lowers platelet stickiness, arterial inflammation, and LDL oxidation—key drivers of coronary events.",
            sourceCitation = "WHO / CDC"
        ),
        HealthMilestone(
            id = "m_5y",
            title = "Stroke Risk Matches a Non-Smoker",
            timeframeLabel = "5 Years",
            durationSeconds = 5L * 365L * 86_400L,
            summary = "Arteries and blood vessels widen again; stroke risk drops to that of someone who never smoked.",
            scienceNote = "Five smoke-free years allow sustained cerebrovascular remodeling and lower risk of cancers of the mouth, throat, esophagus, and bladder by half.",
            sourceCitation = "American Cancer Society / WHO"
        ),
        HealthMilestone(
            id = "m_10y",
            title = "Lung Cancer Mortality Risk Cut in Half",
            timeframeLabel = "10 Years",
            durationSeconds = 10L * 365L * 86_400L,
            summary = "Risk of dying from lung cancer is roughly half that of a person who continues smoking.",
            scienceNote = "Long-term elimination of carcinogenic polycyclic aromatic hydrocarbons allows precancerous epithelial cells to be replaced by healthy tissue.",
            sourceCitation = "CDC / American Cancer Society"
        ),
        HealthMilestone(
            id = "m_15y",
            title = "Heart Disease Risk Matches a Lifelong Non-Smoker",
            timeframeLabel = "15 Years",
            durationSeconds = 15L * 365L * 86_400L,
            summary = "Your coronary heart disease risk is statistically comparable to someone who has never smoked.",
            scienceNote = "Fifteen years of tobacco abstinence marks a landmark cardiovascular milestone recognized across international epidemiological cohorts.",
            sourceCitation = "WHO / American Heart Association"
        )
    )

    fun evaluateAll(quitTimestampMillis: Long, nowMillis: Long): List<MilestoneStatus> {
        val elapsedSeconds = max(0L, (nowMillis - quitTimestampMillis) / 1000L)
        return milestones.map { milestone ->
            val rawProgress = if (milestone.durationSeconds <= 0L) {
                1f
            } else {
                (elapsedSeconds.toDouble() / milestone.durationSeconds.toDouble()).toFloat()
            }
            val clampedProgress = rawProgress.coerceIn(0f, 1f)
            val isUnlocked = elapsedSeconds >= milestone.durationSeconds
            val unlockTimestampMillis = quitTimestampMillis + (milestone.durationSeconds * 1000L)
            val remainingSeconds = max(0L, milestone.durationSeconds - elapsedSeconds)
            MilestoneStatus(
                milestone = milestone,
                progress = clampedProgress,
                isUnlocked = isUnlocked,
                unlockTimestampMillis = unlockTimestampMillis,
                remainingSeconds = remainingSeconds
            )
        }
    }

    fun nextMilestone(quitTimestampMillis: Long, nowMillis: Long): MilestoneStatus {
        val statuses = evaluateAll(quitTimestampMillis, nowMillis)
        return statuses.firstOrNull { !it.isUnlocked } ?: statuses.last()
    }
}
