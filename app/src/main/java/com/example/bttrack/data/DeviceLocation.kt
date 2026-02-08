package com.example.bttrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locations")
data class DeviceLocation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceName: String,
    val deviceAddress: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val address: String? = null
)
