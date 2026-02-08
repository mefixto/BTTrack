package com.example.bttrack

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.bttrack.data.AppDatabase
import com.example.bttrack.data.DeviceLocation
import com.example.bttrack.utils.PreferencesManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BluetoothReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "BluetoothReceiver"
    }

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != BluetoothDevice.ACTION_ACL_DISCONNECTED) return

        val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        } ?: return

        val prefs = PreferencesManager(context)
        val monitoredAddress = prefs.deviceAddress ?: return

        if (device.address != monitoredAddress) return

        Log.d(TAG, "Dispositivo monitoreado desconectado: ${device.address}")

        val pendingResult = goAsync()
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val cancellationToken = CancellationTokenSource()

        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationToken.token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val deviceLocation = DeviceLocation(
                        deviceName = prefs.deviceName ?: "Desconocido",
                        deviceAddress = device.address,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        timestamp = System.currentTimeMillis()
                    )

                    val db = AppDatabase.getDatabase(context)
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            db.locationDao().insert(deviceLocation)
                            Log.d(TAG, "Ubicacion guardada: ${location.latitude}, ${location.longitude}")
                        } catch (e: Exception) {
                            Log.e(TAG, "Error guardando ubicacion", e)
                        } finally {
                            pendingResult.finish()
                        }
                    }
                } else {
                    Log.w(TAG, "No se pudo obtener ubicacion")
                    pendingResult.finish()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error obteniendo ubicacion", e)
                pendingResult.finish()
            }
    }
}
