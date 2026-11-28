package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.PigeonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PigeonDao {
    @Query("SELECT * FROM pigeons ORDER BY createdAt DESC")
    fun observeAllPigeons(): Flow<List<PigeonEntity>>

    @Query("SELECT * FROM pigeons ORDER BY createdAt DESC")
    suspend fun getAllPigeonsOnce(): List<PigeonEntity>

    @Query("SELECT * FROM pigeons WHERE id = :id")
    fun observePigeonById(id: Long): Flow<PigeonEntity?>

    @Query("SELECT * FROM pigeons WHERE id = :id")
    suspend fun getPigeonByIdOnce(id: Long): PigeonEntity?

    @Query("SELECT * FROM pigeons WHERE LOWER(ringNumber) = LOWER(:ringNumber) LIMIT 1")
    suspend fun findByRingNumber(ringNumber: String): PigeonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPigeon(pigeon: PigeonEntity): Long

    @Update
    suspend fun updatePigeon(pigeon: PigeonEntity)

    @Delete
    suspend fun deletePigeon(pigeon: PigeonEntity)

    @Query("DELETE FROM pigeons WHERE id = :id")
    suspend fun deletePigeonById(id: Long)
}

@Dao
interface FlightDao {
    @Query("SELECT * FROM flight_records ORDER BY releaseTimeMillis DESC")
    fun observeAllFlights(): Flow<List<FlightRecordEntity>>

    @Query("SELECT * FROM flight_records ORDER BY releaseTimeMillis DESC")
    suspend fun getAllFlightsOnce(): List<FlightRecordEntity>

    @Query("SELECT * FROM flight_records WHERE pigeonId = :pigeonId ORDER BY releaseTimeMillis DESC")
    fun observeFlightsForPigeon(pigeonId: Long): Flow<List<FlightRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlight(flight: FlightRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlights(flights: List<FlightRecordEntity>): List<Long>

    @Update
    suspend fun updateFlight(flight: FlightRecordEntity)

    @Query("UPDATE flight_records SET arrivalTimeMillis = :arrivalMillis WHERE id = :flightId")
    suspend fun clockArrival(flightId: Long, arrivalMillis: Long)

    @Query("DELETE FROM flight_records WHERE id = :id")
    suspend fun deleteFlightById(id: Long)
}

@Dao
interface BreedingDao {
    @Query("SELECT * FROM breeding_pairs ORDER BY pairedDateMillis DESC")
    fun observeAllPairs(): Flow<List<BreedingPairEntity>>

    @Query("SELECT * FROM breeding_pairs ORDER BY pairedDateMillis DESC")
    suspend fun getAllPairsOnce(): List<BreedingPairEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPair(pair: BreedingPairEntity): Long

    @Update
    suspend fun updatePair(pair: BreedingPairEntity)

    @Query("DELETE FROM breeding_pairs WHERE id = :id")
    suspend fun deletePairById(id: Long)
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM health_logs ORDER BY dateMillis DESC")
    fun observeAllHealthLogs(): Flow<List<HealthLogEntity>>

    @Query("SELECT * FROM health_logs ORDER BY dateMillis DESC")
    suspend fun getAllHealthLogsOnce(): List<HealthLogEntity>

    @Query("SELECT * FROM health_logs WHERE pigeonId = :pigeonId OR pigeonId IS NULL ORDER BY dateMillis DESC")
    fun observeHealthLogsForPigeon(pigeonId: Long): Flow<List<HealthLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthLog(log: HealthLogEntity): Long

    @Update
    suspend fun updateHealthLog(log: HealthLogEntity)

    @Query("DELETE FROM health_logs WHERE id = :id")
    suspend fun deleteHealthLogById(id: Long)
}
