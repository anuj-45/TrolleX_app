package com.anuj.myapplication.data

/**
 * Constants ported from core_smart_trolley.py
 */
object Constants {
    // ESP32 Bluetooth Configuration
    const val ESP32_BT_NAME = "ESP32"  // Matches ESP32 BluetoothSerial name

    @Suppress("unused")
    const val ESP32_MAC_ADDRESS = ""  // Optional: Hardcode MAC for faster connection
    
    // Weight Verification
    const val MARGIN = 20  // Weight tolerance in grams (from Python MARGIN = 20)
    
    // Security
    const val SECURITY_PASSKEY = "1234"  // Security passkey for verification
    
    // Monitoring
    const val MONITOR_INTERVAL_MS = 2000L  // Monitor weight every 2 seconds (like Python)
    const val WEIGHT_STABILIZATION_TIMEOUT_MS = 6000L  // 6 seconds for weight to stabilize
    const val WEIGHT_READ_INTERVAL_MS = 500L  // Read weight every 500ms during stabilization
    const val STABLE_WEIGHT_THRESHOLD = 2f  // Weight variation threshold for stability (grams)
    const val MIN_STABLE_READINGS = 2  // Minimum stable readings required
    
    // UPI Payment
    const val UPI_PA = "9975068503@kotak"  // Payment address from Python
    const val UPI_PN = "Anuj"  // Payee name
    const val UPI_CURRENCY = "INR"
}
