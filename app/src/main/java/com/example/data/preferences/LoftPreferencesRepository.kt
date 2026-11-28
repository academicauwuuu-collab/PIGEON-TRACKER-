package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.loftDataStore: DataStore<Preferences> by preferencesDataStore(name = "ipigeon_loft_prefs")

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
    val fancierName: String = "",
    val clubName: String = "",
    val homeLat: Double? = null,
    val homeLng: Double? = null,
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
    val themeMode: ThemeMode = ThemeMode.LIGHT
)

class LoftPreferencesRepository(private val context: Context) {
    private object Keys {
        val LOFT_NAME = stringPreferencesKey("loft_name")
        val FANCIER_NAME = stringPreferencesKey("fancier_name")
        val CLUB_NAME = stringPreferencesKey("club_name")
        val HOME_LAT = doublePreferencesKey("home_lat")
        val HOME_LNG = doublePreferencesKey("home_lng")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val loftProfile: Flow<LoftProfile> = context.loftDataStore.data.map { prefs ->
        LoftProfile(
            loftName = prefs[Keys.LOFT_NAME] ?: "My Home Loft",
            fancierName = prefs[Keys.FANCIER_NAME] ?: "",
            clubName = prefs[Keys.CLUB_NAME] ?: "",
            homeLat = prefs[Keys.HOME_LAT],
            homeLng = prefs[Keys.HOME_LNG],
            distanceUnit = runCatching {
                DistanceUnit.valueOf(prefs[Keys.DISTANCE_UNIT] ?: DistanceUnit.KM.name)
            }.getOrDefault(DistanceUnit.KM),
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name)
            }.getOrDefault(ThemeMode.LIGHT)
        )
    }

    suspend fun updateLoftProfile(
        loftName: String,
        fancierName: String,
        clubName: String,
        homeLat: Double?,
        homeLng: Double?,
        distanceUnit: DistanceUnit,
        themeMode: ThemeMode
    ) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.LOFT_NAME] = loftName.ifBlank { "My Home Loft" }
            prefs[Keys.FANCIER_NAME] = fancierName
            prefs[Keys.CLUB_NAME] = clubName
            if (homeLat != null) prefs[Keys.HOME_LAT] = homeLat else prefs.remove(Keys.HOME_LAT)
            if (homeLng != null) prefs[Keys.HOME_LNG] = homeLng else prefs.remove(Keys.HOME_LNG)
            prefs[Keys.DISTANCE_UNIT] = distanceUnit.name
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.loftDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }
}
