# ESP32 Weight Sensor - Bluetooth Setup

## Hardware Requirements

- ESP32 Development Board
- HX711 Load Cell Amplifier
- Load Cell (appropriate weight capacity for trolley)
- Power supply (USB or battery)

## Wiring

```
ESP32          HX711
-----          -----
GPIO 16  →     DT (DOUT)
GPIO 4   →     SCK
3.3V     →     VCC
GND      →     GND

Load Cell → HX711
(Red)     →  E+
(Black)   →  E-
(White)   →  A-
(Green)   →  A+
```

## Arduino Code

```cpp
/**
 * ESP32 Weight Sensor for TrolleX
 * Sends weight data via Bluetooth Serial to Android app
 */

#include <BluetoothSerial.h>
#include "HX711.h"

// Pin configuration
const int LOADCELL_DOUT_PIN = 16;
const int LOADCELL_SCK_PIN = 4;

// Bluetooth Serial
BluetoothSerial SerialBT;

// Load cell
HX711 scale;

// Calibration factor (adjust based on your load cell)
float calibration_factor = -7050.0;  // Adjust this value

void setup() {
  Serial.begin(115200);
  
  // Initialize Bluetooth
  SerialBT.begin("ESP32_TROLLEY");  // Device name visible to Android
  Serial.println("Bluetooth Started! Device name: ESP32_TROLLEY");
  
  // Initialize load cell
  scale.begin(LOADCELL_DOUT_PIN, LOADCELL_SCK_PIN);
  
  Serial.println("Initializing weight sensor...");
  
  // Tare the scale (zero it out)
  scale.set_scale(calibration_factor);
  scale.tare();
  
  Serial.println("Weight sensor ready!");
}

void loop() {
  if (scale.is_ready()) {
    float weight = scale.get_units(5);  // Average of 5 readings
    
    // Round to 2 decimal places
    weight = round(weight * 100.0) / 100.0;
    
    // Send to Android app via Bluetooth
    SerialBT.print("WEIGHT:");
    SerialBT.println(weight);
    
    // Also print to Serial for debugging
    Serial.print("Weight: ");
    Serial.print(weight);
    Serial.println(" g");
    
    delay(100);  // Update 10 times per second
  } else {
    Serial.println("HX711 not ready");
    delay(500);
  }
}
```

## Calibration Instructions

1. **Upload code** to ESP32 with initial `calibration_factor`

2. **Open Serial Monitor** (115200 baud)

3. **Tare (zero)** the scale:
   ```cpp
   scale.tare();
   ```

4. **Place known weight** on load cell (e.g., 100g)

5. **Adjust calibration_factor** until Serial Monitor shows correct weight

6. **Update code** with final calibration factor

7. **Upload** again

## Testing

### Serial Monitor Test
```
Bluetooth Started! Device name: ESP32_TROLLEY
Initializing weight sensor...
Weight sensor ready!
Weight: 0.00 g
Weight: 0.12 g
Weight: 0.00 g
```

### Bluetooth Test

1. Pair ESP32 with Android device
2. Use Bluetooth terminal app
3. Should see: `WEIGHT:0.00`

## Alternative: Simple JSON Format

If you prefer JSON output:

```cpp
void loop() {
  if (scale.is_ready()) {
    float weight = scale.get_units(5);
    weight = round(weight * 100.0) / 100.0;
    
    // JSON format
    SerialBT.print("{\"weight\":");
    SerialBT.print(weight);
    SerialBT.println("}");
    
    delay(100);
  }
}
```

Android app supports both formats:
- `WEIGHT:123.45`
- `{"weight":123.45}`
- `123.45`

## Power Options

### USB Power (Development)
```cpp
// Connect ESP32 to USB power bank or computer
```

### Battery Power (Production)
```cpp
// Use 3.7V LiPo battery with voltage regulator
// Or use 5V power bank
```

### Sleep Mode (Power Saving)
```cpp
// Add deep sleep between readings if needed
#include <esp_sleep.h>

// Sleep for 1 second
esp_sleep_enable_timer_wakeup(1000000);
esp_deep_sleep_start();
```

## Troubleshooting

### "HX711 not ready"
- Check wiring connections
- Ensure load cell is properly connected to HX711
- Verify power supply is adequate

### Incorrect weight readings
- Recalibrate using known weights
- Adjust `calibration_factor`
- Ensure stable mounting surface
- Check for loose connections

### Bluetooth not connecting
- Verify device name in code matches `Constants.kt`
- Check ESP32 is paired in Android settings
- Restart ESP32 if needed
- Ensure Bluetooth permissions granted in Android

### Unstable readings
- Add capacitor (0.1µF) across HX711 VCC/GND
- Shield cables from electromagnetic interference
- Use shorter, quality wires
- Mount load cell on stable surface

## Advanced: Multiple ESP32 Support

For multiple trolleys, give each ESP32 a unique name:

```cpp
char deviceName[20];
sprintf(deviceName, "ESP32_TROLLEY_%02d", TROLLEY_ID);
SerialBT.begin(deviceName);
```

Then update Android app:
```kotlin
const val ESP32_BT_NAME = "ESP32_TROLLEY_01"
```

## Pin Configuration Options

If default pins don't work, try alternatives:

```cpp
// Option 1 (Default)
GPIO 16 → DT
GPIO 4  → SCK

// Option 2
GPIO 12 → DT
GPIO 14 → SCK

// Option 3
GPIO 25 → DT
GPIO 26 → SCK
```

Update pin numbers in code accordingly.

## Complete Shopping Cart Example

For a shopping trolley with multiple load cells (corners):

```cpp
HX711 scale1, scale2, scale3, scale4;

void setup() {
  scale1.begin(16, 4);
  scale2.begin(17, 5);
  scale3.begin(18, 19);
  scale4.begin(21, 22);
  
  // Set same calibration for all
  scale1.set_scale(calibration_factor);
  scale2.set_scale(calibration_factor);
  scale3.set_scale(calibration_factor);
  scale4.set_scale(calibration_factor);
  
  // Tare all
  scale1.tare();
  scale2.tare();
  scale3.tare();
  scale4.tare();
}

void loop() {
  float total_weight = scale1.get_units() + 
                       scale2.get_units() + 
                       scale3.get_units() + 
                       scale4.get_units();
  
  SerialBT.print("WEIGHT:");
  SerialBT.println(total_weight);
  
  delay(100);
}
```

## Bill of Materials

| Item | Quantity | Approx Cost |
|------|----------|-------------|
| ESP32 Dev Board | 1 | $5-10 |
| HX711 Module | 1-4 | $2-3 each |
| Load Cell (50kg) | 1-4 | $5-10 each |
| Wires/Connectors | Set | $2-5 |
| Power Supply | 1 | $5-10 |
| **Total** | | **$25-60** |

---

**Note**: This setup replaces the WiFi-based communication from the original Python version with Bluetooth, making the system more portable and eliminating the need for WiFi infrastructure.
