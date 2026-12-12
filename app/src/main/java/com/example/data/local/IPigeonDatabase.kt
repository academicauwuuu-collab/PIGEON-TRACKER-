package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.AccountAndAdminDao
import com.example.data.local.dao.BreedingDao
import com.example.data.local.dao.CalendarDao
import com.example.data.local.dao.FlightDao
import com.example.data.local.dao.FriendDao
import com.example.data.local.dao.FriendlyRaceDao
import com.example.data.local.dao.HealthDao
import com.example.data.local.dao.LoftDuelDao
import com.example.data.local.dao.MarketplaceDao
import com.example.data.local.dao.PigeonDao
import com.example.data.local.dao.PigeonNoteDao
import com.example.data.local.dao.RacingTeamDao
import com.example.data.local.dao.TrophyAwardDao
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.BugReportEntity
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.FancierAccountEntity
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.FriendlyRaceEntity
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.LoftDuelEntity
import com.example.data.local.entity.MarketplaceListingEntity
import com.example.data.local.entity.MarketplaceMessageEntity
import com.example.data.local.entity.PigeonEntity
import com.example.data.local.entity.PigeonNoteEntity
import com.example.data.local.entity.PromoCodeEntity
import com.example.data.local.entity.RacingTeamEntity
import com.example.data.local.entity.TrophyAwardEntity

@Database(
    entities = [
        PigeonEntity::class,
        FlightRecordEntity::class,
        BreedingPairEntity::class,
        HealthLogEntity::class,
        CalendarEventEntity::class,
        PigeonNoteEntity::class,
        RacingTeamEntity::class,
        FriendEntity::class,
        FriendlyRaceEntity::class,
        LoftDuelEntity::class,
        MarketplaceListingEntity::class,
        MarketplaceMessageEntity::class,
        TrophyAwardEntity::class,
        FancierAccountEntity::class,
        PromoCodeEntity::class,
        BugReportEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(IPigeonTypeConverters::class)
abstract class IPigeonDatabase : RoomDatabase() {
    abstract fun pigeonDao(): PigeonDao
    abstract fun flightDao(): FlightDao
    abstract fun breedingDao(): BreedingDao
    abstract fun healthDao(): HealthDao
    abstract fun calendarDao(): CalendarDao
    abstract fun pigeonNoteDao(): PigeonNoteDao
    abstract fun racingTeamDao(): RacingTeamDao
    abstract fun friendDao(): FriendDao
    abstract fun friendlyRaceDao(): FriendlyRaceDao
    abstract fun loftDuelDao(): LoftDuelDao
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun trophyAwardDao(): TrophyAwardDao
    abstract fun accountAndAdminDao(): AccountAndAdminDao

    companion object {
        @Volatile
        private var INSTANCE: IPigeonDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pigeons ADD COLUMN hatchDateMillis INTEGER")
                db.execSQL("ALTER TABLE pigeons ADD COLUMN achievements TEXT NOT NULL DEFAULT ''")
                db.execSQL("CREATE TABLE IF NOT EXISTS calendar_events (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, dateMillis INTEGER NOT NULL, timeLabel TEXT NOT NULL, type TEXT NOT NULL, notes TEXT NOT NULL, reminderEnabled INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS pigeon_notes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, tags TEXT NOT NULL, pigeonRing TEXT NOT NULL, noteType TEXT NOT NULL, photoPath TEXT, dateMillis INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS racing_teams (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, routeOrCategory TEXT NOT NULL, pigeonIdsCsv TEXT NOT NULL, notes TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS friends (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, username TEXT NOT NULL, loftName TEXT NOT NULL, city TEXT NOT NULL, status TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS friendly_races (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, joinCode TEXT NOT NULL, dateMillis INTEGER NOT NULL, pigeonsPerFancier INTEGER NOT NULL, releasePoint TEXT NOT NULL, distanceKm REAL NOT NULL, rules TEXT NOT NULL, invitedFriendsCsv TEXT NOT NULL, status TEXT NOT NULL, entriesJson TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS loft_duels (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, opponentName TEXT NOT NULL, opponentLoft TEXT NOT NULL, myPigeonId INTEGER NOT NULL, myPigeonRing TEXT NOT NULL, opponentRing TEXT NOT NULL, duelDateMillis INTEGER NOT NULL, notes TEXT NOT NULL, status TEXT NOT NULL, myArrivalMillis INTEGER, opponentArrivalMillis INTEGER, winner TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS marketplace_listings (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, pigeonId INTEGER, ringNumber TEXT NOT NULL, birdName TEXT NOT NULL, strain TEXT NOT NULL, color TEXT NOT NULL, sex TEXT NOT NULL, photoPath TEXT, pedigreeSummary TEXT NOT NULL, achievements TEXT NOT NULL, saleType TEXT NOT NULL, pricePhp REAL NOT NULL, negotiable INTEGER NOT NULL, bidIncrementPhp REAL NOT NULL, auctionEndMillis INTEGER, paymentMethodsCsv TEXT NOT NULL, shippingMethodsCsv TEXT NOT NULL, city TEXT NOT NULL, lat REAL, lng REAL, sellerLoft TEXT NOT NULL, isMyListing INTEGER NOT NULL, isSold INTEGER NOT NULL, notes TEXT NOT NULL, bidsJson TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS marketplace_messages (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, listingId INTEGER NOT NULL, listingTitle TEXT NOT NULL, senderName TEXT NOT NULL, messageText TEXT NOT NULL, offerAmountPhp REAL, isIncoming INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS trophy_awards (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, eventOrYear TEXT NOT NULL, category TEXT NOT NULL, photoPath TEXT, dateMillis INTEGER NOT NULL, notes TEXT NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS fancier_accounts (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, loftName TEXT NOT NULL, username TEXT NOT NULL, email TEXT NOT NULL, password TEXT NOT NULL, city TEXT NOT NULL, lat REAL, lng REAL, referralCode TEXT NOT NULL, commissionBalancePhp REAL NOT NULL, referralCount INTEGER NOT NULL, isActive INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS promo_codes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, code TEXT NOT NULL, isRevoked INTEGER NOT NULL, redeemedBy TEXT NOT NULL, createdAt INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS bug_reports (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, category TEXT NOT NULL, description TEXT NOT NULL, contactEmail TEXT NOT NULL, createdAt INTEGER NOT NULL)")
            }
        }

        fun getInstance(context: Context): IPigeonDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IPigeonDatabase::class.java,
                    "ipigeon_data.db"
                ).addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
