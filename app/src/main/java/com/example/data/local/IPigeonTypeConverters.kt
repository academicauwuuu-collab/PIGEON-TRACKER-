package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.local.entity.BreedingStatus
import com.example.data.local.entity.FlightType
import com.example.data.local.entity.HealthCategory
import com.example.data.local.entity.PigeonSex
import com.example.data.local.entity.PigeonStatus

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
}
