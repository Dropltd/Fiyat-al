package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Product::class, StorePrice::class, Coupon::class], version = 1, exportSchema = false)
abstract class ProductDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun couponDao(): CouponDao

    companion object {
        @Volatile
        private var INSTANCE: ProductDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): ProductDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ProductDatabase::class.java,
                    "product_database"
                )
                .addCallback(ProductDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class ProductDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.productDao(), database.couponDao())
                }
            }
        }

        suspend fun populateDatabase(productDao: ProductDao, couponDao: CouponDao) {
            // Pre-populate Products
            val p1 = productDao.insertProduct(Product(name = "Nutella Kakao Kreması 400g", category = "Gıda", description = "Kahvaltıların vazgeçilmezi lezzetli fındık kreması."))
            val p2 = productDao.insertProduct(Product(name = "Sütaş Süt Yarım Yağlı 1L", category = "Süt & Kahvaltılık", description = "Taze ve sağlıklı Sütaş yarım yağlı pastörize süt."))
            val p3 = productDao.insertProduct(Product(name = "Ariel Parlak Renkler Toz Deterjan 5kg", category = "Temizlik", description = "Renkli çamaşırlar için derinlemesine temizlik sağlayan toz deterjan."))
            val p4 = productDao.insertProduct(Product(name = "Xiaomi Smart Band 8 Aktif", category = "Elektronik", description = "Şık tasarımlı, spor ve sağlık takibi yapan akıllı bileklik."))
            val p5 = productDao.insertProduct(Product(name = "Sırma Doğal Kaynak Suyu 5L", category = "İçecek", description = "Temiz ve ferahlatıcı doğal kaynak içme suyu."))

            // Pre-populate Prices
            // Nutella Prices
            productDao.insertPrice(StorePrice(productId = p1, storeName = "Migros", price = 89.90))
            productDao.insertPrice(StorePrice(productId = p1, storeName = "CarrefourSA", price = 92.50))
            productDao.insertPrice(StorePrice(productId = p1, storeName = "Trendyol", price = 84.90))
            productDao.insertPrice(StorePrice(productId = p1, storeName = "A101", price = 88.00))

            // Sütaş Süt Prices
            productDao.insertPrice(StorePrice(productId = p2, storeName = "Migros", price = 32.50))
            productDao.insertPrice(StorePrice(productId = p2, storeName = "CarrefourSA", price = 31.90))
            productDao.insertPrice(StorePrice(productId = p2, storeName = "A101", price = 29.50))
            productDao.insertPrice(StorePrice(productId = p2, storeName = "BİM", price = 29.50))

            // Ariel 5kg
            productDao.insertPrice(StorePrice(productId = p3, storeName = "Trendyol", price = 249.90))
            productDao.insertPrice(StorePrice(productId = p3, storeName = "Hepsiburada", price = 239.00))
            productDao.insertPrice(StorePrice(productId = p3, storeName = "Amazon", price = 224.50))
            productDao.insertPrice(StorePrice(productId = p3, storeName = "Migros", price = 269.90))

            // Xiaomi Smart Band 8
            productDao.insertPrice(StorePrice(productId = p4, storeName = "Hepsiburada", price = 949.00))
            productDao.insertPrice(StorePrice(productId = p4, storeName = "Amazon", price = 899.00))
            productDao.insertPrice(StorePrice(productId = p4, storeName = "Trendyol", price = 920.00))

            // Sırma 5L
            productDao.insertPrice(StorePrice(productId = p5, storeName = "Migros", price = 19.50))
            productDao.insertPrice(StorePrice(productId = p5, storeName = "CarrefourSA", price = 18.90))
            productDao.insertPrice(StorePrice(productId = p5, storeName = "Getir", price = 24.50))

            // Pre-populate Coupons
            couponDao.insertCoupon(Coupon(storeName = "Trendyol", code = "TREND50", discountValue = 50.0, isPercent = false, minPurchase = 300.0, description = "300 TL ve üzeri alışverişlerde geçerli 50 TL indirim."))
            couponDao.insertCoupon(Coupon(storeName = "Trendyol", code = "COKNET20", discountValue = 20.0, isPercent = true, minPurchase = 150.0, description = "150 TL üzeri sepetinizde %20 anında indirim."))
            couponDao.insertCoupon(Coupon(storeName = "Amazon", code = "AMAZON80", discountValue = 80.0, isPercent = false, minPurchase = 500.0, description = "500 TL üzeri alışverişinizde geçerli 80 TL indirim."))
            couponDao.insertCoupon(Coupon(storeName = "Amazon", code = "TEKNO10", discountValue = 10.0, isPercent = true, minPurchase = 100.0, description = "Seçili teknoloji ürünlerinde ekstra %10 indirim."))
            couponDao.insertCoupon(Coupon(storeName = "Hepsiburada", code = "HEPSI100", discountValue = 100.0, isPercent = false, minPurchase = 600.0, description = "600 TL üzerine 100 TL indirim."))
            couponDao.insertCoupon(Coupon(storeName = "Migros", code = "MIGROS30", discountValue = 30.0, isPercent = false, minPurchase = 200.0, description = "200 TL ve üzeri siparişlerde geçerli 30 TL indirim."))
            couponDao.insertCoupon(Coupon(storeName = "Migros", code = "SENLIK15", discountValue = 15.0, isPercent = true, minPurchase = 250.0, description = "Sepetinizde geçerli %15 indirim."))
            couponDao.insertCoupon(Coupon(storeName = "CarrefourSA", code = "CRF40", discountValue = 40.0, isPercent = false, minPurchase = 250.0, description = "250 TL ve üzeri alışverişlerde geçerli 40 TL indirim."))
        }
    }
}
