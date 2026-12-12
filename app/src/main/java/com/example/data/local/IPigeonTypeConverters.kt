package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.CalendarEventType
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.FriendStatus
import com.example.data.local.entity.HealthCategory
import com.example.data.local.entity.MatchStatus
import com.example.data.local.entity.PigeonNoteType
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.PigeonStatus
import com.example.data.local.entity.SaleType

class IPigeonTypeConverters {
    @TypeConverter
    fun fromPigeonSex(value: PigeonSex): String = value.name

    @TypeConverter
    fun toPigeonSex(value: String): PigeonSex =
        runCatching { PigeonSex.valueOf(value) }.getOrDefault(PigeonSex.UNKNOWN)

    @TypeConverter
    fun fromPigeonStatus(value: PigeonStatus): String = value.name

    @TypeConverter
    fun toPigeonStatus(value: String): PigeonStatus =
        runCatching { PigeonStatus.valueOf(value) }.getOrDefault(PigeonStatus.RACING)

    @TypeConverter
    fun fromFlightType(value: FlightType): String = value.name

    @TypeConverter
    fun toFlightType(value: String): FlightType =
        runCatching { FlightType.valueOf(value) }.getOrDefault(FlightType.TRAINING)

    @TypeConverter
    fun fromBreedingStatus(value: BreedingStatus): String = value.name

    @TypeConverter
    fun toBreedingStatus(value: String): BreedingStatus =
        runCatching { BreedingStatus.valueOf(value) }.getOrDefault(BreedingStatus.ACTIVE)

    @TypeConverter
    fun fromHealthCategory(value: HealthCategory): String = value.name

    @TypeConverter
    fun toHealthCategory(value: String): HealthCategory =
        runCatching { HealthCategory.valueOf(value) }.getOrDefault(HealthCategory.CHECKUP)

    @TypeConverter
    fun fromCalendarEventType(value: CalendarEventType): String = value.name

    @TypeConverter
    fun toCalendarEventType(value: String): CalendarEventType =
        runCatching { CalendarEventType.valueOf(value) }.getOrDefault(CalendarEventType.OTHER)

    @TypeConverter
    fun fromPigeonNoteType(value: PigeonNoteType): String = value.name

    @TypeConverter
    fun toPigeonNoteType(value: String): PigeonNoteType =
        runCatching { PigeonNoteType.valueOf(value) }.getOrDefault(PigeonNoteType.PEDIGREE_OBS)

    @TypeConverter
    fun fromFriendStatus(value: FriendStatus): String = value.name

    @TypeConverter
    fun toFriendStatus(value: String): FriendStatus =
        runCatching { FriendStatus.valueOf(value) }.getOrDefault(FriendStatus.FRIEND)

    @TypeConverter
    fun fromMatchStatus(value: MatchStatus): String = value.name

    @TypeConverter
    fun toMatchStatus(value: String): MatchStatus =
        runCatching { MatchStatus.valueOf(value) }.getOrDefault(MatchStatus.ACTIVE)

    @TypeConverter
    fun fromSaleType(value: SaleType): String = value.name

    @TypeConverter
    fun toSaleType(value: String): SaleType =
        runCatching { SaleType.valueOf(value) }.getOrDefault(SaleType.FIXED_PRICE)
}
