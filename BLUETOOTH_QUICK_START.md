# 🚀 Quick Start Guide - TrolleX Bluetooth Integration

## ⚡ 5-Minute Setup

### Step 1: Upload ESP32 Code (2 minutes)
1. Open `ESP32_Bluetooth_Weight_Sensor.ino` in Arduino IDE
2. Select Board: **Tools → Board → ESP32 Dev Module**
3. Select Port: **Tools → Port → COM[X]**
4. Click **Upload** (→)
5. Wait for "Done uploading"

### Step 2: Pair Bluetooth (1 minute)
1. Power on ESP32
2. On Android: **Settings → Bluetooth**
3. Scan and select **"ESP32"**
4. Pair (PIN: 1234 or auto-pair)

### Step 3: Launch App (30 seconds)
1. Install TrolleX app on Android
2. Grant Bluetooth permissions
3. Open app
4. See "Connected to ESP32" ✅

### Step 4: Test It! (1 minute)
1. Place weight on scale → see value update
2. Scan a barcode → item adds to cart
3. Remove item → cart updates
4. Done! 🎉

---

## 🔧 Hardware Connections

### Connect HX711 to ESP32:
```
HX711    →    ESP32
─────────────────────
VCC      →    3.3V
GND      →    GND
DOUT     →    GPIO 2
CLK      →    GPIO 4
```

### Connect Load Cell to HX711:
```
Load Cell    →    HX711
────────────────────────
Red          →    E+
Black        →    E-
White        →    A-
Green        →    A+
```

---

## 📱 What Changed?

### Code Changes:
✅ **Constants.kt** - Updated ESP32 name to "ESP32"  
✅ **ESP32 Arduino Code** - Created new Bluetooth sketch  
❌ **UI** - ZERO CHANGES (100% same buttons, colors, layout)  
❌ **Android App Logic** - NO CHANGES (already had Bluetooth support)

### Before (WiFi):
```cpp
WiFi.begin(ssid, password);
WebServer server(80);
server.send(200, "application/json", "{\"weight\":123.45}");
```

### After (Bluetooth):
```cpp
BluetoothSerial SerialBT;
SerialBT.begin("ESP32");
SerialBT.println("WEIGHT:123.45");
```

---

## ✨ Benefits of Bluetooth

| Feature | WiFi | Bluetooth |
|---------|------|-----------|
| **Setup** | Enter credentials | One-time pairing |
| **Range** | 50m | 10m |
| **Power** | 200mA | 150mA |
| **Connection** | Network dependent | Direct |
| **UI Changes** | ❌ None | ❌ None |

---

## 🔍 Troubleshooting

### ❌ "ESP32 not found"
→ Go to Android Settings → Bluetooth → Pair "ESP32" first

### ❌ "Connection failed"
→ Unpair and re-pair ESP32 in Bluetooth settings

### ❌ "No weight reading"
→ Check wiring: DOUT→GPIO2, CLK→GPIO4

### ❌ "Negative weight"
→ Change calibration factor sign: `-101.88` → `101.88`

### ❌ "Unstable readings"
→ Increase averaging in code: `get_units(5)` → `get_units(10)`

---

## 📊 How It Works

```
ESP32 (Load Cell)
      ↓ Bluetooth
   Android App
      ↓ Display
   Same UI ✅
```

1. ESP32 reads weight from HX711
2. Sends `WEIGHT:123.45` via Bluetooth
3. Android parses and displays
4. UI shows real-time weight
5. All features work identically

---

## 📚 Full Documentation

- **ESP32_Bluetooth_Weight_Sensor.ino** - Arduino code
- **ESP32_BLUETOOTH_SETUP.md** - Detailed setup guide
- **CODE_CHANGES_SUMMARY.md** - Technical details

---

## ✅ Success Checklist

- [ ] ESP32 code uploaded
- [ ] Wiring completed (GPIO2, GPIO4)
- [ ] ESP32 paired with phone
- [ ] TrolleX app installed
- [ ] Bluetooth permissions granted
- [ ] App shows "Connected to ESP32"
- [ ] Weight updates in real-time
- [ ] Barcode scanning works
- [ ] Items add/remove correctly

---

## 🎯 That's It!

Your app now uses **Bluetooth** instead of WiFi, with:
- ✅ Same UI (100%)
- ✅ Same features (100%)
- ✅ Same functionality (100%)
- ✅ Simpler setup
- ✅ Better reliability
- ✅ Lower power consumption

**No learning curve for users - everything looks and works exactly the same!**

---

**Questions?** Check the detailed guides:
- Hardware issues → `ESP32_BLUETOOTH_SETUP.md`
- Code details → `CODE_CHANGES_SUMMARY.md`
- ESP32 programming → `ESP32_Bluetooth_Weight_Sensor.ino`

**Ready to go? Upload the ESP32 code and you're done!** 🚀

