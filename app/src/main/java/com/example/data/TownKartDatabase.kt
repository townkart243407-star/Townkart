package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        AddressEntity::class,
        CouponEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        BannerEntity::class,
        NotificationEntity::class,
        StoreSettingsEntity::class,
        PartnerEarningEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TownKartDatabase : RoomDatabase() {

    abstract fun townKartDao(): TownKartDao

    companion object {
        @Volatile
        private var INSTANCE: TownKartDatabase? = null

        fun getInstance(context: Context): TownKartDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TownKartDatabase::class.java,
                    "townkart_database"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed initial data asynchronously on first creation
                        CoroutineScope(Dispatchers.IO).launch {
                            getInstance(context).seedInitialData()
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()

                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun seedInitialData() {
        val dao = townKartDao()
        // Insert Users
        TownKartDatabaseSeed.seedUsers.forEach { dao.insertUser(it) }
        // Insert Addresses
        TownKartDatabaseSeed.seedAddresses.forEach { dao.insertAddress(it) }
        // Insert Categories
        TownKartDatabaseSeed.seedCategories.forEach { dao.insertCategory(it) }
        // Insert Products
        dao.insertProducts(TownKartDatabaseSeed.seedProducts)
        // Insert Banners
        TownKartDatabaseSeed.seedBanners.forEach { dao.insertBanner(it) }
        // Insert Coupons
        TownKartDatabaseSeed.seedCoupons.forEach { dao.insertCoupon(it) }
        // Insert Notifications
        TownKartDatabaseSeed.seedNotifications.forEach { dao.insertNotification(it) }
        // Insert Store Settings
        dao.insertOrUpdateStoreSettings(TownKartDatabaseSeed.seedStoreSettings)
    }
}
