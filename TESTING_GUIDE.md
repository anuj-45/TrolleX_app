# Testing Guide - ESP32 Weight Reading Feature

## ✅ Implementation Complete

The Bluetooth ESP32 weight reading feature has been successfully implemented and is ready for testing.

---

## 🧪 Quick Start Testing

### **Step 1: Prerequisites**

Before testing, ensure:

1. **ESP32 Setup:**
   - ✅ ESP32 is powered on
   - ✅ ESP32 Bluetooth is enabled
   - ✅ ESP32 is sending weight data via Serial Bluetooth

2. **Android Device Setup:**
   - ✅ Android device has Bluetooth enabled
   - ✅ ESP32 is paired in Settings → Bluetooth
   - ✅ Bluetooth permissions granted to the app

---

### **Step 2: Pair ESP32 (One-time)**

1. Open **Android Settings**
2. Go to **Bluetooth**
3. Scan for devices
4. Find and pair with your ESP32 device (name should contain "ESP32")
5. Note: You only need to do this once

---

### **Step 3: Launch App**

1. Open TrolleX app
2. App will automatically connect to paired ESP32
3. Look for the connection status card at the top

**Expected Result:**
```
┌─────────────────────────────────────────┐
│ 🔵 Connected to ESP32    [Disconnect]   │
│ ─────────────────────────────────────── │
│ ⚖️ Current Weight:              0.0 g   │
└─────────────────────────────────────────┘
```

---

### **Step 4: Test Weight Reading**

1. **Place an item on the trolley**
   - Weight should update within 500ms
   - Display should show the new weight value

2. **Add more items**
   - Weight should increase
   - Updates should be smooth and continuous

3. **Remove items**
   - Weight should decrease
   - Display should update in real-time

**Expected Behavior:**
- ✅ Weight updates every 500 milliseconds
- ✅ Display shows format: `XXX.X g`
- ✅ No lag or freezing
- ✅ Accurate weight readings from ESP32

---

### **Step 5: Test Connection Stability**

1. **Walk away from ESP32**
   - App should detect disconnection
   - Status should change to "Connection Error"

2. **Walk back to ESP32**
   - May need to restart app to reconnect
   - Or use "Connect" button if available

3. **Turn off ESP32**
   - App should show disconnected status
   - No crashes should occur

---

## 📊 What to Monitor

### **In Logcat (Android Studio):**

Filter by these tags:
- `ShoppingViewModel` - Weight updates and app logic
- `BluetoothManager` - Connection status and data reading
- `WeightSensorRepository` - Weight processing

**Look for these logs:**
```
[DEBUG] Found ESP32 device: ESP32-XXXX
[DEBUG] ✅ Connected to ESP32
[DEBUG] Current weight: 250.5 g
[DEBUG] Parsed weight: 250.5 g
```

---

## 🐛 Common Issues & Solutions

### **Issue: "ESP32 not paired" message**

**Cause:** ESP32 not paired in Android settings

**Solution:**
1. Go to Android Settings → Bluetooth
2. Pair with ESP32 device
3. Restart app

---

### **Issue: Weight shows 0.0 g always**

**Possible Causes:**
- ESP32 not sending data
- Wrong data format from ESP32
- Connection not fully established

**Solution:**
1. Check ESP32 Serial Monitor - is it sending data?
2. Verify data format matches one of:
   - `WEIGHT:250.5`
   - `250.5`
   - `{"weight":250.5}`
3. Check Logcat for "Raw Bluetooth data:" messages

---

### **Issue: Connection keeps dropping**

**Possible Causes:**
- ESP32 out of range
- Bluetooth interference
- ESP32 power issues

**Solution:**
1. Move closer to ESP32
2. Check ESP32 power supply is stable
3. Reduce other Bluetooth devices nearby
4. Check Logcat for error messages

---

### **Issue: App crashes on launch**

**Possible Causes:**
- Missing Bluetooth permissions
- BluetoothAdapter null

**Solution:**
1. Grant all Bluetooth permissions in app settings
2. Ensure Bluetooth is enabled on device
3. Check Logcat for crash logs

---

## 📱 Expected UI Behavior

### **On Connection Success:**
- ✅ Green tinted connection card
- ✅ "Connected to ESP32" text
- ✅ Weight display visible
- ✅ Real-time weight updates

### **On Connection Failure:**
- ❌ Red tinted connection card
- ❌ "Connection Error" text
- ❌ No weight display
- ❌ "Connect" button available

### **During Weight Reading:**
- 🔄 Weight value updates smoothly
- 🔄 No UI freezing or lag
- 🔄 Format: `1234.5 g` (1 decimal place)

---

## 🔧 ESP32 Code Requirements

Your ESP32 should send weight data via Bluetooth Serial like this:

### **Option 1: Simple Format (Recommended)**
```cpp
Serial.println("WEIGHT:250.5");
delay(500);
```

### **Option 2: Plain Number**
```cpp
Serial.println(250.5);
delay(500);
```

### **Option 3: JSON Format**
```cpp
Serial.println("{\"weight\":250.5}");
delay(500);
```

**Important:**
- Send data every 500ms or faster
- Use newline (`\n`) at the end of each message
- Weight should be in grams

---

## ✅ Test Checklist

Use this checklist to verify all features:

- [ ] ESP32 paired in Android Bluetooth settings
- [ ] App launches without crashes
- [ ] App auto-connects to ESP32
- [ ] Connection status shows "Connected to ESP32"
- [ ] Weight display is visible
- [ ] Weight shows 0.0 g when trolley is empty
- [ ] Weight increases when adding items
- [ ] Weight decreases when removing items
- [ ] Weight updates within 500ms
- [ ] No lag or UI freezing
- [ ] App handles disconnection gracefully
- [ ] App logs appear in Logcat
- [ ] Can scan barcodes while weight updates
- [ ] Can add items to cart
- [ ] Cart total calculates correctly

---

## 📈 Performance Benchmarks

**Expected Performance:**
- **Weight Update Frequency:** 2 updates per second (500ms)
- **Connection Time:** < 2 seconds
- **UI Response Time:** Instant (no lag)
- **Memory Usage:** < 50MB additional
- **Battery Impact:** Minimal (Bluetooth always on anyway)

---

## 🎯 Success Criteria

The implementation is successful if:

1. ✅ App connects to ESP32 automatically on launch
2. ✅ Weight updates are visible in real-time
3. ✅ Weight values are accurate (match ESP32 readings)
4. ✅ UI remains responsive during weight reading
5. ✅ No crashes or errors in normal operation
6. ✅ Connection is stable for extended periods
7. ✅ App handles disconnection without crashing

---

## 📞 Need Help?

If you encounter issues:

1. **Check Logcat first** - Most issues show clear error messages
2. **Verify ESP32 is sending data** - Use Serial Monitor
3. **Check Bluetooth pairing** - Re-pair if needed
4. **Review BLUETOOTH_IMPLEMENTATION.md** - Detailed technical info

---

## 🚀 Next Testing Phase

After basic testing is successful, test these scenarios:

1. **Long-term stability** - Leave app running for 30+ minutes
2. **Heavy weight** - Test with maximum expected load
3. **Rapid changes** - Add/remove items quickly
4. **Distance test** - How far can you be from ESP32?
5. **Multiple items** - Add 10+ items and verify weight tracking
6. **Edge cases** - What happens if ESP32 restarts?

---

**Happy Testing! 🎉**

Last Updated: December 14, 2025

