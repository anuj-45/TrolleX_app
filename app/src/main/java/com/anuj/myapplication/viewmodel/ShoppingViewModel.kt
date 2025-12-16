package com.anuj.myapplication.viewmodel

import android.app.Application
import android.bluetooth.BluetoothDevice
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anuj.myapplication.bluetooth.BluetoothManager
import com.anuj.myapplication.data.*
import com.anuj.myapplication.repository.CartRepository
import com.anuj.myapplication.repository.WeightSensorRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Main ViewModel for shopping screen
 * Manages UI state, Bluetooth connection, and business logic
 * Coordinates between BluetoothManager and CartRepository
 */
class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    
    private val TAG = "ShoppingViewModel"
    
    // Bluetooth manager
    private val bluetoothManager = BluetoothManager(application)
    
    // Repositories
    private val weightSensorRepository = WeightSensorRepository(bluetoothManager)
    private val cartRepository = CartRepository(weightSensorRepository)
    
    // Bluetooth connection state
    val connectionState = bluetoothManager.connectionState
    
    // Cart state
    val cart = cartRepository.cart
    
    // Status message
    private val _statusMessage = MutableStateFlow("System ready — scan first item")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()
    
    // Status type (ok, error, warning)
    private val _statusType = MutableStateFlow(StatusType.OK)
    val statusType: StateFlow<StatusType> = _statusType.asStateFlow()
    
    // Security alert
    private val _securityAlert = MutableStateFlow<SecurityAlert>(SecurityAlert.None)
    val securityAlert: StateFlow<SecurityAlert> = _securityAlert.asStateFlow()
    
    // Cart total
    val cartTotal: StateFlow<Int> = cart.map { cartRepository.cartTotal() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    
    // Current weight from ESP32
    private val _currentWeight = MutableStateFlow(0f)
    val currentWeight: StateFlow<Float> = _currentWeight.asStateFlow()

    // Background monitoring job
    private var monitorJob: Job? = null
    private var weightReadingJob: Job? = null

    init {
        // Check if ESP32 is already connected and start reading data
        viewModelScope.launch {
            checkExistingConnection()
        }
        // Start background weight monitoring (matches Python's monitor_weight())
        startWeightMonitoring()
    }
    
    /**
     * Check if ESP32 is already connected at hardware level
     */
    @Suppress("MissingPermission")
    private suspend fun checkExistingConnection() {
        val device = bluetoothManager.findESP32Device()
        if (device != null) {
            @Suppress("MissingPermission")
            Log.d(TAG, "[DEBUG] Found ESP32 device: ${device.name}")
            val result = bluetoothManager.connect(device)
            if (result.isSuccess) {
                _statusMessage.value = "Connected to ESP32"
                _statusType.value = StatusType.OK
                startContinuousWeightReading()
            }
        } else {
            _statusMessage.value = "ESP32 not paired. Please pair it first."
            _statusType.value = StatusType.ERROR
        }
    }

    /**
     * Start continuous weight reading from ESP32
     */
    private fun startContinuousWeightReading() {
        weightReadingJob = viewModelScope.launch {
            while (isActive && bluetoothManager.isConnected()) {
                try {
                    val weight = bluetoothManager.readWeightValue()
                    if (weight != null) {
                        _currentWeight.value = weight
                        Log.d(TAG, "[DEBUG] Current weight: %.2f g".format(weight))
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error reading weight", e)
                }
                delay(500) // Read every 500ms
            }
        }
    }

    /**
     * Get list of paired Bluetooth devices
     */
    fun getPairedDevices(): List<BluetoothDevice> {
        return bluetoothManager.getPairedDevices()
    }
    
    /**
     * Find and connect to ESP32 device
     */
    fun connectToESP32() {
        viewModelScope.launch {
            _statusMessage.value = "Searching for ESP32..."
            _statusType.value = StatusType.PROCESSING
            
            val device = bluetoothManager.findESP32Device()
            if (device == null) {
                _statusMessage.value = "ESP32 device not found. Please pair it first."
                _statusType.value = StatusType.ERROR
                return@launch
            }
            
            val result = bluetoothManager.connect(device)
            if (result.isSuccess) {
                _statusMessage.value = "Connected to ESP32"
                _statusType.value = StatusType.OK
            } else {
                _statusMessage.value = "Failed to connect: ${result.exceptionOrNull()?.message}"
                _statusType.value = StatusType.ERROR
            }
        }
    }
    
    /**
     * Connect to specific Bluetooth device
     */
    @Suppress("MissingPermission")
    fun connectToDevice(device: BluetoothDevice) {
        viewModelScope.launch {
            _statusMessage.value = "Connecting to ${device.name}..."
            _statusType.value = StatusType.PROCESSING
            
            val result = bluetoothManager.connect(device)
            if (result.isSuccess) {
                _statusMessage.value = "Connected to ${device.name}"
                _statusType.value = StatusType.OK
                startContinuousWeightReading()
            } else {
                _statusMessage.value = "Failed to connect: ${result.exceptionOrNull()?.message}"
                _statusType.value = StatusType.ERROR
            }
        }
    }
    
    /**
     * Disconnect from Bluetooth device
     */
    fun disconnect() {
        bluetoothManager.disconnect()
        _statusMessage.value = "Disconnected from ESP32"
        _statusType.value = StatusType.OK
    }
    
    /**
     * Scan barcode and add item to cart
     * Matches Flask /api/scan endpoint
     */
    fun scanBarcode(barcode: String) {
        if (!bluetoothManager.isConnected()) {
            _statusMessage.value = "Not connected to ESP32"
            _statusType.value = StatusType.ERROR
            return
        }
        
        viewModelScope.launch {
            _statusMessage.value = "Processing scan…"
            _statusType.value = StatusType.PROCESSING
            
            val result = cartRepository.addToCart(barcode)
            
            when (result) {
                is OperationResult.Success -> {
                    _statusMessage.value = result.message
                    _statusType.value = StatusType.OK
                }
                is OperationResult.Error -> {
                    _statusMessage.value = result.message
                    _statusType.value = StatusType.ERROR
                }
                is OperationResult.Processing -> {
                    _statusMessage.value = result.message
                    _statusType.value = StatusType.PROCESSING
                }
            }
        }
    }
    
    /**
     * Remove one item from cart
     * Matches Flask /api/remove-one endpoint
     */
    fun removeOneItem(barcode: String, itemName: String) {
        if (!bluetoothManager.isConnected()) {
            _statusMessage.value = "Not connected to ESP32"
            _statusType.value = StatusType.ERROR
            return
        }
        
        viewModelScope.launch {
            _statusMessage.value = "Please remove the item from trolley and wait…"
            _statusType.value = StatusType.PROCESSING
            
            val result = cartRepository.removeOneWeighted(barcode)
            
            when (result) {
                is OperationResult.Success -> {
                    _statusMessage.value = result.message
                    _statusType.value = StatusType.OK
                }
                is OperationResult.Error -> {
                    _statusMessage.value = result.message
                    _statusType.value = StatusType.ERROR
                }
                is OperationResult.Processing -> {
                    _statusMessage.value = result.message
                    _statusType.value = StatusType.PROCESSING
                }
            }
        }
    }
    
    /**
     * Generate payment information
     * Matches Python's finish_shopping()
     */
    fun finishShopping(): PaymentInfo? {
        val total = cartRepository.cartTotal()
        if (total == 0) {
            _statusMessage.value = "Cart is empty"
            _statusType.value = StatusType.ERROR
            return null
        }
        
        val upiLink = "upi://pay?pa=${Constants.UPI_PA}&pn=${Constants.UPI_PN}&am=$total&cu=${Constants.UPI_CURRENCY}"
        
        return PaymentInfo(
            total = total,
            upiLink = upiLink,
            items = cartRepository.getCartItems()
        )
    }
    
    /**
     * Security check with passkey
     * Matches Python's security_check()
     */
    fun securityCheck(passkey: String): Boolean {
        val result = cartRepository.securityCheck(passkey)
        return when (result) {
            is OperationResult.Success -> {
                _statusMessage.value = result.message
                _statusType.value = StatusType.OK
                true
            }
            is OperationResult.Error -> {
                _statusMessage.value = result.message
                _statusType.value = StatusType.ERROR
                false
            }
            else -> false
        }
    }
    
    /**
     * Background weight monitoring
     * EXACT port of Python's monitor_weight() and setInterval(() => fetch('/api/monitor'), 2000)
     */
    private fun startWeightMonitoring() {
        monitorJob = viewModelScope.launch {
            while (isActive) {
                delay(Constants.MONITOR_INTERVAL_MS)  // Every 2 seconds like Python
                
                if (bluetoothManager.isConnected() && cartRepository.isMonitorEnabled()) {
                    try {
                        val alert = cartRepository.verifyCartWeight()
                        if (alert !is SecurityAlert.None) {
                            _securityAlert.value = alert
                            Log.d(TAG, "[SECURITY ALERT] ${when(alert) {
                                is SecurityAlert.ExtraItemAdded -> alert.message
                                is SecurityAlert.ItemRemoved -> alert.message
                                else -> ""
                            }}")
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error during weight monitoring", e)
                    }
                }
            }
        }
    }
    
    /**
     * Clear security alert
     */
    fun clearSecurityAlert() {
        _securityAlert.value = SecurityAlert.None
    }
    
    /**
     * Get cart items
     */
    fun getCartItems(): List<CartItem> {
        return cartRepository.getCartItems()
    }
    
    override fun onCleared() {
        super.onCleared()
        monitorJob?.cancel()
        weightReadingJob?.cancel()
        bluetoothManager.cleanup()
    }
}

/**
 * Status types for UI feedback
 */
enum class StatusType {
    OK,
    ERROR,
    WARNING,
    PROCESSING
}
