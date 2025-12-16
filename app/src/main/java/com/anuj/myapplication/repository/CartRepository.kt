package com.anuj.myapplication.repository

import android.util.Log
import com.anuj.myapplication.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

/**
 * Cart repository - Core business logic
 * Direct port of core_smart_trolley.py functions
 * Maintains EXACT same algorithms and logic flow
 */
class CartRepository(private val weightSensorRepository: WeightSensorRepository) {
    
    private val TAG = "CartRepository"
    
    // Cart state (matches Python: cart = {})
    private val _cart = MutableStateFlow<Map<String, CartItem>>(emptyMap())
    val cart: StateFlow<Map<String, CartItem>> = _cart.asStateFlow()
    
    // Processing flag (matches Python: processing_scan = False)
    private var processingScan = false
    
    // Monitor flag (matches Python: monitor_enabled = True)
    private var monitorEnabled = true
    
    /**
     * Calculate total expected weight
     * EXACT port of Python's total_expected_weight()
     */
    fun totalExpectedWeight(): Float {
        var total = 0f
        _cart.value.forEach { (barcode, item) ->
            PRODUCT_WEIGHTS[barcode]?.let { weight ->
                total += weight * item.quantity
            }
        }
        return total
    }
    
    /**
     * Calculate cart total price
     * Matches Python's cart_total()
     */
    fun cartTotal(): Int {
        return _cart.value.values.sumOf { it.quantity * it.price }
    }
    
    /**
     * Add item to cart with weight verification
     * EXACT port of Python's add_to_cart(barcode)
     */
    suspend fun addToCart(barcode: String): OperationResult {
        // Check if already processing (matches Python)
        if (processingScan) {
            return OperationResult.Error("PROCESSING", "Already processing another item")
        }
        
        processingScan = true
        monitorEnabled = false  // PAUSE MONITORING DURING SCAN
        
        try {
            Log.d(TAG, "[DEBUG] Scanned barcode: $barcode")
            
            // Check if barcode exists (matches Python)
            val product = PRODUCTS[barcode]
            if (product == null) {
                return OperationResult.Error(
                    "UNKNOWN_BARCODE",
                    "Barcode $barcode not found"
                )
            }
            
            val expectedItemWeight = PRODUCT_WEIGHTS[barcode] ?: 0f
            
            // Get stable baseline weight (EXACT Tkinter logic)
            Log.d(TAG, "[DEBUG] Waiting for stable baseline...")
            var stableEmpty = false
            val emptyStart = System.currentTimeMillis()
            
            // Check for stable baseline (6 seconds timeout)
            while (System.currentTimeMillis() - emptyStart < Constants.WEIGHT_STABILIZATION_TIMEOUT_MS) {
                val reading = weightSensorRepository.readWeight()
                val w = reading.weight
                val lastStable = weightSensorRepository.getLastStableWeight()
                
                if ((w in 0f..5f) || abs(w - lastStable) <= 3) {
                    stableEmpty = true
                    break
                }
                delay(Constants.WEIGHT_READ_INTERVAL_MS)
            }
            
            val weightBefore = weightSensorRepository.getLastStableWeight()
            Log.d(TAG, "[DEBUG] Weight before placing: %.2f g".format(weightBefore))
            
            // Wait for stable weight after placing item (EXACT Tkinter logic)
            val startTime = System.currentTimeMillis()
            val stableAfterValues = mutableListOf<Float>()
            
            while (System.currentTimeMillis() - startTime < Constants.WEIGHT_STABILIZATION_TIMEOUT_MS) {
                val reading = weightSensorRepository.readWeight()
                val w = reading.weight
                
                if (w > weightBefore + 5) {
                    stableAfterValues.add(w)
                }
                delay(800)  // Matches Python time.sleep(0.8)
            }
            
            val weightAfter = if (stableAfterValues.isNotEmpty()) {
                stableAfterValues.maxOrNull() ?: weightBefore
            } else {
                weightBefore
            }
            
            Log.d(TAG, "[DEBUG] Weight after placing: %.2f g".format(weightAfter))
            val diff = abs(weightAfter - weightBefore)
            Log.d(TAG, "[DEBUG] ΔWeight: %.2f g".format(diff))
            
            // Verify weight matches expected (matches Python logic)
            if (abs(diff - expectedItemWeight) <= Constants.MARGIN) {
                // Weight OK - add to cart
                val currentCart = _cart.value.toMutableMap()
                
                if (currentCart.containsKey(barcode)) {
                    // Increment quantity
                    val existingItem = currentCart[barcode]!!
                    currentCart[barcode] = existingItem.copy(quantity = existingItem.quantity + 1)
                } else {
                    // Add new item
                    currentCart[barcode] = CartItem(
                        barcode = barcode,
                        name = product.name,
                        quantity = 1,
                        price = product.price
                    )
                }
                
                _cart.value = currentCart
                
                // Update last stable weight
                val newStableWeight = weightSensorRepository.getLastStableWeight() + expectedItemWeight
                weightSensorRepository.setLastStableWeight(newStableWeight)
                
                val total = cartTotal()
                
                Log.d(TAG, "[DEBUG] ✅ Added ${product.name}, weight OK (%.2f g ≈ %.2f g)".format(diff, expectedItemWeight))
                Log.d(TAG, "[DEBUG] Updated total stable trolley weight: %.2f g".format(newStableWeight))
                
                return OperationResult.Success(
                    message = "${product.name} added successfully!",
                    barcode = barcode,
                    total = total
                )
            } else {
                // Weight mismatch
                return OperationResult.Error(
                    "WEIGHT_MISMATCH",
                    "Measured: %.1f g (Expected: %.1f g)".format(diff, expectedItemWeight)
                )
            }
            
        } finally {
            processingScan = false
            monitorEnabled = true  // RESUME MONITORING
            Log.d(TAG, "[DEBUG] Monitoring resumed")
        }
    }
    
    /**
     * Remove one item from cart with weight verification
     * EXACT port of Python's remove_one_weighted(barcode)
     */
    suspend fun removeOneWeighted(barcode: String): OperationResult {
        monitorEnabled = false  // PAUSE MONITORING
        
        try {
            val currentCart = _cart.value
            val item = currentCart[barcode]
            
            if (item == null || item.quantity <= 0) {
                return OperationResult.Error(
                    "NOT_IN_CART",
                    "Item not in cart"
                )
            }
            
            val expectedWeight = PRODUCT_WEIGHTS[barcode] ?: 0f
            
            // Weight before removal
            val before = weightSensorRepository.readWeight().weight
            Log.d(TAG, "[DEBUG] Weight before remove: %.2f g".format(before))
            
            Log.d(TAG, "[DEBUG] Remove item and wait...")
            delay(2500)  // Matches Python time.sleep(2.5)
            
            // Weight after removal
            val after = weightSensorRepository.readWeight().weight
            val drop = abs(before - after)
            Log.d(TAG, "[DEBUG] Weight after remove: %.2f g | Drop: %.2f g".format(after, drop))
            
            // Verify weight drop
            if (abs(drop - expectedWeight) <= Constants.MARGIN) {
                // Weight OK - remove from cart
                val updatedCart = currentCart.toMutableMap()
                val updatedQuantity = item.quantity - 1
                
                if (updatedQuantity == 0) {
                    updatedCart.remove(barcode)
                } else {
                    updatedCart[barcode] = item.copy(quantity = updatedQuantity)
                }
                
                _cart.value = updatedCart
                
                // Update last stable weight
                val newStableWeight = weightSensorRepository.getLastStableWeight() - expectedWeight
                weightSensorRepository.setLastStableWeight(newStableWeight)
                
                val total = cartTotal()
                
                Log.d(TAG, "[DEBUG] ✅ Removed ${item.name}, drop OK (%.2f g ≈ %.2f g)".format(drop, expectedWeight))
                Log.d(TAG, "[DEBUG] Updated total stable trolley weight: %.2f g".format(newStableWeight))
                
                return OperationResult.Success(
                    message = "Removed ${item.name}",
                    barcode = barcode,
                    total = total
                )
            } else {
                return OperationResult.Error(
                    "WEIGHT_NOT_DROPPED",
                    "Drop: %.1f g (Expected: %.1f g)".format(drop, expectedWeight)
                )
            }
            
        } finally {
            monitorEnabled = true  // RESUME MONITORING
            Log.d(TAG, "[DEBUG] Monitoring resumed")
        }
    }
    
    /**
     * Verify cart weight matches expected
     * EXACT port of Python's verify_cart_weight()
     */
    suspend fun verifyCartWeight(): SecurityAlert {
        if (!monitorEnabled) {
            return SecurityAlert.None  // Skip if scan active
        }
        
        val actual = weightSensorRepository.readWeight().weight
        val expected = totalExpectedWeight()
        
        return when {
            abs(actual - expected) <= Constants.MARGIN -> SecurityAlert.None
            actual > expected -> SecurityAlert.ExtraItemAdded()
            else -> SecurityAlert.ItemRemoved()
        }
    }
    
    /**
     * Get cart items as list
     */
    fun getCartItems(): List<CartItem> {
        return _cart.value.values.toList()
    }
    
    /**
     * Clear cart
     */
    fun clearCart() {
        _cart.value = emptyMap()
        weightSensorRepository.reset()
        Log.d(TAG, "[DEBUG] Cart cleared")
    }
    
    /**
     * Security check with passkey
     * EXACT port of Python's security_check(passkey)
     */
    fun securityCheck(passkey: String): OperationResult {
        return if (passkey == Constants.SECURITY_PASSKEY) {
            clearCart()
            OperationResult.Success("Payment verified. Cart cleared!")
        } else {
            OperationResult.Error("WRONG_PASSKEY", "Invalid passkey")
        }
    }
    
    /**
     * Get monitor enabled state
     */
    fun isMonitorEnabled(): Boolean = monitorEnabled
}
