package com.anuj.myapplication.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import com.anuj.myapplication.data.BluetoothState
import com.anuj.myapplication.data.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.UUID

/**
 * Bluetooth manager for ESP32 communication
 * Handles Bluetooth Classic connection using SPP (Serial Port Profile)
 * Ported from WiFi HTTP communication in core_smart_trolley.py
 */
class BluetoothManager(private val context: Context) {
    
    private val TAG = "BluetoothManager"
    
    // SPP UUID for Bluetooth Serial
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var bluetoothSocket: BluetoothSocket? = null
    private var bufferedReader: BufferedReader? = null
    
    private val _connectionState = MutableStateFlow(BluetoothState.DISCONNECTED)
    val connectionState: StateFlow<BluetoothState> = _connectionState.asStateFlow()
    
    /**
     * Check if Bluetooth is available and enabled
     */
    fun isBluetoothAvailable(): Boolean {
        return bluetoothAdapter != null && bluetoothAdapter.isEnabled
    }
    
    /**
     * Get list of paired Bluetooth devices
     */
    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BluetoothDevice> {
        if (!isBluetoothAvailable()) return emptyList()
        return bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
    }
    
    /**
     * Find ESP32 device by name
     */
    @SuppressLint("MissingPermission")
    fun findESP32Device(): BluetoothDevice? {
        val pairedDevices = getPairedDevices()
        return pairedDevices.find { device ->
            device.name?.contains(Constants.ESP32_BT_NAME, ignoreCase = true) == true
        }
    }
    
    /**
     * Connect to ESP32 device
     * Matches the connection logic from WiFi version but uses Bluetooth
     */
    @SuppressLint("MissingPermission")
    suspend fun connect(device: BluetoothDevice): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            _connectionState.value = BluetoothState.CONNECTING
            Log.d(TAG, "[DEBUG] Connecting to ${device.name} (${device.address})")
            
            // Close existing connection if any
            disconnect()
            
            // Create socket and connect
            bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            bluetoothSocket?.connect()
            
            // Set up input stream reader
            bluetoothSocket?.inputStream?.let { inputStream ->
                bufferedReader = BufferedReader(InputStreamReader(inputStream))
            }
            
            _connectionState.value = BluetoothState.CONNECTED
            Log.d(TAG, "[DEBUG] ✅ Connected to ESP32")
            Result.success(Unit)
            
        } catch (e: IOException) {
            Log.e(TAG, "[DEBUG] ❌ Connection failed: ${e.message}", e)
            _connectionState.value = BluetoothState.ERROR
            disconnect()
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "[DEBUG] ❌ Unexpected error: ${e.message}", e)
            _connectionState.value = BluetoothState.ERROR
            disconnect()
            Result.failure(e)
        }
    }
    
    /**
     * Disconnect from ESP32
     */
    fun disconnect() {
        try {
            bufferedReader?.close()
            bluetoothSocket?.close()
            bufferedReader = null
            bluetoothSocket = null
            _connectionState.value = BluetoothState.DISCONNECTED
            Log.d(TAG, "[DEBUG] Disconnected from ESP32")
        } catch (e: IOException) {
            Log.e(TAG, "Error during disconnect", e)
        }
    }
    
    /**
     * Check if currently connected
     */
    fun isConnected(): Boolean {
        return bluetoothSocket?.isConnected == true && _connectionState.value == BluetoothState.CONNECTED
    }
    
    /**
     * Read weight from ESP32 via Bluetooth
     * Expected format: "WEIGHT:123.45" or just "123.45"
     * Returns null if read fails or connection is lost
     */
    suspend fun readWeightValue(): Float? = withContext(Dispatchers.IO) {
        if (!isConnected()) {
            Log.e(TAG, "[DEBUG] ❌ Not connected to ESP32")
            return@withContext null
        }
        
        try {
            // Read line from Bluetooth
            val line = bufferedReader?.readLine()
            
            if (line.isNullOrEmpty()) {
                Log.w(TAG, "[DEBUG] Empty or null weight data received")
                return@withContext null
            }
            
            Log.d(TAG, "[DEBUG] Raw Bluetooth data: $line")
            
            // Parse weight value
            // Support formats: "WEIGHT:123.45" or "123.45" or "{\"weight\":123.45}"
            val weight = when {
                line.startsWith("WEIGHT:", ignoreCase = true) -> {
                    line.substringAfter(":").trim().toFloatOrNull()
                }
                line.startsWith("{") && line.contains("weight") -> {
                    // Simple JSON parsing for {"weight":123.45}
                    val weightStr = line.substringAfter("weight")
                        .substringAfter(":")
                        .substringBefore("}")
                        .trim()
                        .replace(",", "")
                    weightStr.toFloatOrNull()
                }
                else -> {
                    line.trim().toFloatOrNull()
                }
            }
            
            if (weight != null) {
                Log.d(TAG, "[DEBUG] Parsed weight: $weight g")
            } else {
                Log.e(TAG, "[DEBUG] Failed to parse weight from: $line")
            }
            
            weight
            
        } catch (e: IOException) {
            Log.e(TAG, "[DEBUG] ❌ Error reading weight: ${e.message}", e)
            _connectionState.value = BluetoothState.ERROR
            null
        } catch (e: Exception) {
            Log.e(TAG, "[DEBUG] ❌ Unexpected error reading weight: ${e.message}", e)
            null
        }
    }
    
    /**
     * Send command to ESP32 (optional, for future use)
     */
    suspend fun sendCommand(command: String): Boolean = withContext(Dispatchers.IO) {
        if (!isConnected()) return@withContext false
        
        try {
            bluetoothSocket?.outputStream?.write((command + "\n").toByteArray())
            bluetoothSocket?.outputStream?.flush()
            true
        } catch (e: IOException) {
            Log.e(TAG, "Error sending command", e)
            false
        }
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        disconnect()
    }
}
