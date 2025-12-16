# ESP32 Bluetooth Setup Guide for TrolleX App

## 📋 Overview
This guide explains how to set up the ESP32 with HX711 load cell for Bluetooth communication with the TrolleX Android app.

---

## 🔧 Hardware Requirements

### Components Needed:
1. **ESP32 Development Board** (any variant with Bluetooth Classic)
2. **HX711 Load Cell Amplifier Module**
3. **Load Cell** (any capacity: 1kg, 5kg, 10kg, etc.)
4. **Jumper Wires**
5. **USB Cable** (for programming ESP32)

---

## 🔌 Wiring Connections

### HX711 to ESP32:
```
HX711 Module    →    ESP32 Board
─────────────────────────────────
VCC             →    3.3V or 5V
GND             →    GND
DOUT (DT)       →    GPIO 2
CLK (SCK)       →    GPIO 4
```

### Load Cell to HX711:
```
Load Cell Wire  →    HX711 Terminal
────────────────────────────────────
Red             →    E+
Black           →    E-
White           →    A-
Green           →    A+
```

**Note:** Wire colors may vary by manufacturer. Refer to your load cell datasheet.

---

## 💻 ESP32 Programming

### Step 1: Install Arduino IDE
1. Download from: https://www.arduino.cc/en/software
2. Install and launch Arduino IDE

### Step 2: Install ESP32 Board Support
1. Go to **File → Preferences**
2. Add this URL to "Additional Board Manager URLs":
   ```
   https://raw.githubusercontent.com/espressif/arduino-esp32/gh-pages/package_esp32_index.json
   ```
3. Go to **Tools → Board → Boards Manager**
4. Search for "ESP32" and install **"esp32 by Espressif Systems"**

### Step 3: Install Required Libraries
1. Go to **Sketch → Include Library → Manage Libraries**
2. Search and install:
   - **HX711** (by Bogdan Necula)

### Step 4: Upload Code
1. Open `ESP32_Bluetooth_Weight_Sensor.ino`
2. Select your board: **Tools → Board → ESP32 Dev Module** (or your specific ESP32 board)
3. Select the correct COM port: **Tools → Port → COM[X]**
4. Click **Upload** button (→)

### Step 5: Verify Operation
1. Open **Serial Monitor** (Tools → Serial Monitor)
2. Set baud rate to **115200**
3. You should see:
   ```
   === ESP32 Bluetooth Weight Sensor ===
   ✅ Bluetooth Started - Device Name: ESP32
   ✅ HX711 Initialized
   ✅ Calibration factor applied: -101.88
   ⏳ Taring scale... (remove all weight)
   ✅ Scale tared successfully
   📡 Ready to send weight data via Bluetooth
   ```

---

## ⚖️ Calibration Guide

### Why Calibrate?
Each load cell is unique and requires calibration for accurate weight readings.

### Calibration Steps:

1. **Upload Default Code**
   - Use the provided calibration factor: `-101.88`

2. **Test with Known Weight**
   - Place a known weight (e.g., 100g or 500g) on the scale
   - Note the displayed weight in Serial Monitor

3. **Calculate New Calibration Factor**
   ```
   New Factor = Old Factor × (Known Weight / Displayed Weight)
   
   Example:
   - Known weight: 100g
   - Displayed weight: 95g
   - Old factor: -101.88
   - New factor: -101.88 × (100/95) = -107.24
   ```

4. **Update Code**
   - Change `CALIBRATION_FACTOR` in the Arduino sketch
   - Re-upload to ESP32

5. **Verify**
   - Test with multiple known weights
   - Fine-tune if necessary

---

## 📱 Android App Pairing

### Method 1: Automatic Pairing (Recommended)

1. **Power on ESP32** (via USB or battery)
2. **Open Android Settings → Bluetooth**
3. **Scan for Devices**
4. **Select "ESP32"** from the list
5. **Pair** (PIN: 1234 or no PIN required)
6. **Launch TrolleX App**
   - App will automatically detect and connect to ESP32
   - Status will show: "Connected to ESP32"

### Method 2: App-Initiated Pairing

1. **Ensure ESP32 is powered on**
2. **Launch TrolleX App**
3. **Tap "Connect to ESP32" button** (if connection fails)
4. **Select "ESP32"** from paired devices list
5. **Connection established!**

---

## 🔍 Troubleshooting

### Problem: No Weight Reading
**Possible Causes:**
- Incorrect HX711 wiring
- Loose connections
- Faulty load cell

**Solutions:**
1. Check all wire connections (DOUT → GPIO2, CLK → GPIO4)
2. Verify power supply (3.3V or 5V to HX711)
3. Test load cell with multimeter (should have ~1000Ω resistance between E+ and E-)

---

### Problem: Unstable/Jumping Readings
**Possible Causes:**
- Poor load cell mounting
- Electrical interference
- Loose wiring

**Solutions:**
1. Ensure load cell is firmly mounted
2. Keep wires away from motors/high-current devices
3. Add 100nF capacitor between VCC and GND on HX711
4. Increase averaging: Change `scale.get_units(5)` to `scale.get_units(10)`

---

### Problem: Negative Weight Readings
**Possible Causes:**
- Calibration factor has wrong sign
- A+/A- wires swapped

**Solutions:**
1. Change calibration factor sign: `-101.88` → `101.88`
2. Or swap A+ and A- wires on HX711

---

### Problem: Bluetooth Won't Connect
**Possible Causes:**
- ESP32 not paired in Android settings
- Bluetooth disabled on phone
- Wrong device name in app

**Solutions:**
1. Unpair and re-pair ESP32 in Android Bluetooth settings
2. Ensure Bluetooth is enabled on phone
3. Verify ESP32 name is "ESP32" (check `SerialBT.begin("ESP32")` in code)
4. Grant all Bluetooth permissions to TrolleX app

---

### Problem: Connection Drops Frequently
**Possible Causes:**
- Low battery/power supply
- Bluetooth interference
- Too far from phone

**Solutions:**
1. Use stable 5V power supply (not just USB from computer)
2. Keep ESP32 within 5-10 meters of phone
3. Avoid areas with many WiFi routers
4. Restart both ESP32 and phone

---

## 🧪 Testing Procedure

### 1. ESP32 Test (Without Phone)
```
✅ Power on ESP32
✅ Open Serial Monitor (115200 baud)
✅ Verify startup messages
✅ Place weight on scale
✅ Check weight readings appear (updating every 500ms)
```

### 2. Bluetooth Test
```
✅ Open Android Bluetooth settings
✅ Scan for devices
✅ Verify "ESP32" appears in list
✅ Pair with device
✅ Check "Paired" status
```

### 3. App Integration Test
```
✅ Launch TrolleX app
✅ Verify "Connected to ESP32" message
✅ Check current weight displays in app
✅ Place item on scale
✅ Verify weight updates in real-time
```

### 4. Full System Test
```
✅ Scan barcode of item
✅ Place item on scale
✅ Wait for "Item added successfully" message
✅ Verify cart total increases
✅ Remove item
✅ Tap remove button
✅ Verify weight decreases and cart updates
```

---

## 📊 Expected Data Format

### ESP32 → Android (Bluetooth Serial)
```
WEIGHT:123.45
WEIGHT:124.10
WEIGHT:123.89
```

### Parsing in Android:
- App reads line-by-line from Bluetooth
- Extracts number after "WEIGHT:"
- Updates UI with current weight

---

## 🔋 Power Consumption

| Mode | Current Draw | Battery Life (2000mAh) |
|------|--------------|------------------------|
| Active BT + Sensing | ~150mA | ~13 hours |
| Idle (BT on) | ~80mA | ~25 hours |
| Deep Sleep | ~10mA | ~200 hours |

**Recommendation:** Use 5V 2A power adapter for continuous operation.

---

## 🛡️ Security Notes

1. **Bluetooth Pairing:** Default PIN is 1234 (can be changed in ESP32 code)
2. **Range:** Bluetooth Classic has ~10m range (reduces security risks)
3. **Encryption:** Bluetooth Serial uses standard BT encryption
4. **Access:** Only paired devices can connect

---

## 📝 Code Modifications

### Change Bluetooth Name:
```cpp
// In ESP32 code:
SerialBT.begin("MyTrolley");  // Custom name

// In Android Constants.kt:
const val ESP32_BT_NAME = "MyTrolley"
```

### Change Data Transmission Rate:
```cpp
// In ESP32 loop():
delay(500);  // Change to 1000 for 1 second interval
```

### Add Tare Command (Optional):
```cpp
// In ESP32 loop():
if (SerialBT.available()) {
  String cmd = SerialBT.readStringUntil('\n');
  if (cmd == "TARE") {
    scale.tare();
    SerialBT.println("OK:TARED");
  }
}
```

---

## 🎯 Quick Start Checklist

- [ ] ESP32 board acquired
- [ ] HX711 module acquired
- [ ] Load cell acquired
- [ ] All wiring completed (DOUT→GPIO2, CLK→GPIO4)
- [ ] Arduino IDE installed
- [ ] ESP32 board support installed
- [ ] HX711 library installed
- [ ] Code uploaded to ESP32
- [ ] Calibration completed
- [ ] ESP32 paired with Android phone
- [ ] TrolleX app installed
- [ ] Bluetooth permissions granted
- [ ] Connection tested successfully

---

## 📞 Support

**Issues with Hardware:**
- Check wiring diagram above
- Test components individually
- Use multimeter to verify connections

**Issues with Software:**
- Check Serial Monitor output
- Verify library versions
- Re-upload code with "Erase All Flash" option

**Issues with App Connection:**
- Unpair and re-pair Bluetooth
- Restart both devices
- Check app permissions

---

## 🚀 Next Steps

Once ESP32 is connected:
1. Calibrate the scale with known weights
2. Test adding/removing items
3. Verify weight-based security system
4. Test payment flow
5. Enjoy your smart shopping experience!

---

**Document Version:** 1.0  
**Last Updated:** December 2025  
**Compatible With:** TrolleX App v1.0

