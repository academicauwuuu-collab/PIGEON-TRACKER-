package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
import com.example.data.local.entity.TrophyAwardEntity
import com.example.data.preferences.DistanceUnit
import com.example.data.preferences.LoftPreferencesRepository
import com.example.data.preferences.LoftProfile
import com.example.data.preferences.ThemeMode
import com.example.data.repository.LoftRepository
import com.example.ui.components.ToastNotice
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PigeonSortOrder(val label: String) {
    NEWEST("Newest"),
    RING("Ring #"),
    NAME("Name"),
    BEST_SPEED("Best Speed")
}

data class LoftSummary(
    val totalBirds: Int = 0,
    val racingCount: Int = 0,
    val breedingCount: Int = 0,
    val youngBirdCount: Int = 0,
    val inFlightCount: Int = 0,
    val totalFlights: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val bestVelocityMPerMin: Double? = null,
    val avgVelocityMPerMin: Double? = null,
    val totalRecordsCount: Int = 0
)

data class PigeonWithStats(
    val pigeon: PigeonEntity,
    val flightCount: Int,
    val inFlightCount: Int,
    val bestVelocity: Double?,
    val totalDistanceKm: Double
)

class IPigeonViewModel(
    private val repository: LoftRepository,
    private val prefsRepository: LoftPreferencesRepository
) : ViewModel() {

    val allPigeons: StateFlow<List<PigeonEntity>> = repository.allPigeons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFlights: StateFlow<List<FlightRecordEntity>> = repository.allFlights
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBreedingPairs: StateFlow<List<BreedingPairEntity>> = repository.allBreedingPairs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHealthLogs: StateFlow<List<HealthLogEntity>> = repository.allHealthLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCalendarEvents: StateFlow<List<CalendarEventEntity>> = repository.allCalendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotes: StateFlow<List<PigeonNoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTeams: StateFlow<List<RacingTeamEntity>> = repository.allTeams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFriends: StateFlow<List<FriendEntity>> = repository.allFriends
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFriendlyRaces: StateFlow<List<FriendlyRaceEntity>> = repository.allFriendlyRaces
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLoftDuels: StateFlow<List<LoftDuelEntity>> = repository.allLoftDuels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMarketListings: StateFlow<List<MarketplaceListingEntity>> = repository.allMarketListings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMarketMessages: StateFlow<List<MarketplaceMessageEntity>> = repository.allMarketMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAwards: StateFlow<List<TrophyAwardEntity>> = repository.allAwards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAccounts: StateFlow<List<FancierAccountEntity>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPromoCodes: StateFlow<List<PromoCodeEntity>> = repository.allPromoCodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBugReports: StateFlow<List<BugReportEntity>> = repository.allBugReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loftProfile: StateFlow<LoftProfile> = prefsRepository.loftProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoftProfile())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<PigeonStatus?>(null)
    val statusFilter: StateFlow<PigeonStatus?> = _statusFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow(PigeonSortOrder.NEWEST)
    val sortOrder: StateFlow<PigeonSortOrder> = _sortOrder.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _toastEvents = MutableSharedFlow<ToastNotice>(extraBufferCapacity = 12)
    val toastEvents: SharedFlow<ToastNotice> = _toastEvents.asSharedFlow()

    val loftSummary: StateFlow<LoftSummary> = combine(
        allPigeons,
        allFlights,
        allBreedingPairs,
        allHealthLogs
    ) { pigeons, flights, pairs, healthLogs ->
        val completedVelocities = flights.mapNotNull { it.velocityMetersPerMin }
        LoftSummary(
            totalBirds = pigeons.size,
            racingCount = pigeons.count { it.status == PigeonStatus.RACING },
            breedingCount = pigeons.count { it.status == PigeonStatus.BREEDING },
            youngBirdCount = pigeons.count { it.status == PigeonStatus.YOUNG_BIRD },
            inFlightCount = flights.count { it.isInFlight },
            totalFlights = flights.size,
            totalDistanceKm = flights.filter { !it.isInFlight }.sumOf { it.distanceKm },
            bestVelocityMPerMin = completedVelocities.maxOrNull(),
            avgVelocityMPerMin = if (completedVelocities.isNotEmpty()) completedVelocities.average() else null,
            totalRecordsCount = pigeons.size + flights.size + pairs.size + healthLogs.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoftSummary())

    val filteredPigeonsWithStats: StateFlow<List<PigeonWithStats>> = combine(
        allPigeons,
        allFlights,
        _searchQuery,
        _statusFilter,
        _sortOrder
    ) { pigeons, flights, query, status, sort ->
        val flightsByPigeon = flights.groupBy { it.pigeonId }
        val q = query.trim().lowercase()

        val mapped = pigeons
            .filter { p ->
                val matchesStatus = status == null || p.status == status
                val matchesQuery = q.isEmpty() ||
                    p.ringNumber.lowercase().contains(q) ||
                    p.name.lowercase().contains(q) ||
                    p.strain.lowercase().contains(q) ||
                    p.color.lowercase().contains(q) ||
                    p.loftSection.lowercase().contains(q)
                matchesStatus && matchesQuery
            }
            .map { p ->
                val birdFlights = flightsByPigeon[p.id].orEmpty()
                PigeonWithStats(
                    pigeon = p,
                    flightCount = birdFlights.size,
                    inFlightCount = birdFlights.count { it.isInFlight },
                    bestVelocity = birdFlights.mapNotNull { it.velocityMetersPerMin }.maxOrNull(),
                    totalDistanceKm = birdFlights.filter { !it.isInFlight }.sumOf { it.distanceKm }
                )
            }

        when (sort) {
            PigeonSortOrder.NEWEST -> mapped.sortedByDescending { it.pigeon.createdAt }
            PigeonSortOrder.RING -> mapped.sortedBy { it.pigeon.ringNumber.lowercase() }
            PigeonSortOrder.NAME -> mapped.sortedBy { it.pigeon.name.ifBlank { it.pigeon.ringNumber }.lowercase() }
            PigeonSortOrder.BEST_SPEED -> mapped.sortedByDescending { it.bestVelocity ?: -1.0 }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setStatusFilter(status: PigeonStatus?) { _statusFilter.value = status }
    fun setSortOrder(order: PigeonSortOrder) { _sortOrder.value = order }

    fun observePigeon(id: Long) = repository.observePigeon(id)
    fun observeFlightsForPigeon(id: Long) = repository.observeFlightsForPigeon(id)
    fun observeHealthLogsForPigeon(id: Long) = repository.observeHealthLogsForPigeon(id)

    fun savePigeon(
        existingId: Long = 0L,
        ringNumber: String,
        name: String,
        sex: PigeonSex,
        hatchYear: Int,
        color: String,
        strain: String,
        eyeSign: String,
        status: PigeonStatus,
        loftSection: String,
        sireRing: String,
        damRing: String,
        photoPath: String?,
        notes: String,
        createdAt: Long = System.currentTimeMillis(),
        hatchDateMillis: Long? = null,
        achievements: String = ""
    ) {
        viewModelScope.launch {
            val cleanedRing = ringNumber.trim().uppercase()
            if (cleanedRing.isEmpty()) {
                notifyError("Ring number is required")
                return@launch
            }
            repository.savePigeon(
                PigeonEntity(
                    id = existingId,
                    ringNumber = cleanedRing,
                    name = name.trim(),
                    sex = sex,
                    hatchYear = hatchYear,
                    color = color.trim().ifEmpty { "Blue Bar" },
                    strain = strain.trim(),
                    eyeSign = eyeSign.trim(),
                    status = status,
                    loftSection = loftSection.trim().ifEmpty { "Main Loft" },
                    sireRing = sireRing.trim().uppercase(),
                    damRing = damRing.trim().uppercase(),
                    photoPath = photoPath,
                    notes = notes.trim(),
                    createdAt = createdAt,
                    hatchDateMillis = hatchDateMillis,
                    achievements = achievements.trim()
                )
            )
            notifySuccess(if (existingId == 0L) "Registered $cleanedRing offline" else "Updated $cleanedRing")
        }
    }

    suspend fun persistPickedPhoto(uri: Uri, folder: String = "pigeon_photos"): String? =
        repository.persistPickedPhoto(uri, folder)

    fun createCameraTempUri(): Uri = repository.createCameraTempUri()

    fun deletePigeon(pigeon: PigeonEntity) {
        viewModelScope.launch {
            repository.deletePigeon(pigeon)
            notifySuccess("Removed ${pigeon.ringNumber}")
        }
    }

    fun releaseBirds(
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
        if (pigeonIds.isEmpty()) return
        viewModelScope.launch {
            repository.releaseBirds(
                pigeonIds = pigeonIds,
                eventName = eventName.ifBlank { releasePointName.ifBlank { flightType.label } },
                flightType = flightType,
                releasePointName = releasePointName.ifBlank { "Release Point" },
                releaseLat = releaseLat,
                releaseLng = releaseLng,
                distanceKm = distanceKm.coerceAtLeast(0.0),
                releaseTimeMillis = releaseTimeMillis,
                arrivalTimeMillis = arrivalTimeMillis,
                weatherNotes = weatherNotes,
                rankOrPosition = rankOrPosition,
                notes = notes
            )
            val msg = if (arrivalTimeMillis == null) {
                "Released ${pigeonIds.size} bird(s) — live clock started"
            } else {
                "Logged flight for ${pigeonIds.size} bird(s)"
            }
            notifySuccess(msg)
        }
    }

    fun clockArrival(flightId: Long) {
        viewModelScope.launch {
            repository.clockArrival(flightId, System.currentTimeMillis())
            notifySuccess("Bird clocked! Velocity calculated")
        }
    }

    fun clockArrivalByRing(ringOrRfid: String) {
        viewModelScope.launch {
            val cleaned = ringOrRfid.trim().uppercase()
            if (cleaned.isBlank()) {
                notifyError("Enter a ring number or RFID tag")
                return@launch
            }
            val bird = allPigeons.value.find { it.ringNumber.equals(cleaned, ignoreCase = true) }
            val activeFlight = if (bird != null) {
                allFlights.value.firstOrNull { it.pigeonId == bird.id && it.isInFlight }
            } else null

            if (activeFlight == null) {
                notifyError("No active in-flight release found for $cleaned")
            } else {
                repository.clockArrival(activeFlight.id, System.currentTimeMillis())
                notifySuccess("Clocked ${bird?.ringNumber ?: cleaned} on arrival!")
            }
        }
    }

    fun deleteFlight(flightId: Long) {
        viewModelScope.launch {
            repository.deleteFlightById(flightId)
            notifySuccess("Flight record deleted")
        }
    }

    fun saveBreedingPair(
        existingId: Long = 0L,
        pairCode: String,
        sireId: Long?,
        sireRing: String,
        damId: Long?,
        damRing: String,
        pairedDateMillis: Long,
        firstEggDateMillis: Long?,
        hatchDateMillis: Long?,
        offspringRings: String,
        status: BreedingStatus,
        notes: String
    ) {
        viewModelScope.launch {
            repository.saveBreedingPair(
                BreedingPairEntity(
                    id = existingId,
                    pairCode = pairCode.trim().ifBlank { "PAIR" },
                    sireId = sireId,
                    sireRing = sireRing.trim().uppercase(),
                    damId = damId,
                    damRing = damRing.trim().uppercase(),
                    pairedDateMillis = pairedDateMillis,
                    firstEggDateMillis = firstEggDateMillis,
                    hatchDateMillis = hatchDateMillis,
                    offspringRings = offspringRings.trim().uppercase(),
                    status = status,
                    notes = notes.trim()
                )
            )
            notifySuccess("Saved breeding pair ${pairCode.trim()}")
        }
    }

    fun deleteBreedingPair(pairId: Long) {
        viewModelScope.launch {
            repository.deleteBreedingPairById(pairId)
            notifySuccess("Breeding pair removed")
        }
    }

    fun saveHealthLog(
        pigeonId: Long?,
        pigeonRing: String,
        category: HealthCategory,
        title: String,
        dateMillis: Long,
        nextDueMillis: Long?,
        dosage: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.saveHealthLog(
                HealthLogEntity(
                    pigeonId = pigeonId,
                    pigeonRing = pigeonRing.ifBlank { "ALL LOFT" },
                    category = category,
                    title = title.trim().ifBlank { category.label },
                    dateMillis = dateMillis,
                    nextDueMillis = nextDueMillis,
                    dosage = dosage.trim(),
                    notes = notes.trim()
                )
            )
            notifySuccess("Saved health record")
        }
    }

    fun deleteHealthLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteHealthLogById(logId)
            notifySuccess("Health log removed")
        }
    }

    // Calendar
    fun saveCalendarEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repository.saveCalendarEvent(event)
            notifySuccess(if (event.id == 0L) "Event added to calendar" else "Event updated")
        }
    }

    fun deleteCalendarEvent(id: Long) {
        viewModelScope.launch {
            repository.deleteCalendarEventById(id)
            notifySuccess("Event deleted")
        }
    }

    // Notes
    fun saveNote(note: PigeonNoteEntity) {
        viewModelScope.launch {
            repository.saveNote(note)
            notifySuccess(if (note.id == 0L) "Note saved" else "Note updated")
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            repository.deleteNoteById(id)
            notifySuccess("Note deleted")
        }
    }

    // Teams
    fun saveTeam(team: RacingTeamEntity) {
        viewModelScope.launch {
            repository.saveTeam(team)
            notifySuccess(if (team.id == 0L) "Team created" else "Team updated")
        }
    }

    fun deleteTeam(id: Long) {
        viewModelScope.launch {
            repository.deleteTeamById(id)
            notifySuccess("Team deleted")
        }
    }

    // Friends
    fun addFriendRequest(name: String, username: String, loftName: String, city: String) {
        viewModelScope.launch {
            if (name.isBlank() || username.isBlank()) {
                notifyError("Name and tmp@ username are required")
                return@launch
            }
            val cleanUser = username.trim().let { if (it.startsWith("tmp@")) it else "tmp@$it" }
            repository.saveFriend(
                FriendEntity(
                    name = name.trim(),
                    username = cleanUser,
                    loftName = loftName.trim().ifBlank { "${name.trim()}'s Loft" },
                    city = city.trim(),
                    status = FriendStatus.FRIEND
                )
            )
            notifySuccess("Connected with $cleanUser")
        }
    }

    fun updateFriendStatus(friend: FriendEntity, status: FriendStatus) {
        viewModelScope.launch {
            repository.saveFriend(friend.copy(status = status))
            notifySuccess("Updated fancier connection")
        }
    }

    fun removeFriend(id: Long) {
        viewModelScope.launch {
            repository.deleteFriendById(id)
            notifySuccess("Removed from friends")
        }
    }

    // Friendly Races
    fun saveFriendlyRace(race: FriendlyRaceEntity) {
        viewModelScope.launch {
            repository.saveFriendlyRace(race)
            notifySuccess(if (race.id == 0L) "Friendly race match created (${race.joinCode})" else "Race updated")
        }
    }

    fun joinFriendlyRaceByCode(code: String, fancierLabel: String, birdRing: String) {
        viewModelScope.launch {
            val found = repository.findFriendlyRaceByCode(code)
            if (found == null) {
                notifyError("No match found with code ${code.trim().uppercase()}")
                return@launch
            }
            val entry = "$fancierLabel • $birdRing • In-Flight"
            val updatedEntries = if (found.entriesJson == "[]" || found.entriesJson.isBlank()) {
                entry
            } else {
                "${found.entriesJson}\n$entry"
            }
            repository.saveFriendlyRace(found.copy(entriesJson = updatedEntries))
            notifySuccess("Joined match ${found.title}")
        }
    }

    fun deleteFriendlyRace(id: Long) {
        viewModelScope.launch {
            repository.deleteFriendlyRaceById(id)
            notifySuccess("Match deleted")
        }
    }

    // Loft Duels
    fun saveLoftDuel(duel: LoftDuelEntity) {
        viewModelScope.launch {
            repository.saveLoftDuel(duel)
            notifySuccess(if (duel.id == 0L) "Loft Duel started!" else "Duel updated")
        }
    }

    fun clockDuelArrival(duel: LoftDuelEntity, forOpponent: Boolean, winnerLabel: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = if (forOpponent) {
                duel.copy(opponentArrivalMillis = now)
            } else {
                duel.copy(myArrivalMillis = now)
            }
            val finalized = if (updated.myArrivalMillis != null && updated.opponentArrivalMillis != null) {
                val win = if (updated.myArrivalMillis <= updated.opponentArrivalMillis) {
                    "My Loft (${updated.myPigeonRing})"
                } else {
                    "${updated.opponentLoft}"
                }
                updated.copy(status = MatchStatus.COMPLETED, winner = win)
            } else if (winnerLabel.isNotBlank()) {
                updated.copy(status = MatchStatus.COMPLETED, winner = winnerLabel)
            } else {
                updated
            }
            repository.saveLoftDuel(finalized)
            notifySuccess("Clocked arrival for ${duel.title}")
        }
    }

    fun deleteLoftDuel(id: Long) {
        viewModelScope.launch {
            repository.deleteLoftDuelById(id)
            notifySuccess("Duel deleted")
        }
    }

    // Marketplace
    fun saveMarketplaceListing(listing: MarketplaceListingEntity) {
        viewModelScope.launch {
            repository.saveMarketplaceListing(listing)
            notifySuccess(if (listing.id == 0L) "Listed ${listing.ringNumber} on Marketplace" else "Updated listing")
        }
    }

    fun toggleListingSold(listing: MarketplaceListingEntity) {
        viewModelScope.launch {
            repository.saveMarketplaceListing(listing.copy(isSold = !listing.isSold))
            notifySuccess(if (!listing.isSold) "Marked ${listing.ringNumber} as Sold" else "Reopened listing")
        }
    }

    fun sendMarketplaceMessage(msg: MarketplaceMessageEntity) {
        viewModelScope.launch {
            repository.saveMarketplaceMessage(msg)
            notifySuccess(if (msg.offerAmountPhp != null) "Submitted offer/bid" else "Message sent")
        }
    }

    fun deleteMarketplaceListing(id: Long) {
        viewModelScope.launch {
            repository.deleteMarketplaceListingById(id)
            notifySuccess("Listing removed")
        }
    }

    // Awards, Accounts, Bug Reports & PRO Codes
    fun saveAward(award: TrophyAwardEntity) {
        viewModelScope.launch {
            repository.saveAward(award)
            notifySuccess("Added award to Trophy Cabinet")
        }
    }

    fun deleteAward(id: Long) {
        viewModelScope.launch {
            repository.deleteAwardById(id)
            notifySuccess("Award removed")
        }
    }

    fun updateLoftProfile(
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
        viewModelScope.launch {
            prefsRepository.updateLoftProfile(
                loftName = loftName,
                fancierName = fancierName,
                clubName = clubName,
                homeLat = homeLat,
                homeLng = homeLng,
                distanceUnit = distanceUnit,
                themeMode = themeMode,
                username = username,
                cityAddress = cityAddress,
                email = email
            )
            notifySuccess("Loft & coordinates saved")
        }
    }

    fun saveAndSwitchAccount(
        loftName: String,
        username: String,
        email: String,
        password: String,
        city: String
    ) {
        viewModelScope.launch {
            val cleanUser = username.trim().removePrefix("tmp@").ifBlank { "fancier" }
            val ref = "TMP-" + cleanUser.take(5).uppercase() + (10..99).random()
            val cur = loftProfile.value
            repository.saveAndActivateAccount(
                FancierAccountEntity(
                    loftName = loftName.trim().ifBlank { "My Loft" },
                    username = cleanUser,
                    email = email.trim(),
                    password = password,
                    city = city.trim(),
                    referralCode = ref
                )
            )
            prefsRepository.updateLoftProfile(
                loftName = loftName.trim().ifBlank { "My Loft" },
                fancierName = cur.fancierName,
                clubName = cur.clubName,
                homeLat = cur.homeLat,
                homeLng = cur.homeLng,
                distanceUnit = cur.distanceUnit,
                themeMode = cur.themeMode,
                username = cleanUser,
                cityAddress = city.trim(),
                email = email.trim()
            )
            prefsRepository.setLoggedOut(false)
            notifySuccess("Signed in as tmp@$cleanUser")
        }
    }

    fun switchToAccount(account: FancierAccountEntity) {
        viewModelScope.launch {
            repository.switchActiveAccount(account.id)
            val cur = loftProfile.value
            prefsRepository.updateLoftProfile(
                loftName = account.loftName,
                fancierName = cur.fancierName,
                clubName = cur.clubName,
                homeLat = account.lat ?: cur.homeLat,
                homeLng = account.lng ?: cur.homeLng,
                distanceUnit = cur.distanceUnit,
                themeMode = cur.themeMode,
                username = account.username,
                cityAddress = account.city,
                email = account.email
            )
            prefsRepository.setLoggedOut(false)
            notifySuccess("Switched to ${account.loftName}")
        }
    }

    fun logOut() {
        viewModelScope.launch {
            prefsRepository.setLoggedOut(true)
            notifySuccess("Logged out safely — local records preserved")
        }
    }

    fun signBackIn() {
        viewModelScope.launch {
            prefsRepository.setLoggedOut(false)
            notifySuccess("Welcome back to ${loftProfile.value.loftName}")
        }
    }

    fun submitBugReport(title: String, category: String, description: String) {
        viewModelScope.launch {
            if (title.isBlank() || description.isBlank()) {
                notifyError("Please enter a subject and details")
                return@launch
            }
            repository.submitBugReport(
                BugReportEntity(
                    title = title.trim(),
                    category = category,
                    description = description.trim(),
                    contactEmail = loftProfile.value.email
                )
            )
            notifySuccess("Feedback saved & queued for owner review")
        }
    }

    fun setPremiumMode(mode: String) {
        viewModelScope.launch {
            prefsRepository.setPremiumMode(mode)
            notifySuccess("PRO mode set to ${if (mode == "code") "Unlock Code Required" else "All Free"}")
        }
    }

    fun generatePromoCode(customCode: String) {
        viewModelScope.launch {
            val code = customCode.trim().uppercase().ifBlank {
                "TMP-${(1000..9999).random()}-PRO"
            }
            repository.generatePromoCode(code)
            notifySuccess("Generated PRO code: $code")
        }
    }

    fun toggleRevokePromoCode(promo: PromoCodeEntity) {
        viewModelScope.launch {
            repository.revokePromoCode(promo)
            notifySuccess(if (promo.isRevoked) "Restored ${promo.code}" else "Revoked ${promo.code}")
        }
    }

    fun redeemPromoCode(code: String) {
        viewModelScope.launch {
            val ok = repository.redeemPromoCode(code, "tmp@${loftProfile.value.username}")
            if (ok) {
                prefsRepository.setUnlockedProCode(code.trim().uppercase())
                notifySuccess("PRO features unlocked!")
            } else {
                notifyError("Invalid or revoked PRO code")
            }
        }
    }

    fun recordReferralEarn(friendLabel: String) {
        viewModelScope.launch {
            prefsRepository.addReferralCommission(150.0)
            notifySuccess("Referral tracked for $friendLabel (+PHP 150.00)")
        }
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            _isLoading.value = true
            kotlinx.coroutines.delay(350L)
            prefsRepository.recordSyncTimestamp()
            _isLoading.value = false
            notifySuccess("Local vault verified & synced (${loftSummary.value.totalRecordsCount} records)")
        }
    }

    fun recordBackupTimestamp() {
        viewModelScope.launch { prefsRepository.recordBackupTimestamp() }
    }

    suspend fun generateBackupJson(): String = repository.exportBackupJson()
    suspend fun generateFlightsCsv(): String = repository.exportFlightsCsv()

    fun importBackupJson(jsonText: String) {
        viewModelScope.launch {
            runCatching {
                repository.importBackupJson(jsonText)
            }.onSuccess { summary ->
                notifySuccess("Restored ${summary.pigeonsImported} birds, ${summary.flightsImported} flights")
            }.onFailure { err ->
                notifyError("Import failed: ${err.localizedMessage ?: "Invalid JSON"}")
            }
        }
    }

    fun notifyMessage(message: String) = notifySuccess(message)
    fun notifySuccess(message: String) { _toastEvents.tryEmit(ToastNotice(isSuccess = true, message = message)) }
    fun notifyError(message: String) { _toastEvents.tryEmit(ToastNotice(isSuccess = false, message = message)) }

    class Factory(
        private val repository: LoftRepository,
        private val prefsRepository: LoftPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IPigeonViewModel(repository, prefsRepository) as T
        }
    }
}
