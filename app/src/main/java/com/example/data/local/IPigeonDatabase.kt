package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.dao.BreedingDao
import com.example.data.local.dao.FlightDao
import com.example.data.local.dao.HealthDao
import com.example.data.local.dao.PigeonDao
import com.example.data.local.entity.BreedingPairEntity
import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.HealthLogEntity
import com.example.data.local.entity.PigeonEntity

@Database(
    entities = [
        PigeonEntity::class,
        FlightRecordEntity::class,
        BreedingPairEntity::class,
        HealthLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(IPigeonTypeConverters::class)
abstract class IPigeonDatabase : RoomDatabase() {
    abstract fun pigeonDao(): PigeonDao
    abstract fun flightDao(): FlightDao
    abstract fun breedingDao(): BreedingDao
    abstract fun healthDao(): HealthDao

    companion object {
        @Volatile
        private var INSTANCE: IPigeonDatabase? = null

        fun getInstance(context: Context): IPigeonDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IPigeonDatabase::class.java,
                    "ipigeon_data.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
