package com.anuj.myapplication.repository

import android.util.Log
import com.anuj.myapplication.bluetooth.BluetoothManager
import com.anuj.myapplication.data.Constants
import com.anuj.myapplication.data.WeightReading
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import kotlin.math.abs

/**
 * Weight sensor repository
 * Ports the read_weight() function from core_smart_trolley.py
 * Handles stable weight detection with exact same logic
 */
class WeightSensorRepository(private val bluetoothManager: BluetoothManager) {
    
    private val TAG = "WeightSensorRepository"
    
    // Global last stable weight (matches Python's last_stable_weight)
    private var lastStableWeight: Float = 0f
    
    /**
     * Read stable weight from ESP32 via Bluetooth
     * EXACT port of Python's read_weight() function
     * 
     * Python logic:
     * - Collect readings for 2.5 seconds
     * - Check if readings are stable (max - min <= 2)
     * - Return stable weight or fallback to last_stable_weight
     */
    suspend fun readWeight(): WeightReading {
        val readings = mutableListOf<Float>()
        val startTime = System.currentTimeMillis()
        
        // Collect readings for 2.5 seconds (matches Python: while time.time() - start_time < 2.5)
        while (System.currentTimeMillis() - startTime < 2500) {
            val weight = bluetoothManager.readWeightValue()
            
            if (weight != null) {
                readings.add(weight)
                
                // Keep last 3 readings (matches Python: if len(readings) > 3: readings.pop(0))
                if (readings.size > 3) {
                    readings.removeAt(0)
                }
                
                // Check stability (matches Python: if len(readings) >= 2 and max(readings) - min(readings) <= 2)
                if (readings.size >= Constants.MIN_STABLE_READINGS) {
                    val max = readings.maxOrNull() ?: 0f
                    val min = readings.minOrNull() ?: 0f
                    
                    if (max - min <= Constants.STABLE_WEIGHT_THRESHOLD) {
                        // Stable weight found
                        val stable = readings.average().toFloat()
                        
                        // Handle near-zero values (matches Python: if abs(stable) < 3: stable = 0.0)
                        val finalWeight = if (abs(stable) < 3) 0f else stable
                        
                        Log.d(TAG, "[DEBUG] Stable weight: %.2f g".format(finalWeight))
                        lastStableWeight = finalWeight
                        
                        return WeightReading(
                            weight = finalWeight,
                            isStable = true
                        )
                    }
                }
            }
            
            // Small delay between reads
            delay(100)
        }
        
        // No stable weight found, return last stable (matches Python fallback)
        Log.d(TAG, "[DEBUG] ❌ No stable weight found, using last stable: %.2f g".format(lastStableWeight))
        return WeightReading(
            weight = lastStableWeight,
            isStable = false
        )
    }
    
    /**
     * Get current last stable weight
     */
    fun getLastStableWeight(): Float = lastStableWeight
    
    /**
     * Set last stable weight (used when cart operations succeed)
     */
    fun setLastStableWeight(weight: Float) {
        lastStableWeight = weight
        Log.d(TAG, "[DEBUG] Updated last stable weight: %.2f g".format(weight))
    }
    
    /**
     * Reset weight tracking
     */
    fun reset() {
        lastStableWeight = 0f
        Log.d(TAG, "[DEBUG] Weight tracking reset")
    }
}
