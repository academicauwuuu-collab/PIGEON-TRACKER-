package com.example.data.repository

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import com.example.data.local.IPigeonDatabase
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.BugReportEntity
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.CalendarEventType
import com.example.data.local.entity.FancierAccountEntity
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.FriendStatus
import com.example.data.local.entity.FriendlyRaceEntity
import com.example.data.local.entity.HealthCategory
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.LoftDuelEntity
import com.example.data.local.entity.MarketplaceListingEntity
import com.example.data.local.entity.MarketplaceMessageEntity
import com.example.data.local.entity.MatchStatus
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonNoteEntity
import com.example.data.local.entity.PigeonNoteType
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.PigeonStatus
import com.example.data.local.entity.PromoCodeEntity
import com.example.data.local.entity.RacingTeamEntity
import com.example.data.local.entity.SaleType
import com.example.data.local.entity.TrophyAwardEntity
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
    private val calendarDao = database.calendarDao()
    private val noteDao = database.pigeonNoteDao()
    private val teamDao = database.racingTeamDao()
    private val friendDao = database.friendDao()
    private val raceDao = database.friendlyRaceDao()
    private val duelDao = database.loftDuelDao()
    private val marketDao = database.marketplaceDao()
    private val awardDao = database.trophyAwardDao()
    private val accountAdminDao = database.accountAndAdminDao()

    val allPigeons: Flow<List<PigeonEntity>> = pigeonDao.observeAllPigeons()
    val allFlights: Flow<List<FlightRecordEntity>> = flightDao.observeAllFlights()
    val allBreedingPairs: Flow<List<BreedingPairEntity>> = breedingDao.observeAllPairs()
    val allHealthLogs: Flow<List<HealthLogEntity>> = healthDao.observeAllHealthLogs()
    val allCalendarEvents: Flow<List<CalendarEventEntity>> = calendarDao.observeAll()
    val allNotes: Flow<List<PigeonNoteEntity>> = noteDao.observeAll()
    val allTeams: Flow<List<RacingTeamEntity>> = teamDao.observeAll()
    val allFriends: Flow<List<FriendEntity>> = friendDao.observeAll()
    val allFriendlyRaces: Flow<List<FriendlyRaceEntity>> = raceDao.observeAll()
    val allLoftDuels: Flow<List<LoftDuelEntity>> = duelDao.observeAll()
    val allMarketListings: Flow<List<MarketplaceListingEntity>> = marketDao.observeAllListings()
    val allMarketMessages: Flow<List<MarketplaceMessageEntity>> = marketDao.observeAllMessages()
    val allAwards: Flow<List<TrophyAwardEntity>> = awardDao.observeAll()
    val allAccounts: Flow<List<FancierAccountEntity>> = accountAdminDao.observeAccounts()
    val allPromoCodes: Flow<List<PromoCodeEntity>> = accountAdminDao.observePromoCodes()
    val allBugReports: Flow<List<BugReportEntity>> = accountAdminDao.observeBugReports()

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
        pigeon.photoPath?.let { path -> runCatching { File(path).delete() } }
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

    suspend fun deleteFlightById(flightId: Long) = flightDao.deleteFlightById(flightId)

    suspend fun saveBreedingPair(pair: BreedingPairEntity): Long {
        return if (pair.id == 0L) breedingDao.insertPair(pair) else {
            breedingDao.updatePair(pair)
            pair.id
        }
    }

    suspend fun deleteBreedingPairById(pairId: Long) = breedingDao.deletePairById(pairId)

    suspend fun saveHealthLog(log: HealthLogEntity): Long {
        return if (log.id == 0L) healthDao.insertHealthLog(log) else {
            healthDao.updateHealthLog(log)
            log.id
        }
    }

    suspend fun deleteHealthLogById(logId: Long) = healthDao.deleteHealthLogById(logId)

    // Calendar Events
    suspend fun saveCalendarEvent(event: CalendarEventEntity): Long {
        return if (event.id == 0L) calendarDao.insert(event) else {
            calendarDao.update(event)
            event.id
        }
    }

    suspend fun deleteCalendarEventById(id: Long) = calendarDao.deleteById(id)

    // Notes
    suspend fun saveNote(note: PigeonNoteEntity): Long {
        return if (note.id == 0L) noteDao.insert(note) else {
            noteDao.update(note)
            note.id
        }
    }

    suspend fun deleteNoteById(id: Long) = noteDao.deleteById(id)

    // Racing Teams
    suspend fun saveTeam(team: RacingTeamEntity): Long {
        return if (team.id == 0L) teamDao.insert(team) else {
            teamDao.update(team)
            team.id
        }
    }

    suspend fun deleteTeamById(id: Long) = teamDao.deleteById(id)

    // Friends
    suspend fun saveFriend(friend: FriendEntity): Long {
        return if (friend.id == 0L) friendDao.insert(friend) else {
            friendDao.update(friend)
            friend.id
        }
    }

    suspend fun deleteFriendById(id: Long) = friendDao.deleteById(id)

    // Friendly Races
    suspend fun saveFriendlyRace(race: FriendlyRaceEntity): Long {
        return if (race.id == 0L) raceDao.insert(race) else {
            raceDao.update(race)
            race.id
        }
    }

    suspend fun findFriendlyRaceByCode(code: String): FriendlyRaceEntity? = raceDao.findByCode(code.trim())

    suspend fun deleteFriendlyRaceById(id: Long) = raceDao.deleteById(id)

    // Loft Duels
    suspend fun saveLoftDuel(duel: LoftDuelEntity): Long {
        return if (duel.id == 0L) duelDao.insert(duel) else {
            duelDao.update(duel)
            duel.id
        }
    }

    suspend fun deleteLoftDuelById(id: Long) = duelDao.deleteById(id)

    // Marketplace
    suspend fun saveMarketplaceListing(listing: MarketplaceListingEntity): Long {
        return if (listing.id == 0L) marketDao.insertListing(listing) else {
            marketDao.updateListing(listing)
            listing.id
        }
    }

    suspend fun deleteMarketplaceListingById(id: Long) = marketDao.deleteListingById(id)

    suspend fun saveMarketplaceMessage(message: MarketplaceMessageEntity): Long =
        marketDao.insertMessage(message)

    // Trophy Awards
    suspend fun saveAward(award: TrophyAwardEntity): Long = awardDao.insert(award)
    suspend fun deleteAwardById(id: Long) = awardDao.deleteById(id)

    // Fancier Accounts & Owner Admin
    suspend fun saveAndActivateAccount(account: FancierAccountEntity): Long {
        accountAdminDao.clearActiveAccount()
        val id = accountAdminDao.insertAccount(account.copy(isActive = true))
        accountAdminDao.setActiveAccount(id)
        return id
    }

    suspend fun switchActiveAccount(id: Long) {
        accountAdminDao.clearActiveAccount()
        accountAdminDao.setActiveAccount(id)
    }

    suspend fun generatePromoCode(code: String): Long =
        accountAdminDao.insertPromoCode(PromoCodeEntity(code = code.trim().uppercase()))

    suspend fun revokePromoCode(promo: PromoCodeEntity) =
        accountAdminDao.updatePromoCode(promo.copy(isRevoked = !promo.isRevoked))

    suspend fun redeemPromoCode(code: String, redeemedBy: String): Boolean {
        val found = accountAdminDao.findValidPromoCode(code.trim()) ?: return false
        accountAdminDao.updatePromoCode(found.copy(redeemedBy = redeemedBy))
        return true
    }

    suspend fun submitBugReport(report: BugReportEntity): Long =
        accountAdminDao.insertBugReport(report)

    suspend fun persistPickedPhoto(uri: Uri, folder: String = "pigeon_photos"): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, folder).apply { mkdirs() }
                val dest = File(dir, "img_${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext null
                dest.absolutePath
            }.getOrNull()
        }

    fun createCameraTempUri(): Uri {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "cam_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val pigeons = pigeonDao.getAllPigeonsOnce()
        val flights = flightDao.getAllFlightsOnce()
        val pairs = breedingDao.getAllPairsOnce()
        val healthLogs = healthDao.getAllHealthLogsOnce()
        val events = calendarDao.getAllOnce()
        val notes = noteDao.getAllOnce()
        val teams = teamDao.getAllOnce()
        val friends = friendDao.getAllOnce()
        val races = raceDao.getAllOnce()
        val duels = duelDao.getAllOnce()
        val listings = marketDao.getAllListingsOnce()

        val root = JSONObject().apply {
            put("app", "Wing Stats")
            put("founder", "Francis Campomanes")
            put("schemaVersion", 2)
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
                        put("achievements", p.achievements)
                        put("hatchDateMillis", p.hatchDateMillis ?: JSONObject.NULL)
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
                        put("sireRing", b.sireRing)
                        put("damRing", b.damRing)
                        put("pairedDateMillis", b.pairedDateMillis)
                        put("offspringRings", b.offspringRings)
                        put("status", b.status.name)
                        put("notes", b.notes)
                    })
                }
            })

            put("healthLogs", JSONArray().apply {
                healthLogs.forEach { h ->
                    put(JSONObject().apply {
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

            put("calendarEvents", JSONArray().apply {
                events.forEach { e ->
                    put(JSONObject().apply {
                        put("title", e.title)
                        put("dateMillis", e.dateMillis)
                        put("timeLabel", e.timeLabel)
                        put("type", e.type.name)
                        put("notes", e.notes)
                        put("reminderEnabled", e.reminderEnabled)
                    })
                }
            })

            put("notes", JSONArray().apply {
                notes.forEach { n ->
                    put(JSONObject().apply {
                        put("title", n.title)
                        put("content", n.content)
                        put("tags", n.tags)
                        put("pigeonRing", n.pigeonRing)
                        put("noteType", n.noteType.name)
                        put("dateMillis", n.dateMillis)
                    })
                }
            })

            put("teams", JSONArray().apply {
                teams.forEach { t ->
                    put(JSONObject().apply {
                        put("name", t.name)
                        put("routeOrCategory", t.routeOrCategory)
                        put("pigeonIdsCsv", t.pigeonIdsCsv)
                        put("notes", t.notes)
                    })
                }
            })

            put("friends", JSONArray().apply {
                friends.forEach { fr ->
                    put(JSONObject().apply {
                        put("name", fr.name)
                        put("username", fr.username)
                        put("loftName", fr.loftName)
                        put("city", fr.city)
                        put("status", fr.status.name)
                    })
                }
            })

            put("friendlyRaces", JSONArray().apply {
                races.forEach { r ->
                    put(JSONObject().apply {
                        put("title", r.title)
                        put("joinCode", r.joinCode)
                        put("dateMillis", r.dateMillis)
                        put("pigeonsPerFancier", r.pigeonsPerFancier)
                        put("releasePoint", r.releasePoint)
                        put("distanceKm", r.distanceKm)
                        put("rules", r.rules)
                        put("status", r.status.name)
                    })
                }
            })

            put("loftDuels", JSONArray().apply {
                duels.forEach { d ->
                    put(JSONObject().apply {
                        put("title", d.title)
                        put("opponentName", d.opponentName)
                        put("opponentLoft", d.opponentLoft)
                        put("myPigeonRing", d.myPigeonRing)
                        put("duelDateMillis", d.duelDateMillis)
                        put("status", d.status.name)
                        put("winner", d.winner)
                    })
                }
            })

            put("marketplaceListings", JSONArray().apply {
                listings.forEach { m ->
                    put(JSONObject().apply {
                        put("ringNumber", m.ringNumber)
                        put("birdName", m.birdName)
                        put("saleType", m.saleType.name)
                        put("pricePhp", m.pricePhp)
                        put("city", m.city)
                        put("isSold", m.isSold)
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
            val rel = sdf.format(Date(f.releaseTimeMillis))
            val arr = f.arrivalTimeMillis?.let { sdf.format(Date(it)) } ?: "IN_FLIGHT"
            val vel = f.velocityMetersPerMin?.let { String.format(Locale.US, "%.2f", it) } ?: ""
            val spd = f.speedKmPerHour?.let { String.format(Locale.US, "%.2f", it) } ?: ""
            sb.appendLine(
                listOf(
                    csvEscape(bird?.ringNumber ?: ""),
                    csvEscape(bird?.name ?: ""),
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
        val eventsArr = root.optJSONArray("calendarEvents") ?: JSONArray()
        val notesArr = root.optJSONArray("notes") ?: JSONArray()
        val teamsArr = root.optJSONArray("teams") ?: JSONArray()
        val friendsArr = root.optJSONArray("friends") ?: JSONArray()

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
                    achievements = o.optString("achievements", ""),
                    hatchDateMillis = if (o.isNull("hatchDateMillis")) null else o.optLong("hatchDateMillis"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
                val newId = if (existing == null) pigeonDao.insertPigeon(entity) else {
                    pigeonDao.updatePigeon(entity)
                    existing.id
                }
                if (oldId > 0L) oldIdToNewId[oldId] = newId
                pigeonsCount++
            }

            for (i in 0 until flightsArr.length()) {
                val o = flightsArr.getJSONObject(i)
                val mappedPid = oldIdToNewId[o.optLong("pigeonId", 0L)] ?: continue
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
                breedingDao.insertPair(
                    BreedingPairEntity(
                        pairCode = o.optString("pairCode", "PAIR-${i + 1}"),
                        sireRing = o.optString("sireRing", ""),
                        damRing = o.optString("damRing", ""),
                        pairedDateMillis = o.optLong("pairedDateMillis", System.currentTimeMillis()),
                        offspringRings = o.optString("offspringRings", ""),
                        status = runCatching { BreedingStatus.valueOf(o.optString("status")) }.getOrDefault(BreedingStatus.ACTIVE),
                        notes = o.optString("notes", "")
                    )
                )
                pairsCount++
            }

            for (i in 0 until healthArr.length()) {
                val o = healthArr.getJSONObject(i)
                healthDao.insertHealthLog(
                    HealthLogEntity(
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

            for (i in 0 until eventsArr.length()) {
                val o = eventsArr.getJSONObject(i)
                calendarDao.insert(
                    CalendarEventEntity(
                        title = o.optString("title", "Event"),
                        dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                        timeLabel = o.optString("timeLabel", "06:00 AM"),
                        type = runCatching { CalendarEventType.valueOf(o.optString("type")) }.getOrDefault(CalendarEventType.OTHER),
                        notes = o.optString("notes", ""),
                        reminderEnabled = o.optBoolean("reminderEnabled", true)
                    )
                )
            }

            for (i in 0 until notesArr.length()) {
                val o = notesArr.getJSONObject(i)
                noteDao.insert(
                    PigeonNoteEntity(
                        title = o.optString("title", "Note"),
                        content = o.optString("content", ""),
                        tags = o.optString("tags", ""),
                        pigeonRing = o.optString("pigeonRing", ""),
                        noteType = runCatching { PigeonNoteType.valueOf(o.optString("noteType")) }.getOrDefault(PigeonNoteType.PEDIGREE_OBS),
                        dateMillis = o.optLong("dateMillis", System.currentTimeMillis())
                    )
                )
            }

            for (i in 0 until teamsArr.length()) {
                val o = teamsArr.getJSONObject(i)
                teamDao.insert(
                    RacingTeamEntity(
                        name = o.optString("name", "Team"),
                        routeOrCategory = o.optString("routeOrCategory", "North Route"),
                        pigeonIdsCsv = o.optString("pigeonIdsCsv", ""),
                        notes = o.optString("notes", "")
                    )
                )
            }

            for (i in 0 until friendsArr.length()) {
                val o = friendsArr.getJSONObject(i)
                friendDao.insert(
                    FriendEntity(
                        name = o.optString("name", "Fancier"),
                        username = o.optString("username", "tmp@fancier"),
                        loftName = o.optString("loftName", "Loft"),
                        city = o.optString("city", ""),
                        status = runCatching { FriendStatus.valueOf(o.optString("status")) }.getOrDefault(FriendStatus.FRIEND)
                    )
                )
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
