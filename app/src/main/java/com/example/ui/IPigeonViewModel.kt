package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.HealthCategory
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.PigeonStatus
import com.example.data.preferences.DistanceUnit
import com.example.data.preferences.LoftPreferencesRepository
import com.example.data.preferences.LoftProfile
import com.example.data.preferences.ThemeMode
import com.example.data.repository.LoftRepository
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

    val loftProfile: StateFlow<LoftProfile> = prefsRepository.loftProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LoftProfile())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _statusFilter = MutableStateFlow<PigeonStatus?>(null)
    val statusFilter: StateFlow<PigeonStatus?> = _statusFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow(PigeonSortOrder.NEWEST)
    val sortOrder: StateFlow<PigeonSortOrder> = _sortOrder.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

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
            avgVelocityMPerMin = if (completedVelocities.isNotEmpty()) {
                completedVelocities.average()
            } else null,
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
            PigeonSortOrder.NAME -> mapped.sortedBy {
                it.pigeon.name.ifBlank { it.pigeon.ringNumber }.lowercase()
            }
            PigeonSortOrder.BEST_SPEED -> mapped.sortedByDescending { it.bestVelocity ?: -1.0 }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStatusFilter(status: PigeonStatus?) {
        _statusFilter.value = status
    }

    fun setSortOrder(order: PigeonSortOrder) {
        _sortOrder.value = order
    }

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
        createdAt: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val cleanedRing = ringNumber.trim().uppercase()
            if (cleanedRing.isEmpty()) return@launch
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
                    createdAt = createdAt
                )
            )
            _snackbarEvents.tryEmit(
                if (existingId == 0L) "Registered $cleanedRing offline" else "Updated $cleanedRing"
            )
        }
    }

    suspend fun persistPickedPhoto(uri: Uri): String? = repository.persistPickedPhoto(uri)

    fun deletePigeon(pigeon: PigeonEntity) {
        viewModelScope.launch {
            repository.deletePigeon(pigeon)
            _snackbarEvents.tryEmit("Removed ${pigeon.ringNumber}")
        }
    }

    fun updatePigeonStatus(pigeon: PigeonEntity, status: PigeonStatus) {
        viewModelScope.launch {
            repository.savePigeon(pigeon.copy(status = status))
            _snackbarEvents.tryEmit("${pigeon.ringNumber} marked ${status.label}")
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
            _snackbarEvents.tryEmit(msg)
        }
    }

    fun clockArrival(flightId: Long) {
        viewModelScope.launch {
            repository.clockArrival(flightId, System.currentTimeMillis())
            _snackbarEvents.tryEmit("Bird clocked! Velocity calculated")
        }
    }

    fun deleteFlight(flightId: Long) {
        viewModelScope.launch {
            repository.deleteFlightById(flightId)
            _snackbarEvents.tryEmit("Flight record deleted")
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
            _snackbarEvents.tryEmit("Saved breeding pair ${pairCode.trim()}")
        }
    }

    fun deleteBreedingPair(pairId: Long) {
        viewModelScope.launch {
            repository.deleteBreedingPairById(pairId)
            _snackbarEvents.tryEmit("Breeding pair removed")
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
            _snackbarEvents.tryEmit("Saved health record")
        }
    }

    fun deleteHealthLog(logId: Long) {
        viewModelScope.launch {
            repository.deleteHealthLogById(logId)
            _snackbarEvents.tryEmit("Health log removed")
        }
    }

    fun updateLoftProfile(
        loftName: String,
        fancierName: String,
        clubName: String,
        homeLat: Double?,
        homeLng: Double?,
        distanceUnit: DistanceUnit,
        themeMode: ThemeMode
    ) {
        viewModelScope.launch {
            prefsRepository.updateLoftProfile(
                loftName = loftName,
                fancierName = fancierName,
                clubName = clubName,
                homeLat = homeLat,
                homeLng = homeLng,
                distanceUnit = distanceUnit,
                themeMode = themeMode
            )
            _snackbarEvents.tryEmit("Loft settings saved")
        }
    }

    suspend fun generateBackupJson(): String = repository.exportBackupJson()

    suspend fun generateFlightsCsv(): String = repository.exportFlightsCsv()

    fun importBackupJson(jsonText: String) {
        viewModelScope.launch {
            runCatching {
                repository.importBackupJson(jsonText)
            }.onSuccess { summary ->
                _snackbarEvents.tryEmit(
                    "Restored ${summary.pigeonsImported} birds, ${summary.flightsImported} flights"
                )
            }.onFailure { err ->
                _snackbarEvents.tryEmit("Import failed: ${err.localizedMessage ?: "Invalid file"}")
            }
        }
    }

    fun notifyMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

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
