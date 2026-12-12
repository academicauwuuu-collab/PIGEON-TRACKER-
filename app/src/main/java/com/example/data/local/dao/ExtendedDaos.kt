package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.BugReportEntity
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.FancierAccountEntity
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.FriendlyRaceEntity
import com.example.data.local.entity.LoftDuelEntity
import com.example.data.local.entity.MarketplaceListingEntity
import com.example.data.local.entity.MarketplaceMessageEntity
import com.example.data.local.entity.PigeonNoteEntity
import com.example.data.local.entity.PromoCodeEntity
import com.example.data.local.entity.RacingTeamEntity
import com.example.data.local.entity.TrophyAwardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_events ORDER BY dateMillis ASC")
    fun observeAll(): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events ORDER BY dateMillis ASC")
    suspend fun getAllOnce(): List<CalendarEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CalendarEventEntity): Long

    @Update
    suspend fun update(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PigeonNoteDao {
    @Query("SELECT * FROM pigeon_notes ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<PigeonNoteEntity>>

    @Query("SELECT * FROM pigeon_notes ORDER BY dateMillis DESC")
    suspend fun getAllOnce(): List<PigeonNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: PigeonNoteEntity): Long

    @Update
    suspend fun update(note: PigeonNoteEntity)

    @Query("DELETE FROM pigeon_notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface RacingTeamDao {
    @Query("SELECT * FROM racing_teams ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RacingTeamEntity>>

    @Query("SELECT * FROM racing_teams ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<RacingTeamEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(team: RacingTeamEntity): Long

    @Update
    suspend fun update(team: RacingTeamEntity)

    @Query("DELETE FROM racing_teams WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FriendDao {
    @Query("SELECT * FROM friends ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FriendEntity>>

    @Query("SELECT * FROM friends ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<FriendEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(friend: FriendEntity): Long

    @Update
    suspend fun update(friend: FriendEntity)

    @Query("DELETE FROM friends WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FriendlyRaceDao {
    @Query("SELECT * FROM friendly_races ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<FriendlyRaceEntity>>

    @Query("SELECT * FROM friendly_races ORDER BY dateMillis DESC")
    suspend fun getAllOnce(): List<FriendlyRaceEntity>

    @Query("SELECT * FROM friendly_races WHERE UPPER(joinCode) = UPPER(:code) LIMIT 1")
    suspend fun findByCode(code: String): FriendlyRaceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(race: FriendlyRaceEntity): Long

    @Update
    suspend fun update(race: FriendlyRaceEntity)

    @Query("DELETE FROM friendly_races WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface LoftDuelDao {
    @Query("SELECT * FROM loft_duels ORDER BY duelDateMillis DESC")
    fun observeAll(): Flow<List<LoftDuelEntity>>

    @Query("SELECT * FROM loft_duels ORDER BY duelDateMillis DESC")
    suspend fun getAllOnce(): List<LoftDuelEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(duel: LoftDuelEntity): Long

    @Update
    suspend fun update(duel: LoftDuelEntity)

    @Query("DELETE FROM loft_duels WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM marketplace_listings ORDER BY createdAt DESC")
    fun observeAllListings(): Flow<List<MarketplaceListingEntity>>

    @Query("SELECT * FROM marketplace_listings ORDER BY createdAt DESC")
    suspend fun getAllListingsOnce(): List<MarketplaceListingEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: MarketplaceListingEntity): Long

    @Update
    suspend fun updateListing(listing: MarketplaceListingEntity)

    @Query("DELETE FROM marketplace_listings WHERE id = :id")
    suspend fun deleteListingById(id: Long)

    @Query("SELECT * FROM marketplace_messages ORDER BY createdAt DESC")
    fun observeAllMessages(): Flow<List<MarketplaceMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MarketplaceMessageEntity): Long
}

@Dao
interface TrophyAwardDao {
    @Query("SELECT * FROM trophy_awards ORDER BY dateMillis DESC")
    fun observeAll(): Flow<List<TrophyAwardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(award: TrophyAwardEntity): Long

    @Query("DELETE FROM trophy_awards WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AccountAndAdminDao {
    @Query("SELECT * FROM fancier_accounts ORDER BY createdAt ASC")
    fun observeAccounts(): Flow<List<FancierAccountEntity>>

    @Query("SELECT * FROM fancier_accounts ORDER BY createdAt ASC")
    suspend fun getAccountsOnce(): List<FancierAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: FancierAccountEntity): Long

    @Update
    suspend fun updateAccount(account: FancierAccountEntity)

    @Query("UPDATE fancier_accounts SET isActive = 0")
    suspend fun clearActiveAccount()

    @Query("UPDATE fancier_accounts SET isActive = 1 WHERE id = :id")
    suspend fun setActiveAccount(id: Long)

    @Query("SELECT * FROM promo_codes ORDER BY createdAt DESC")
    fun observePromoCodes(): Flow<List<PromoCodeEntity>>

    @Query("SELECT * FROM promo_codes WHERE UPPER(code) = UPPER(:code) AND isRevoked = 0 LIMIT 1")
    suspend fun findValidPromoCode(code: String): PromoCodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromoCode(promo: PromoCodeEntity): Long

    @Update
    suspend fun updatePromoCode(promo: PromoCodeEntity)

    @Query("SELECT * FROM bug_reports ORDER BY createdAt DESC")
    fun observeBugReports(): Flow<List<BugReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBugReport(report: BugReportEntity): Long
}
