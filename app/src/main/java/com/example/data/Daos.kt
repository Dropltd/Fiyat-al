package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product): Long

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: Long): Product?

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("SELECT * FROM store_prices WHERE productId = :productId ORDER BY price ASC")
    fun getPricesForProduct(productId: Long): Flow<List<StorePrice>>

    @Query("SELECT * FROM store_prices ORDER BY price ASC")
    fun getAllPrices(): Flow<List<StorePrice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrice(price: StorePrice): Long

    @Query("DELETE FROM store_prices WHERE productId = :productId")
    suspend fun deletePricesForProduct(productId: Long)
}

@Dao
interface CouponDao {
    @Query("SELECT * FROM coupons ORDER BY storeName ASC, discountValue DESC")
    fun getAllCoupons(): Flow<List<Coupon>>

    @Query("SELECT * FROM coupons WHERE storeName = :storeName")
    fun getCouponsForStore(storeName: String): Flow<List<Coupon>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupon(coupon: Coupon): Long

    @Delete
    suspend fun deleteCoupon(coupon: Coupon)
}
