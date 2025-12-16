package com.anuj.myapplication.data

/**
 * Product data ported from core_smart_trolley.py
 * PRODUCTS and PRODUCT_WEIGHTS dictionaries
 */

data class Product(
    val barcode: String,
    val name: String,
    val price: Int
)

/**
 * PRODUCT_WEIGHTS from Python
 */
val PRODUCT_WEIGHTS = mapOf(
    "8901030862243" to 60f,    // Vim Bar
    "8901248701129" to 18f,    // Zandu Balm
    "8901719134852" to 91f,    // Parle-G
    "8901399005169" to 140f,   // Santoor 150gm
    "000022" to 500f,          // Tur dal 500gm
    "8901399007811" to 39f     // Santoor 40gm
)

/**
 * PRODUCTS from Python
 */
val PRODUCTS = mapOf(
    "8901030862243" to Product("8901030862243", "Vim Bar", 10),
    "8901248701129" to Product("8901248701129", "Zandu ultra power balm", 51),
    "8901719134852" to Product("8901719134852", "Parle-G", 10),
    "8901399005169" to Product("8901399005169", "Santoor 150gm", 67),
    "000022" to Product("000022", "Tur dal 500gm", 65),
    "8901399007811" to Product("8901399007811", "Santoor 40gm", 10)
)
