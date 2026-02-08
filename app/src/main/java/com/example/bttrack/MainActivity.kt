package com.example.bttrack

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bttrack.adapters.BluetoothDeviceAdapter
import com.example.bttrack.databinding.ActivityMainBinding
import com.example.bttrack.utils.PreferencesManager

class MainActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_PERMISSIONS = 100
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefsManager: PreferencesManager
    private var bluetoothAdapter: BluetoothAdapter? = null
    private val pairedDevices = mutableListOf<BluetoothDevice>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefsManager = PreferencesManager(this)
        val bluetoothManager = getSystemService(BluetoothManager::class.java)
        bluetoothAdapter = bluetoothManager?.adapter

        binding.rvDevices.layoutManager = LinearLayoutManager(this)

        binding.btnStop.setOnClickListener { stopMonitoring() }
        binding.btnMap.setOnClickListener {
            startActivity(Intent(this, MapActivity::class.java))
        }

        checkPermissions()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun checkPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), REQUEST_PERMISSIONS)
        } else {
            loadPairedDevices()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                loadPairedDevices()
            } else {
                Toast.makeText(this, "Se necesitan permisos para funcionar", Toast.LENGTH_LONG).show()
            }
        }
    }

    @Suppress("MissingPermission")
    private fun loadPairedDevices() {
        val adapter = bluetoothAdapter ?: return
        pairedDevices.clear()
        pairedDevices.addAll(adapter.bondedDevices)

        binding.rvDevices.adapter = BluetoothDeviceAdapter(pairedDevices) { device ->
            onDeviceSelected(device)
        }
    }

    @Suppress("MissingPermission")
    private fun onDeviceSelected(device: BluetoothDevice) {
        val name = device.name ?: "Dispositivo desconocido"
        AlertDialog.Builder(this)
            .setTitle("Monitorear dispositivo")
            .setMessage("¿Querés monitorear \"$name\"?")
            .setPositiveButton("Sí") { _, _ -> startMonitoring(device) }
            .setNegativeButton("No", null)
            .show()
    }

    @Suppress("MissingPermission")
    private fun startMonitoring(device: BluetoothDevice) {
        prefsManager.deviceName = device.name ?: "Desconocido"
        prefsManager.deviceAddress = device.address
        prefsManager.isMonitoring = true

        val serviceIntent = Intent(this, BluetoothMonitorService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)

        updateUI()
        Toast.makeText(this, "Monitoreo iniciado", Toast.LENGTH_SHORT).show()
    }

    private fun stopMonitoring() {
        val serviceIntent = Intent(this, BluetoothMonitorService::class.java)
        stopService(serviceIntent)
        prefsManager.clearMonitoring()

        updateUI()
        Toast.makeText(this, "Monitoreo detenido", Toast.LENGTH_SHORT).show()
    }

    private fun updateUI() {
        val monitoring = prefsManager.isMonitoring
        val deviceName = prefsManager.deviceName

        if (monitoring && deviceName != null) {
            binding.tvStatus.text = "Monitoreando: $deviceName"
            binding.btnStop.isEnabled = true
        } else {
            binding.tvStatus.text = "Sin monitoreo activo"
            binding.btnStop.isEnabled = false
        }
    }
}
