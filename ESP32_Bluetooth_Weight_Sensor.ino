/*
 * ESP32 Bluetooth Weight Sensor for TrolleX Smart Trolley
 *
 * Hardware Connections:
 * - HX711 DOUT -> GPIO 2
 * - HX711 CLK  -> GPIO 4
 * - Load Cell  -> HX711
 *
 * This sketch sends weight readings over Bluetooth Serial
 * Format: "WEIGHT:123.45" every 500ms
 *
 * Author: TrolleX Team
 * Date: December 2025
 */

#include "HX711.h"
#include <BluetoothSerial.h>

// HX711 Pin Configuration
#define DOUT 2
#define CLK  4

// Global Objects
HX711 scale;
BluetoothSerial SerialBT;

// Calibration value (adjust based on your load cell)
const float CALIBRATION_FACTOR = -101.88;

void setup() {
  // Initialize Serial for debugging
  Serial.begin(115200);
  Serial.println("=== ESP32 Bluetooth Weight Sensor ===");

  // Initialize Bluetooth Serial
  SerialBT.begin("ESP32"); // Bluetooth device name
  Serial.println("✅ Bluetooth Started - Device Name: ESP32");

  // Initialize HX711 scale
  scale.begin(DOUT, CLK);
  Serial.println("✅ HX711 Initialized");

  // Apply calibration factor
  scale.set_scale(CALIBRATION_FACTOR);
  Serial.println("✅ Calibration factor applied: " + String(CALIBRATION_FACTOR));

  // Tare the scale (set current weight to zero)
  Serial.println("⏳ Taring scale... (remove all weight)");
  scale.tare();
  Serial.println("✅ Scale tared successfully");

  Serial.println("📡 Ready to send weight data via Bluetooth");
  Serial.println("===========================================\n");
}

void loop() {
  // Check if Bluetooth is connected
  if (SerialBT.hasClient()) {
    // Read weight from HX711 (average of 5 readings)
    float weight = scale.get_units(5);

    // Send weight data over Bluetooth
    // Format: "WEIGHT:123.45"
    SerialBT.println("WEIGHT:" + String(weight, 2));

    // Debug output to Serial Monitor
    Serial.print("📊 Weight: ");
    Serial.print(weight, 2);
    Serial.println(" g");
  } else {
    // No Bluetooth client connected
    Serial.println("⚠️  Waiting for Bluetooth connection...");
  }

  // Send data every 500ms
  delay(500);
}

/*
 * CALIBRATION INSTRUCTIONS:
 * -------------------------
 * 1. Upload this sketch to ESP32
 * 2. Open Serial Monitor (115200 baud)
 * 3. Remove all weight from scale - it will auto-tare
 * 4. Place a known weight (e.g., 100g) on the scale
 * 5. Adjust CALIBRATION_FACTOR until reading matches actual weight
 * 6. Re-upload with correct calibration factor
 *
 * BLUETOOTH PAIRING:
 * ------------------
 * 1. Power on ESP32
 * 2. On Android phone: Settings > Bluetooth
 * 3. Scan for devices and select "ESP32"
 * 4. Pair with PIN: 1234 (default)
 * 5. Launch TrolleX app - it will auto-connect
 *
 * TROUBLESHOOTING:
 * ----------------
 * - If no weight reading: Check HX711 wiring (DOUT, CLK, VCC, GND)
 * - If unstable readings: Check load cell connections (Red, Black, White, Green)
 * - If negative weights: Change CALIBRATION_FACTOR sign (+ to -)
 * - If Bluetooth won't connect: Re-pair device in Android settings
 */

