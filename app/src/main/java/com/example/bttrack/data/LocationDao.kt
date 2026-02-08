package com.example.bttrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface LocationDao {

    @Insert
    suspend fun insert(location: DeviceLocation)

    @Query("SELECT * FROM locations ORDER BY timestamp DESC")
    suspend fun getAll(): List<DeviceLocation>

    @Query("SELECT * FROM locations WHERE deviceAddress = :address ORDER BY timestamp DESC")
    suspend fun getByDevice(address: String): List<DeviceLocation>

    @Query("DELETE FROM locations")
    suspend fun deleteAll()
}
