package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val imageUrl: String = "",
    val description: String = ""
)

@Entity(tableName = "store_prices")
data class StorePrice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val storeName: String, // e.g. Trendyol, Hepsiburada, Amazon, Migros, Carrefour, Getir
    val price: Double,
    val productUrl: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storeName: String,
    val code: String,
    val discountValue: Double,
    val isPercent: Boolean, // true for % discount, false for direct TRY discount
    val minPurchase: Double = 0.0,
    val description: String = "",
    val expiryDate: String = "Süresiz"
)
