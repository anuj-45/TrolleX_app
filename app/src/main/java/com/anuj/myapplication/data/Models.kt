package com.anuj.myapplication.data

/**
 * Data models for the TrolleX smart trolley app
 */

/**
 * Cart item model matching Python cart dictionary structure
 * Python: cart[barcode] = [name, qty, price]
 */
data class CartItem(
    val barcode: String,
    val name: String,
    val quantity: Int,
    val price: Int
) {
    val lineTotal: Int
        get() = quantity * price
}

/**
 * Weight reading result
 */
data class WeightReading(
    val weight: Float,
    val isStable: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Bluetooth connection state
 */
enum class BluetoothState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

/**
 * Operation result matching Python API response structure
 */
sealed class OperationResult {
    data class Success(
        val message: String,
        val barcode: String? = null,
        val total: Int? = null
    ) : OperationResult()
    
    data class Error(
        val error: String,
        val message: String
    ) : OperationResult()
    
    data class Processing(val message: String = "Processing...") : OperationResult()
}

/**
 * Alert types for security monitoring
 */
sealed class SecurityAlert {
    data class ExtraItemAdded(val message: String = "⚠️ Extra item added without scanning!") : SecurityAlert()
    data class ItemRemoved(val message: String = "⚠️ Item removed without scanning!") : SecurityAlert()
    object None : SecurityAlert()
}

/**
 * Payment information
 */
data class PaymentInfo(
    val total: Int,
    val upiLink: String,
    val items: List<CartItem>
)
