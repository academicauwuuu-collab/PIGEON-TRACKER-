package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class PigeonSex(val label: String, val symbol: String) {
    COCK("Cock", "♂"),
    HEN("Hen", "♀"),
    UNKNOWN("Unsexed", "?")
}

enum class PigeonStatus(val label: String) {
    RACING("Active / Racing"),
    BREEDING("Breeding"),
    YOUNG_BIRD("Young Bird"),
    SOLD("Sold"),
    DECEASED("Deceased"),
    LOST("Lost"),
    RETIRED("Retired")
}

enum class FlightType(val label: String) {
    TRAINING("Training Toss"),
    RACE("Club Race"),
    FREE_FLY("Loft Exercise")
}

enum class BreedingStatus(val label: String) {
    ACTIVE("Paired"),
    INCUBATING("Incubating"),
    REARING("Rearing Squabs"),
    COMPLETED("Completed")
}

enum class HealthCategory(val label: String) {
    VACCINE("Vaccine"),
    DEWORM("Deworming"),
    CANKER("Canker / Cocci"),
    VITAMINS("Vitamins"),
    CHECKUP("Checkup"),
    INJURY("Injury / Care")
}

@Entity(
    tableName = "pigeons",
    indices = [Index(value = ["ringNumber"], unique = false)]
)
data class PigeonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ringNumber: String,
    val name: String,
    val sex: PigeonSex = PigeonSex.UNKNOWN,
    val hatchYear: Int = 2026,
    val color: String = "Blue Bar",
    val strain: String = "",
    val eyeSign: String = "",
    val status: PigeonStatus = PigeonStatus.RACING,
    val loftSection: String = "Main Loft",
    val sireRing: String = "",
    val damRing: String = "",
    val photoPath: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val hatchDateMillis: Long? = null,
    val achievements: String = ""
)

@Entity(
    tableName = "flight_records",
    foreignKeys = [
        ForeignKey(
            entity = PigeonEntity::class,
            parentColumns = ["id"],
            childColumns = ["pigeonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["pigeonId"])]
)
data class FlightRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pigeonId: Long,
    val eventName: String,
    val flightType: FlightType = FlightType.TRAINING,
    val releasePointName: String,
    val releaseLat: Double? = null,
    val releaseLng: Double? = null,
    val distanceKm: Double,
    val releaseTimeMillis: Long,
    val arrivalTimeMillis: Long? = null,
    val weatherNotes: String = "",
    val rankOrPosition: String = "",
    val notes: String = ""
) {
    val isInFlight: Boolean get() = arrivalTimeMillis == null

    val durationMillis: Long?
        get() = arrivalTimeMillis?.let { (it - releaseTimeMillis).coerceAtLeast(1000L) }

    val velocityMetersPerMin: Double?
        get() {
            val durMs = durationMillis ?: return null
            if (distanceKm <= 0.0) return null
            val minutes = durMs / 60_000.0
            return (distanceKm * 1000.0) / minutes
        }

    val speedKmPerHour: Double?
        get() {
            val durMs = durationMillis ?: return null
            if (distanceKm <= 0.0) return null
            val hours = durMs / 3_600_000.0
            return distanceKm / hours
        }
}

@Entity(tableName = "breeding_pairs")
data class BreedingPairEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pairCode: String,
    val sireId: Long? = null,
    val sireRing: String,
    val damId: Long? = null,
    val damRing: String,
    val pairedDateMillis: Long = System.currentTimeMillis(),
    val firstEggDateMillis: Long? = null,
    val hatchDateMillis: Long? = null,
    val offspringRings: String = "",
    val status: BreedingStatus = BreedingStatus.ACTIVE,
    val notes: String = ""
)

@Entity(tableName = "health_logs")
data class HealthLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pigeonId: Long? = null,
    val pigeonRing: String = "ALL LOFT",
    val category: HealthCategory = HealthCategory.VACCINE,
    val title: String,
    val dateMillis: Long = System.currentTimeMillis(),
    val nextDueMillis: Long? = null,
    val dosage: String = "",
    val notes: String = ""
)

object TelemetryMath {
    private const val EARTH_RADIUS_KM = 6371.0088

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun kmToMiles(km: Double): Double = km * 0.621371

    fun milesToKm(miles: Double): Double = miles / 0.621371

    fun formatDuration(durationMillis: Long): String {
        val totalSeconds = (durationMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
}
