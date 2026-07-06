package com.example.data

import kotlinx.coroutines.flow.Flow

class ProductRepository(
    private val productDao: ProductDao,
    private val couponDao: CouponDao
) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allPrices: Flow<List<StorePrice>> = productDao.getAllPrices()
    val allCoupons: Flow<List<Coupon>> = couponDao.getAllCoupons()

    fun getPricesForProduct(productId: Long): Flow<List<StorePrice>> {
        return productDao.getPricesForProduct(productId)
    }

    suspend fun insertProduct(product: Product): Long {
        return productDao.insertProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        // Delete associated prices first
        productDao.deletePricesForProduct(product.id)
        productDao.deleteProduct(product)
    }

    suspend fun insertPrice(price: StorePrice): Long {
        return productDao.insertPrice(price)
    }

    suspend fun deletePricesForProduct(productId: Long) {
        productDao.deletePricesForProduct(productId)
    }

    fun getCouponsForStore(storeName: String): Flow<List<Coupon>> {
        return couponDao.getCouponsForStore(storeName)
    }

    suspend fun insertCoupon(coupon: Coupon): Long {
        return couponDao.insertCoupon(coupon)
    }

    suspend fun deleteCoupon(coupon: Coupon) {
        couponDao.deleteCoupon(coupon)
    }
}
