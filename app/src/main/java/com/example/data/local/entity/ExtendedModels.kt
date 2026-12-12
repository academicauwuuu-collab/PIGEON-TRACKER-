package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CalendarEventType(val label: String) {
    HATCH("Hatch"),
    VACCINATION("Vaccination"),
    RACE("Race"),
    TRAINING("Training"),
    OTHER("Other")
}

enum class PigeonNoteType(val label: String) {
    PEDIGREE_OBS("Pedigree Observation"),
    HEALTH_MILESTONE("Health Milestone"),
    EGG_HATCH("Egg Hatch"),
    LOFT_PHOTO("Loft Photo")
}

enum class FriendStatus(val label: String) {
    FRIEND("Friend"),
    INCOMING_REQUEST("Incoming Request"),
    OUTGOING_REQUEST("Sent Request")
}

enum class MatchStatus(val label: String) {
    ACTIVE("Active"),
    COMPLETED("Completed")
}

enum class SaleType(val label: String) {
    FIXED_PRICE("Fixed Price"),
    LIVE_AUCTION("Live Auction")
}

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateMillis: Long,
    val timeLabel: String = "06:00 AM",
    val type: CalendarEventType = CalendarEventType.TRAINING,
    val notes: String = "",
    val reminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pigeon_notes")
data class PigeonNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val tags: String = "",
    val pigeonRing: String = "",
    val noteType: PigeonNoteType = PigeonNoteType.PEDIGREE_OBS,
    val photoPath: String? = null,
    val dateMillis: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "racing_teams")
data class RacingTeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val routeOrCategory: String = "North Route",
    val pigeonIdsCsv: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val username: String,
    val loftName: String,
    val city: String = "",
    val status: FriendStatus = FriendStatus.FRIEND,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "friendly_races")
data class FriendlyRaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val joinCode: String,
    val dateMillis: Long,
    val pigeonsPerFancier: Int = 3,
    val releasePoint: String = "",
    val distanceKm: Double = 100.0,
    val rules: String = "",
    val invitedFriendsCsv: String = "",
    val status: MatchStatus = MatchStatus.ACTIVE,
    val entriesJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "loft_duels")
data class LoftDuelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val opponentName: String,
    val opponentLoft: String,
    val myPigeonId: Long,
    val myPigeonRing: String,
    val opponentRing: String = "",
    val duelDateMillis: Long,
    val notes: String = "",
    val status: MatchStatus = MatchStatus.ACTIVE,
    val myArrivalMillis: Long? = null,
    val opponentArrivalMillis: Long? = null,
    val winner: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "marketplace_listings")
data class MarketplaceListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pigeonId: Long? = null,
    val ringNumber: String,
    val birdName: String,
    val strain: String = "",
    val color: String = "Blue Bar",
    val sex: PigeonSex = PigeonSex.UNKNOWN,
    val photoPath: String? = null,
    val pedigreeSummary: String = "",
    val achievements: String = "",
    val saleType: SaleType = SaleType.FIXED_PRICE,
    val pricePhp: Double = 0.0,
    val negotiable: Boolean = false,
    val bidIncrementPhp: Double = 250.0,
    val auctionEndMillis: Long? = null,
    val paymentMethodsCsv: String = "GCash",
    val shippingMethodsCsv: String = "Loft Pickup",
    val city: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val sellerLoft: String = "",
    val isMyListing: Boolean = true,
    val isSold: Boolean = false,
    val notes: String = "",
    val bidsJson: String = "[]",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "marketplace_messages")
data class MarketplaceMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listingId: Long,
    val listingTitle: String,
    val senderName: String,
    val messageText: String,
    val offerAmountPhp: Double? = null,
    val isIncoming: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trophy_awards")
data class TrophyAwardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val eventOrYear: String,
    val category: String = "Race Award",
    val photoPath: String? = null,
    val dateMillis: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "fancier_accounts")
data class FancierAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loftName: String,
    val username: String,
    val email: String,
    val password: String = "",
    val city: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val referralCode: String = "TMP-LOFT",
    val commissionBalancePhp: Double = 0.0,
    val referralCount: Int = 0,
    val isActive: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "promo_codes")
data class PromoCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val isRevoked: Boolean = false,
    val redeemedBy: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bug_reports")
data class BugReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Feedback",
    val description: String,
    val contactEmail: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
