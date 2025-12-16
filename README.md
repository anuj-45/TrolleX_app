# TrolleX - Smart Trolley Android App

Native Android implementation of the TrolleX smart shopping trolley system, ported from Python/Flask to Kotlin.

## Overview

TrolleX is a smart shopping cart application that uses weight verification to prevent theft and ensure accurate billing. The Android app communicates with an ESP32-based weight sensor via Bluetooth to verify items as they're added or removed from the trolley.

## Features

- ✅ **Bluetooth Communication**: Direct connection to ESP32 weight sensor
- ✅ **Weight Verification**: Validates items match expected weight (±20g tolerance)
- ✅ **Barcode Scanning**: Camera-based scanning with ML Kit + manual entry
- ✅ **Security Monitoring**: Background checks every 2 seconds for tampering
- ✅ **UPI Payment**: QR code generation for instant payment
- ✅ **Security Verification**: Passkey-protected cart clearing

## Architecture

### Technology Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM (Model-View-ViewModel)
- **Bluetooth**: Android Bluetooth Classic (SPP)
- **Barcode**: ML Kit Barcode Scanning
- **QR Codes**: ZXing
- **Async**: Kotlin Coroutines + Flow

### Project Structure

```
app/src/main/java/com/anuj/myapplication/
├── data/
│   ├── Constants.kt          # App constants (ESP32 name, margins, UPI)
│   ├── Models.kt              # Data models (CartItem, OperationResult, etc.)
│   └── ProductData.kt         # Product catalog (weights, prices)
├── bluetooth/
│   └── BluetoothManager.kt    # Bluetooth connection management
├── repository/
│   ├── WeightSensorRepository.kt  # Weight reading logic
│   └── CartRepository.kt          # Cart management (core business logic)
├── viewmodel/
│   └── ShoppingViewModel.kt   # UI state & coordination
├── ui/
│   ├── screens/
│   │   ├── ShoppingScreen.kt      # Main shopping interface
│   │   ├── PaymentScreen.kt       # UPI payment with QR
│   │   ├── SecurityScreen.kt      # Admin verification
│   │   └── BarcodeScannerScreen.kt # Camera scanner
│   ├── navigation/
│   │   └── Screen.kt          # Navigation routes
│   └── theme/                 # Material theme
└── MainActivity.kt            # App entry point
```

## Business Logic Port

All Python logic from `core_smart_trolley.py` has been **exactly** preserved:

### Core Functions

| Python Function | Kotlin Implementation | Status |
|----------------|----------------------|--------|
| `read_weight()` | `WeightSensorRepository.readWeight()` | ✅ Identical algorithm |
| `add_to_cart()` | `CartRepository.addToCart()` | ✅ Same weight verification |
| `remove_one_weighted()` | `CartRepository.removeOneWeighted()` | ✅ Same logic flow |
| `verify_cart_weight()` | `CartRepository.verifyCartWeight()` | ✅ Same security checks |
| `monitor_weight()` | `ShoppingViewModel` background coroutine | ✅ Every 2 seconds |
| `finish_shopping()` | `ShoppingViewModel.finishShopping()` | ✅ Same UPI link format |
| `security_check()` | `CartRepository.securityCheck()` | ✅ Same passkey |

### Constants (Unchanged)

```kotlin
MARGIN = 20                    // Weight tolerance (grams)
SECURITY_PASSKEY = "1234"      // Admin passkey
MONITOR_INTERVAL_MS = 2000L    // Background monitoring interval
UPI_PA = "9975068503@kotak"    // Payment address
```

### Product Data (Unchanged)

```kotlin
PRODUCTS = mapOf(
    "8901030862243" to Product("Vim Bar", 10),
    "8901248701129" to Product("Zandu ultra power balm", 51),
    "8901719134852" to Product("Parle-G", 10),
    "8901399005169" to Product("Santoor 150gm", 67),
    "000022" to Product("Tur dal 500gm", 65),
    "8901399007811" to Product("Santoor 40gm", 10)
)

PRODUCT_WEIGHTS = mapOf(
    "8901030862243" to 60f,    // Vim Bar
    "8901248701129" to 18f,    // Zandu Balm
    "8901719134852" to 91f,    // Parle-G
    "8901399005169" to 140f,   // Santoor 150gm
    "000022" to 500f,          // Tur dal 500gm
    "8901399007811" to 39f     // Santoor 40gm
)
```

## ESP32 Setup

### Requirements

- ESP32 board with Bluetooth
- HX711 + Load cell (weight sensor)
- Arduino IDE

### Bluetooth Protocol

The ESP32 should send weight data via Bluetooth Serial (SPP) in one of these formats:

```
WEIGHT:123.45
```

or simply:

```
123.45
```

### Example ESP32 Code

```cpp
#include <BluetoothSerial.h>
#include <HX711.h>

BluetoothSerial SerialBT;
HX711 scale;

void setup() {
  SerialBT.begin("ESP32_TROLLEY");  // Must match Constants.ESP32_BT_NAME
  scale.begin(DOUT_PIN, SCK_PIN);
  scale.set_scale(CALIBRATION_FACTOR);
  scale.tare();
}

void loop() {
  if (scale.is_ready()) {
    float weight = scale.get_units();
    SerialBT.print("WEIGHT:");
    SerialBT.println(weight);
  }
  delay(100);
}
```

## Setup & Installation

### Prerequisites

- Android Studio Hedgehog or later
- Android device with API 24+ (Android 7.0+)
- ESP32 with weight sensor (paired via Bluetooth)

### Steps

1. **Clone/Open Project**
   ```bash
   # Open in Android Studio
   ```

2. **Configure ESP32**
   - Update `Constants.kt`:
     ```kotlin
     const val ESP32_BT_NAME = "YOUR_ESP32_NAME"
     ```

3. **Build & Run**
   - Connect Android device
   - Run from Android Studio

4. **Grant Permissions**
   - Bluetooth (BLUETOOTH_CONNECT, BLUETOOTH_SCAN)
   - Camera (for barcode scanning)
   - Location (required for Bluetooth on Android 12+)

5. **Pair ESP32**
   - Go to Android Settings → Bluetooth
   - Pair with ESP32 device

6. **Connect in App**
   - Open TrolleX app
   - Tap "Connect" button
   - Select ESP32 from paired devices

## Usage

### Shopping Flow

1. **Connect to ESP32**
   - Tap Connect button
   - Wait for "Connected to ESP32"

2. **Add Items**
   - Option A: Type barcode and tap "Add"
   - Option B: Tap camera icon to scan barcode
   - Place item in trolley
   - App verifies weight matches

3. **Remove Items**
   - Tap "Remove" button on item
   - Confirm removal dialog
   - Physically remove item from trolley
   - App verifies weight decrease

4. **Finish Shopping**
   - Tap "Finish Shopping"
   - View QR code on Payment screen
   - Scan with UPI app or tap "Open UPI App"

5. **Security Verification**
   - Go to Security screen
   - Security staff enters passkey (1234)
   - Checks payment confirmation checkbox
   - Tap "Verify" to clear cart

### Security Alerts

The app monitors weight every 2 seconds. If discrepancies are detected:

- **Extra weight**: "⚠️ Extra item added without scanning!"
- **Missing weight**: "⚠️ Item removed without scanning!"

Alerts appear as dialogs, just like the Python version.

## Customization

### Add New Products

Edit `ProductData.kt`:

```kotlin
val PRODUCTS = mapOf(
    "YOUR_BARCODE" to Product("YOUR_BARCODE", "Product Name", price),
    // ...
)

val PRODUCT_WEIGHTS = mapOf(
    "YOUR_BARCODE" to weightInGrams,
    // ...
)
```

### Change UPI Details

Edit `Constants.kt`:

```kotlin
const val UPI_PA = "your_upi_id@bank"
const val UPI_PN = "Your Name"
```

### Adjust Weight Tolerance

Edit `Constants.kt`:

```kotlin
const val MARGIN = 30  // Change from 20 to 30 grams tolerance
```

## Differences from Python Version

| Aspect | Python/Flask | Android/Kotlin |
|--------|-------------|----------------|
| **Platform** | Web (HTML/JS) | Native Android |
| **Communication** | HTTP (WiFi) | Bluetooth Classic |
| **UI** | HTML templates | Jetpack Compose |
| **State** | Global variables | StateFlow |
| **Async** | Threading | Coroutines |
| **Business Logic** | ✅ **100% Identical** | ✅ **100% Identical** |

## Known Issues & Limitations

1. **Bluetooth Range**: Limited to ~10 meters (vs WiFi's longer range)
2. **Android 12+**: Requires additional location permission for Bluetooth scanning
3. **Camera**: Requires device with working rear camera for barcode scanning
4. **Pairing**: ESP32 must be paired in Android settings before use

## Future Enhancements

- [ ] BLE (Bluetooth Low Energy) support for lower power consumption
- [ ] Multiple trolley support (connect to different ESP32 devices)
- [ ] Offline cart storage (persist cart if connection lost)
- [ ] Purchase history
- [ ] Receipt generation
- [ ] Admin dashboard

## Troubleshooting

### "Not connected to ESP32"
- Ensure ESP32 is powered on
- Check Bluetooth is enabled on phone
- Verify ESP32 is paired in Settings
- Try reconnecting from app

### "Weight mismatch" errors
- Recalibrate load cell on ESP32
- Adjust MARGIN in Constants.kt
- Ensure stable surface for trolley
- Check product weights in ProductData.kt

### Camera not working
- Grant camera permission in app settings
- Ensure good lighting
- Hold barcode steady in frame

### Security alerts triggering incorrectly
- Recalibrate weight sensor
- Check for vibrations affecting trolley
- Increase MARGIN tolerance if needed

## License

This project is a port of the original TrolleX Python application. Consult original repository for licensing.

## Credits

- Original Python/Flask implementation: anuj-45/TrolleX
- Android port: Native Kotlin implementation with Bluetooth
- ML Kit: Google
- ZXing: ZXing Project

---

**Note**: This is a direct port maintaining 100% business logic compatibility with the original Python implementation. All weight verification algorithms, security checks, and cart operations function identically.
