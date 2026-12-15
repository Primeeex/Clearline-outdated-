package me.preonic.clearline.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import me.preonic.clearline.domain.model.AppPreferences
import me.preonic.clearline.domain.model.NotificationSettings
import me.preonic.clearline.domain.model.ProductType
import me.preonic.clearline.domain.model.QuitMode
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.TaperCurve
import me.preonic.clearline.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.clearlineDataStore: DataStore<Preferences> by preferencesDataStore(name = "clearline_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PRODUCT_TYPE = stringPreferencesKey("product_type")
        val CUSTOM_PRODUCT_NAME = stringPreferencesKey("custom_product_name")
        val QUIT_MODE = stringPreferencesKey("quit_mode")
        val QUIT_TS = longPreferencesKey("quit_timestamp_millis")
        val TAPER_START_TS = longPreferencesKey("taper_start_ts")
        val TAPER_TARGET_TS = longPreferencesKey("taper_target_ts")
        val TAPER_START_UNITS = intPreferencesKey("taper_start_units")
        val TAPER_CURVE = stringPreferencesKey("taper_curve")
        val UNITS_PER_DAY = doublePreferencesKey("units_per_day")
        val UNITS_PER_PACK = intPreferencesKey("units_per_pack")
        val COST_PER_PACK = doublePreferencesKey("cost_per_pack")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val YEARS_SMOKED = intPreferencesKey("years_smoked")
        val NICOTINE_MG = doublePreferencesKey("nicotine_mg")
        val TAR_MG = doublePreferencesKey("tar_mg")
        val MINUTES_PER_UNIT = doublePreferencesKey("minutes_per_unit")
        val MOTIVATIONS = stringPreferencesKey("motivations")
        val PERSONAL_LETTER = stringPreferencesKey("personal_letter")
        val MOTIVATION_PHOTO_PATH = stringPreferencesKey("motivation_photo_path")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")

        val NOTIF_MILESTONES = booleanPreferencesKey("notif_milestones")
        val NOTIF_MORNING = booleanPreferencesKey("notif_morning")
        val NOTIF_MORNING_HOUR = intPreferencesKey("notif_morning_hour")
        val NOTIF_MORNING_MIN = intPreferencesKey("notif_morning_min")
        val NOTIF_EVENING = booleanPreferencesKey("notif_evening")
        val NOTIF_EVENING_HOUR = intPreferencesKey("notif_evening_hour")
        val NOTIF_EVENING_MIN = intPreferencesKey("notif_evening_min")
        val NOTIF_HIGH_RISK = booleanPreferencesKey("notif_high_risk")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
    }

    val preferencesFlow: Flow<AppPreferences> = context.clearlineDataStore.data.map { prefs ->
        val defaultNow = System.currentTimeMillis()
        val profile = QuitProfile(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            productType = prefs[Keys.PRODUCT_TYPE]?.let { runCatching { ProductType.valueOf(it) }.getOrNull() }
                ?: ProductType.CIGARETTES,
            customProductName = prefs[Keys.CUSTOM_PRODUCT_NAME] ?: "",
            quitMode = prefs[Keys.QUIT_MODE]?.let { runCatching { QuitMode.valueOf(it) }.getOrNull() }
                ?: QuitMode.COLD_TURKEY,
            quitTimestampMillis = prefs[Keys.QUIT_TS] ?: defaultNow,
            taperStartTimestampMillis = prefs[Keys.TAPER_START_TS] ?: defaultNow,
            taperTargetTimestampMillis = prefs[Keys.TAPER_TARGET_TS] ?: (defaultNow + 30L * 86_400_000L),
            taperStartDailyUnits = prefs[Keys.TAPER_START_UNITS] ?: 20,
            taperCurve = prefs[Keys.TAPER_CURVE]?.let { runCatching { TaperCurve.valueOf(it) }.getOrNull() }
                ?: TaperCurve.LINEAR,
            unitsPerDay = prefs[Keys.UNITS_PER_DAY] ?: 15.0,
            unitsPerPack = prefs[Keys.UNITS_PER_PACK] ?: 20,
            costPerPack = prefs[Keys.COST_PER_PACK] ?: 10.50,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "$",
            yearsSmoked = prefs[Keys.YEARS_SMOKED] ?: 5,
            nicotineMgPerUnit = prefs[Keys.NICOTINE_MG] ?: 1.2,
            tarMgPerUnit = prefs[Keys.TAR_MG] ?: 10.0,
            minutesPerUnit = prefs[Keys.MINUTES_PER_UNIT] ?: 6.0,
            motivations = prefs[Keys.MOTIVATIONS]?.split("|")?.filter { it.isNotBlank() }
                ?: listOf("Health", "Money", "Freedom"),
            personalLetter = prefs[Keys.PERSONAL_LETTER]
                ?: "I am choosing clear lungs, steady energy, and freedom from nicotine.",
            motivationPhotoPath = prefs[Keys.MOTIVATION_PHOTO_PATH]?.takeIf { it.isNotBlank() }
        )

        val notifications = NotificationSettings(
            milestoneAlertsEnabled = prefs[Keys.NOTIF_MILESTONES] ?: true,
            morningPledgeEnabled = prefs[Keys.NOTIF_MORNING] ?: true,
            morningPledgeHour = prefs[Keys.NOTIF_MORNING_HOUR] ?: 8,
            morningPledgeMinute = prefs[Keys.NOTIF_MORNING_MIN] ?: 30,
            eveningReflectionEnabled = prefs[Keys.NOTIF_EVENING] ?: true,
            eveningReflectionHour = prefs[Keys.NOTIF_EVENING_HOUR] ?: 21,
            eveningReflectionMinute = prefs[Keys.NOTIF_EVENING_MIN] ?: 0,
            highRiskNudgeEnabled = prefs[Keys.NOTIF_HIGH_RISK] ?: true,
            quietHoursStart = prefs[Keys.QUIET_START] ?: 22,
            quietHoursEnd = prefs[Keys.QUIET_END] ?: 7
        )

        AppPreferences(
            profile = profile,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            notifications = notifications
        )
    }

    suspend fun getPreferencesOnce(): AppPreferences = preferencesFlow.first()

    suspend fun saveProfile(profile: QuitProfile) {
        context.clearlineDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = profile.onboardingCompleted
            prefs[Keys.PRODUCT_TYPE] = profile.productType.name
            prefs[Keys.CUSTOM_PRODUCT_NAME] = profile.customProductName
            prefs[Keys.QUIT_MODE] = profile.quitMode.name
            prefs[Keys.QUIT_TS] = profile.quitTimestampMillis
            prefs[Keys.TAPER_START_TS] = profile.taperStartTimestampMillis
            prefs[Keys.TAPER_TARGET_TS] = profile.taperTargetTimestampMillis
            prefs[Keys.TAPER_START_UNITS] = profile.taperStartDailyUnits
            prefs[Keys.TAPER_CURVE] = profile.taperCurve.name
            prefs[Keys.UNITS_PER_DAY] = profile.unitsPerDay
            prefs[Keys.UNITS_PER_PACK] = profile.unitsPerPack
            prefs[Keys.COST_PER_PACK] = profile.costPerPack
            prefs[Keys.CURRENCY_SYMBOL] = profile.currencySymbol
            prefs[Keys.YEARS_SMOKED] = profile.yearsSmoked
            prefs[Keys.NICOTINE_MG] = profile.nicotineMgPerUnit
            prefs[Keys.TAR_MG] = profile.tarMgPerUnit
            prefs[Keys.MINUTES_PER_UNIT] = profile.minutesPerUnit
            prefs[Keys.MOTIVATIONS] = profile.motivations.joinToString("|")
            prefs[Keys.PERSONAL_LETTER] = profile.personalLetter
            prefs[Keys.MOTIVATION_PHOTO_PATH] = profile.motivationPhotoPath ?: ""
        }
    }

    suspend fun saveAppPreferences(appPrefs: AppPreferences) {
        saveProfile(appPrefs.profile)
        context.clearlineDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = appPrefs.themeMode.name
            prefs[Keys.DYNAMIC_COLOR] = appPrefs.dynamicColor
            prefs[Keys.BIOMETRIC_LOCK] = appPrefs.biometricLockEnabled
            prefs[Keys.NOTIF_MILESTONES] = appPrefs.notifications.milestoneAlertsEnabled
            prefs[Keys.NOTIF_MORNING] = appPrefs.notifications.morningPledgeEnabled
            prefs[Keys.NOTIF_MORNING_HOUR] = appPrefs.notifications.morningPledgeHour
            prefs[Keys.NOTIF_MORNING_MIN] = appPrefs.notifications.morningPledgeMinute
            prefs[Keys.NOTIF_EVENING] = appPrefs.notifications.eveningReflectionEnabled
            prefs[Keys.NOTIF_EVENING_HOUR] = appPrefs.notifications.eveningReflectionHour
            prefs[Keys.NOTIF_EVENING_MIN] = appPrefs.notifications.eveningReflectionMinute
            prefs[Keys.NOTIF_HIGH_RISK] = appPrefs.notifications.highRiskNudgeEnabled
            prefs[Keys.QUIET_START] = appPrefs.notifications.quietHoursStart
            prefs[Keys.QUIET_END] = appPrefs.notifications.quietHoursEnd
        }
    }

    suspend fun updateTheme(mode: ThemeMode, dynamicColor: Boolean) {
        context.clearlineDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
            prefs[Keys.DYNAMIC_COLOR] = dynamicColor
        }
    }

    suspend fun updateBiometricLock(enabled: Boolean) {
        context.clearlineDataStore.edit { prefs ->
            prefs[Keys.BIOMETRIC_LOCK] = enabled
        }
    }

    suspend fun updateNotifications(settings: NotificationSettings) {
        context.clearlineDataStore.edit { prefs ->
            prefs[Keys.NOTIF_MILESTONES] = settings.milestoneAlertsEnabled
            prefs[Keys.NOTIF_MORNING] = settings.morningPledgeEnabled
            prefs[Keys.NOTIF_MORNING_HOUR] = settings.morningPledgeHour
            prefs[Keys.NOTIF_MORNING_MIN] = settings.morningPledgeMinute
            prefs[Keys.NOTIF_EVENING] = settings.eveningReflectionEnabled
            prefs[Keys.NOTIF_EVENING_HOUR] = settings.eveningReflectionHour
            prefs[Keys.NOTIF_EVENING_MIN] = settings.eveningReflectionMinute
            prefs[Keys.NOTIF_HIGH_RISK] = settings.highRiskNudgeEnabled
            prefs[Keys.QUIET_START] = settings.quietHoursStart
            prefs[Keys.QUIET_END] = settings.quietHoursEnd
        }
    }

    suspend fun clearAll() {
        context.clearlineDataStore.edit { it.clear() }
    }
}
