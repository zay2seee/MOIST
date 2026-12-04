package com.moist.monitor

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SensorReadingDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReading(reading: SensorReading)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReadings(readings: List<SensorReading>)

    @Query("SELECT * FROM sensor_readings ORDER BY sequenceNumber DESC")
    fun getAllReadings(): Flow<List<SensorReading>>

    @Query("SELECT * FROM sensor_readings ORDER BY sequenceNumber DESC LIMIT 1")
    suspend fun getLatestReading(): SensorReading?

    @Query("SELECT MAX(sequenceNumber) FROM sensor_readings")
    suspend fun getLatestSequenceNumber(): Long?

    @Query("SELECT * FROM sensor_readings WHERE sequenceNumber > :lastSequence ORDER BY sequenceNumber ASC")
    suspend fun getReadingsAfter(lastSequence: Long): List<SensorReading>

    @Query("DELETE FROM sensor_readings")
    suspend fun deleteAllReadings()
}
