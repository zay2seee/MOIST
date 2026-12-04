package com.moist.monitor

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_readings")
data class SensorReading(

    @PrimaryKey
    val readingId: String,

    val sequenceNumber: Long,

    val timestamp: Long,

    val temperature: Double,

    val pH: Double,

    val turbidity: Double,

    val salinity: Double
)
