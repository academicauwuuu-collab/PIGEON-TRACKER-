package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.example.data.local.IPigeonDatabase
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.HealthCategory
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.PigeonStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ImportSummary(
    val pigeonsImported: Int,
    val flightsImported: Int,
    val pairsImported: Int,
    val healthLogsImported: Int
)

class LoftRepository(
    private val context: Context,
    private val database: IPigeonDatabase
) {
    private val pigeonDao = database.pigeonDao()
    private val flightDao = database.flightDao()
    private val breedingDao = database.breedingDao()
    private val healthDao = database.healthDao()

    val allPigeons: Flow<List<PigeonEntity>> = pigeonDao.observeAllPigeons()
    val allFlights: Flow<List<FlightRecordEntity>> = flightDao.observeAllFlights()
    val allBreedingPairs: Flow<List<BreedingPairEntity>> = breedingDao.observeAllPairs()
    val allHealthLogs: Flow<List<HealthLogEntity>> = healthDao.observeAllHealthLogs()

    fun observePigeon(id: Long): Flow<PigeonEntity?> = pigeonDao.observePigeonById(id)
    fun observeFlightsForPigeon(pigeonId: Long): Flow<List<FlightRecordEntity>> =
        flightDao.observeFlightsForPigeon(pigeonId)
    fun observeHealthLogsForPigeon(pigeonId: Long): Flow<List<HealthLogEntity>> =
        healthDao.observeHealthLogsForPigeon(pigeonId)

    suspend fun savePigeon(pigeon: PigeonEntity): Long {
        return if (pigeon.id == 0L) {
            pigeonDao.insertPigeon(pigeon)
        } else {
            pigeonDao.updatePigeon(pigeon)
            pigeon.id
        }
    }

    suspend fun deletePigeon(pigeon: PigeonEntity) {
        pigeon.photoPath?.let { path ->
            runCatching { File(path).delete() }
        }
        pigeonDao.deletePigeon(pigeon)
    }

    suspend fun releaseBirds(
        pigeonIds: List<Long>,
        eventName: String,
        flightType: FlightType,
        releasePointName: String,
        releaseLat: Double?,
        releaseLng: Double?,
        distanceKm: Double,
        releaseTimeMillis: Long,
        arrivalTimeMillis: Long?,
        weatherNotes: String,
        rankOrPosition: String,
        notes: String
    ) {
        val records = pigeonIds.map { pid ->
            FlightRecordEntity(
                pigeonId = pid,
                eventName = eventName.trim(),
                flightType = flightType,
                releasePointName = releasePointName.trim(),
                releaseLat = releaseLat,
                releaseLng = releaseLng,
                distanceKm = distanceKm,
                releaseTimeMillis = releaseTimeMillis,
                arrivalTimeMillis = arrivalTimeMillis,
                weatherNotes = weatherNotes.trim(),
                rankOrPosition = rankOrPosition.trim(),
                notes = notes.trim()
            )
        }
        flightDao.insertFlights(records)
    }

    suspend fun clockArrival(flightId: Long, arrivalMillis: Long = System.currentTimeMillis()) {
        flightDao.clockArrival(flightId, arrivalMillis)
    }

    suspend fun updateFlight(flight: FlightRecordEntity) {
        flightDao.updateFlight(flight)
    }

    suspend fun deleteFlightById(flightId: Long) {
        flightDao.deleteFlightById(flightId)
    }

    suspend fun saveBreedingPair(pair: BreedingPairEntity): Long {
        return if (pair.id == 0L) {
            breedingDao.insertPair(pair)
        } else {
            breedingDao.updatePair(pair)
            pair.id
        }
    }

    suspend fun deleteBreedingPairById(pairId: Long) {
        breedingDao.deletePairById(pairId)
    }

    suspend fun saveHealthLog(log: HealthLogEntity): Long {
        return if (log.id == 0L) {
            healthDao.insertHealthLog(log)
        } else {
            healthDao.updateHealthLog(log)
            log.id
        }
    }

    suspend fun deleteHealthLogById(logId: Long) {
        healthDao.deleteHealthLogById(logId)
    }

    /**
     * Copies a picked Photo Picker image into app-private storage so it always loads offline.
     */
    suspend fun persistPickedPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "pigeon_photos").apply { mkdirs() }
            val dest = File(dir, "bird_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            dest.absolutePath
        }.getOrNull()
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val pigeons = pigeonDao.getAllPigeonsOnce()
        val flights = flightDao.getAllFlightsOnce()
        val pairs = breedingDao.getAllPairsOnce()
        val healthLogs = healthDao.getAllHealthLogsOnce()

        val root = JSONObject().apply {
            put("app", "iPigeon Data")
            put("schemaVersion", 1)
            put("exportedAtMillis", System.currentTimeMillis())

            put("pigeons", JSONArray().apply {
                pigeons.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("ringNumber", p.ringNumber)
                        put("name", p.name)
                        put("sex", p.sex.name)
                        put("hatchYear", p.hatchYear)
                        put("color", p.color)
                        put("strain", p.strain)
                        put("eyeSign", p.eyeSign)
                        put("status", p.status.name)
                        put("loftSection", p.loftSection)
                        put("sireRing", p.sireRing)
                        put("damRing", p.damRing)
                        put("notes", p.notes)
                        put("createdAt", p.createdAt)
                    })
                }
            })

            put("flights", JSONArray().apply {
                flights.forEach { f ->
                    put(JSONObject().apply {
                        put("pigeonId", f.pigeonId)
                        put("eventName", f.eventName)
                        put("flightType", f.flightType.name)
                        put("releasePointName", f.releasePointName)
                        put("releaseLat", f.releaseLat ?: JSONObject.NULL)
                        put("releaseLng", f.releaseLng ?: JSONObject.NULL)
                        put("distanceKm", f.distanceKm)
                        put("releaseTimeMillis", f.releaseTimeMillis)
                        put("arrivalTimeMillis", f.arrivalTimeMillis ?: JSONObject.NULL)
                        put("weatherNotes", f.weatherNotes)
                        put("rankOrPosition", f.rankOrPosition)
                        put("notes", f.notes)
                    })
                }
            })

            put("breedingPairs", JSONArray().apply {
                pairs.forEach { b ->
                    put(JSONObject().apply {
                        put("pairCode", b.pairCode)
                        put("sireId", b.sireId ?: JSONObject.NULL)
                        put("sireRing", b.sireRing)
                        put("damId", b.damId ?: JSONObject.NULL)
                        put("damRing", b.damRing)
                        put("pairedDateMillis", b.pairedDateMillis)
                        put("firstEggDateMillis", b.firstEggDateMillis ?: JSONObject.NULL)
                        put("hatchDateMillis", b.hatchDateMillis ?: JSONObject.NULL)
                        put("offspringRings", b.offspringRings)
                        put("status", b.status.name)
                        put("notes", b.notes)
                    })
                }
            })

            put("healthLogs", JSONArray().apply {
                healthLogs.forEach { h ->
                    put(JSONObject().apply {
                        put("pigeonId", h.pigeonId ?: JSONObject.NULL)
                        put("pigeonRing", h.pigeonRing)
                        put("category", h.category.name)
                        put("title", h.title)
                        put("dateMillis", h.dateMillis)
                        put("nextDueMillis", h.nextDueMillis ?: JSONObject.NULL)
                        put("dosage", h.dosage)
                        put("notes", h.notes)
                    })
                }
            })
        }
        root.toString(2)
    }

    suspend fun exportFlightsCsv(): String = withContext(Dispatchers.IO) {
        val pigeonsById = pigeonDao.getAllPigeonsOnce().associateBy { it.id }
        val flights = flightDao.getAllFlightsOnce()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("RingNumber,BirdName,EventName,Type,ReleasePoint,DistanceKm,ReleaseTime,ArrivalTime,Velocity_m_min,Speed_km_h,Rank,Weather,Notes")
        flights.forEach { f ->
            val bird = pigeonsById[f.pigeonId]
            val ring = csvEscape(bird?.ringNumber ?: "")
            val name = csvEscape(bird?.name ?: "")
            val rel = sdf.format(Date(f.releaseTimeMillis))
            val arr = f.arrivalTimeMillis?.let { sdf.format(Date(it)) } ?: "IN_FLIGHT"
            val vel = f.velocityMetersPerMin?.let { String.format(Locale.US, "%.2f", it) } ?: ""
            val spd = f.speedKmPerHour?.let { String.format(Locale.US, "%.2f", it) } ?: ""
            sb.appendLine(
                listOf(
                    ring,
                    name,
                    csvEscape(f.eventName),
                    f.flightType.name,
                    csvEscape(f.releasePointName),
                    String.format(Locale.US, "%.2f", f.distanceKm),
                    rel,
                    arr,
                    vel,
                    spd,
                    csvEscape(f.rankOrPosition),
                    csvEscape(f.weatherNotes),
                    csvEscape(f.notes)
                ).joinToString(",")
            )
        }
        sb.toString()
    }

    suspend fun importBackupJson(jsonText: String): ImportSummary = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonText)
        val pigeonsArr = root.optJSONArray("pigeons") ?: JSONArray()
        val flightsArr = root.optJSONArray("flights") ?: JSONArray()
        val pairsArr = root.optJSONArray("breedingPairs") ?: JSONArray()
        val healthArr = root.optJSONArray("healthLogs") ?: JSONArray()

        var pigeonsCount = 0
        var flightsCount = 0
        var pairsCount = 0
        var healthCount = 0

        database.withTransaction {
            val oldIdToNewId = mutableMapOf<Long, Long>()

            for (i in 0 until pigeonsArr.length()) {
                val o = pigeonsArr.getJSONObject(i)
                val oldId = o.optLong("id", 0L)
                val ring = o.getString("ringNumber").trim()
                val existing = pigeonDao.findByRingNumber(ring)
                val entity = PigeonEntity(
                    id = existing?.id ?: 0L,
                    ringNumber = ring,
                    name = o.optString("name", ""),
                    sex = runCatching { PigeonSex.valueOf(o.optString("sex")) }.getOrDefault(PigeonSex.UNKNOWN),
                    hatchYear = o.optInt("hatchYear", 2026),
                    color = o.optString("color", "Blue Bar"),
                    strain = o.optString("strain", ""),
                    eyeSign = o.optString("eyeSign", ""),
                    status = runCatching { PigeonStatus.valueOf(o.optString("status")) }.getOrDefault(PigeonStatus.RACING),
                    loftSection = o.optString("loftSection", "Main Loft"),
                    sireRing = o.optString("sireRing", ""),
                    damRing = o.optString("damRing", ""),
                    photoPath = existing?.photoPath,
                    notes = o.optString("notes", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
                val newId = if (existing == null) {
                    pigeonDao.insertPigeon(entity)
                } else {
                    pigeonDao.updatePigeon(entity)
                    existing.id
                }
                if (oldId > 0L) oldIdToNewId[oldId] = newId
                pigeonsCount++
            }

            for (i in 0 until flightsArr.length()) {
                val o = flightsArr.getJSONObject(i)
                val oldPid = o.optLong("pigeonId", 0L)
                val mappedPid = oldIdToNewId[oldPid] ?: continue
                flightDao.insertFlight(
                    FlightRecordEntity(
                        pigeonId = mappedPid,
                        eventName = o.optString("eventName", "Imported Flight"),
                        flightType = runCatching { FlightType.valueOf(o.optString("flightType")) }.getOrDefault(FlightType.TRAINING),
                        releasePointName = o.optString("releasePointName", ""),
                        releaseLat = if (o.isNull("releaseLat")) null else o.optDouble("releaseLat"),
                        releaseLng = if (o.isNull("releaseLng")) null else o.optDouble("releaseLng"),
                        distanceKm = o.optDouble("distanceKm", 0.0),
                        releaseTimeMillis = o.optLong("releaseTimeMillis", System.currentTimeMillis()),
                        arrivalTimeMillis = if (o.isNull("arrivalTimeMillis")) null else o.optLong("arrivalTimeMillis"),
                        weatherNotes = o.optString("weatherNotes", ""),
                        rankOrPosition = o.optString("rankOrPosition", ""),
                        notes = o.optString("notes", "")
                    )
                )
                flightsCount++
            }

            for (i in 0 until pairsArr.length()) {
                val o = pairsArr.getJSONObject(i)
                val sireOld = if (o.isNull("sireId")) null else o.optLong("sireId")
                val damOld = if (o.isNull("damId")) null else o.optLong("damId")
                breedingDao.insertPair(
                    BreedingPairEntity(
                        pairCode = o.optString("pairCode", "PAIR-${i + 1}"),
                        sireId = sireOld?.let { oldIdToNewId[it] },
                        sireRing = o.optString("sireRing", ""),
                        damId = damOld?.let { oldIdToNewId[it] },
                        damRing = o.optString("damRing", ""),
                        pairedDateMillis = o.optLong("pairedDateMillis", System.currentTimeMillis()),
                        firstEggDateMillis = if (o.isNull("firstEggDateMillis")) null else o.optLong("firstEggDateMillis"),
                        hatchDateMillis = if (o.isNull("hatchDateMillis")) null else o.optLong("hatchDateMillis"),
                        offspringRings = o.optString("offspringRings", ""),
                        status = runCatching { BreedingStatus.valueOf(o.optString("status")) }.getOrDefault(BreedingStatus.ACTIVE),
                        notes = o.optString("notes", "")
                    )
                )
                pairsCount++
            }

            for (i in 0 until healthArr.length()) {
                val o = healthArr.getJSONObject(i)
                val oldPid = if (o.isNull("pigeonId")) null else o.optLong("pigeonId")
                healthDao.insertHealthLog(
                    HealthLogEntity(
                        pigeonId = oldPid?.let { oldIdToNewId[it] },
                        pigeonRing = o.optString("pigeonRing", "ALL LOFT"),
                        category = runCatching { HealthCategory.valueOf(o.optString("category")) }.getOrDefault(HealthCategory.CHECKUP),
                        title = o.optString("title", "Care Log"),
                        dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                        nextDueMillis = if (o.isNull("nextDueMillis")) null else o.optLong("nextDueMillis"),
                        dosage = o.optString("dosage", ""),
                        notes = o.optString("notes", "")
                    )
                )
                healthCount++
            }
        }

        ImportSummary(
            pigeonsImported = pigeonsCount,
            flightsImported = flightsCount,
            pairsImported = pairsCount,
            healthLogsImported = healthCount
        )
    }

    private fun csvEscape(value: String): String {
        val cleaned = value.replace("\"", "\"\"").replace("\n", " ")
        return "\"$cleaned\""
    }
}
