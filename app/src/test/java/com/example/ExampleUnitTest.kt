package com.example

import com.example.data.local.entity.FlightRecordEntity
import com.example.data.local.entity.TelemetryMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun flightVelocityAndDurationCalculateAccurately() {
        val flight = FlightRecordEntity(
            pigeonId = 1L,
            eventName = "Test Toss",
            releasePointName = "North Gate",
            distanceKm = 60.0,
            releaseTimeMillis = 0L,
            arrivalTimeMillis = 3_600_000L
        )
        assertEquals(1000.0, flight.velocityMetersPerMin ?: 0.0, 0.01)
        assertEquals(60.0, flight.speedKmPerHour ?: 0.0, 0.01)
        assertEquals("01:00:00", TelemetryMath.formatDuration(3_600_000L))
    }

    @Test
    fun speedCalculatorFormulaAndStandardRangeCheck() {
        val distanceKm = 100.0
        val totalMinutes = 1 * 60.0 + 25.0
        val mPerMin = (distanceKm * 1000.0) / totalMinutes
        val mPerSec = mPerMin / 60.0
        val kmPerHour = mPerMin * 0.06

        assertTrue("Expected velocity inside 700..1400 range, got $mPerMin", mPerMin in 700.0..1400.0)
        assertEquals(1176.47, mPerMin, 0.1)
        assertEquals(19.61, mPerSec, 0.1)
        assertEquals(70.59, kmPerHour, 0.1)
    }

    @Test
    fun haversineDistanceMatchesExpectedRange() {
        val km = TelemetryMath.haversineKm(14.5995, 120.9842, 15.4802, 120.5979)
        assertTrue("Expected ~106km, got $km", km in 100.0..112.0)
    }
}
