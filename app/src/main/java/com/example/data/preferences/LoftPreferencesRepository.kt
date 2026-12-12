package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.loftDataStore: DataStore<Preferences> by preferencesDataStore(name = "ipigeon_loft_prefs")

object PremiumConfig {
    /**
     * Set to "all_free" (everything unlocked) or "code" (PRO features require a valid owner code).
     */
    const val PREMIUM_MODE: String = "all_free"
}

enum class DistanceUnit(val shortLabel: String) {
    KM("km"),
    MILES("mi")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class LoftProfile(
    val loftName: String = "My Home Loft",
    val fancierName: String = "Francis Mangupit",
    val username: String = "ipigeon",
    val email: String = "francismangupit771@gmail.com",
    val clubName: String = "",
    val cityAddress: String = "",
    val homeLat: Double? = null,
    val homeLng: Double? = null,
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val premiumMode: String = PremiumConfig.PREMIUM_MODE,
    val unlockedProCode: String = "",
    val referralCode: String = "TMP-LOFT01",
    val commissionBalancePhp: Double = 0.0,
    val isLoggedOut: Boolean = false,
    val lastBackupMillis: Long? = null,
    val lastSyncMillis: Long? = null
) {
    val hasGps: Boolean get() = homeLat != null && homeLng != null
    val isProActive: Boolean get() = premiumMode == "all_free" || unlockedProCode.isNotBlank()
}

class LoftPreferencesRepository(private val context: Context) {
    private object Keys {
        val LOFT_NAME = stringPreferencesKey("loft_name")
        val FANCIER_NAME = stringPreferencesKey("fancier_name")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
        val CLUB_NAME = stringPreferencesKey("club_name")
        val CITY_ADDRESS = stringPreferencesKey("city_address")
        val HOME_LAT = doublePreferencesKey("home_lat")
        val HOME_LNG = doublePreferencesKey("home_lng")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PREMIUM_MODE = stringPreferencesKey("premium_mode")
        val UNLOCKED_PRO_CODE = stringPreferencesKey("unlocked_pro_code")
        val REFERRAL_CODE = stringPreferencesKey("referral_code")
        val COMMISSION_PHP = doublePreferencesKey("commission_php")
        val IS_LOGGED_OUT = booleanPreferencesKey("is_logged_out")
        val LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    }

    val loftProfile: Flow<LoftProfile> = context.loftDataStore.data.map { prefs ->
        LoftProfile(
            loftName = prefs[Keys.LOFT_NAME] ?: "My Home Loft",
            fancierName = prefs[Keys.FANCIER_NAME] ?: "Francis Mangupit",
            username = prefs[Keys.USERNAME] ?: "ipigeon",
            email = prefs[Keys.EMAIL] ?: "francismangupit771@gmail.com",
            clubName = prefs[Keys.CLUB_NAME] ?: "",
            cityAddress = prefs[Keys.CITY_ADDRESS] ?: "",
            homeLat = prefs[Keys.HOME_LAT],
            homeLng = prefs[Keys.HOME_LNG],
            distanceUnit = runCatching {
                DistanceUnit.valueOf(prefs[Keys.DISTANCE_UNIT] ?: DistanceUnit.KM.name)
            }.getOrDefault(DistanceUnit.KM),
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name)
            }.getOrDefault(ThemeMode.LIGHT),
            premiumMode = prefs[Keys.PREMIUM_MODE] ?: PremiumConfig.PREMIUM_MODE,
            unlockedProCode = prefs[Keys.UNLOCKED_PRO_CODE] ?: "",
            referralCode = prefs[Keys.REFERRAL_CODE] ?: "TMP-LOFT01",
            commissionBalancePhp = prefs[Keys.COMMISSION_PHP] ?: 0.0,
            isLoggedOut = prefs[Keys.IS_LOGGED_OUT] ?: false,
            lastBackupMillis = prefs[Keys.LAST_BACKUP_MILLIS],
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS]
        )
    }

    suspend fun updateLoftProfile(
        loftName: String,
        fancierName: String,
        clubName: String,
        homeLat: Double?,
        homeLng: Double?,
        distanceUnit: DistanceUnit,
        themeMode: ThemeMode,
        username: String? = null,
        cityAddress: String? = null,
        email: String? = null
    ) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.LOFT_NAME] = loftName.trim().ifBlank { "My Home Loft" }
            prefs[Keys.FANCIER_NAME] = fancierName.trim()
            prefs[Keys.CLUB_NAME] = clubName.trim()
            if (username != null) {
                prefs[Keys.USERNAME] = username.trim().removePrefix("tmp@").ifBlank { "ipigeon" }
            }
            if (cityAddress != null) prefs[Keys.CITY_ADDRESS] = cityAddress.trim()
            if (email != null) prefs[Keys.EMAIL] = email.trim()
            if (homeLat != null) prefs[Keys.HOME_LAT] = homeLat else prefs.remove(Keys.HOME_LAT)
            if (homeLng != null) prefs[Keys.HOME_LNG] = homeLng else prefs.remove(Keys.HOME_LNG)
            prefs[Keys.DISTANCE_UNIT] = distanceUnit.name
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun setPremiumMode(mode: String) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.PREMIUM_MODE] = if (mode == "code") "code" else "all_free"
        }
    }

    suspend fun setUnlockedProCode(code: String) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.UNLOCKED_PRO_CODE] = code
        }
    }

    suspend fun addReferralCommission(amountPhp: Double) {
        context.loftDataStore.edit { prefs ->
            val current = prefs[Keys.COMMISSION_PHP] ?: 0.0
            prefs[Keys.COMMISSION_PHP] = current + amountPhp
        }
    }

    suspend fun setLoggedOut(loggedOut: Boolean) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_OUT] = loggedOut
        }
    }

    suspend fun recordBackupTimestamp(millis: Long = System.currentTimeMillis()) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.LAST_BACKUP_MILLIS] = millis
        }
    }

    suspend fun recordSyncTimestamp(millis: Long = System.currentTimeMillis()) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_MILLIS] = millis
        }
    }
}
