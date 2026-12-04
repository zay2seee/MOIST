package com.moist.monitor

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseTest {

    suspend fun insertTestReading(context: Context): SensorReading {
        val database = DatabaseProvider.getDatabase(context)

        val reading = SensorReading(
            readingId = "MOIST-TEST-001",
            sequenceNumber = 1L,
            timestamp = System.currentTimeMillis(),
            temperature = 26.5,
            pH = 7.2,
            turbidity = 1.8,
            salinity = 0.5
        )

        withContext(Dispatchers.IO) {
            database.sensorReadingDao().insertReading(reading)
        }

        return reading
    }

    suspend fun retrieveTestReadings(context: Context): List<SensorReading> {
        val database = DatabaseProvider.getDatabase(context)

        return withContext(Dispatchers.IO) {
            database.sensorReadingDao().getReadingsAfter(0L)
        }
    }
}
