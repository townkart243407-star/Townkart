package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TownKartDao {

    // --- Users ---
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserByIdSync(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // --- Categories ---
    @Query("SELECT * FROM categories WHERE isEnabled = 1 ORDER BY displayOrder ASC")
    fun getActiveCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY displayOrder ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    // --- Products ---
    @Query("SELECT * FROM products ORDER BY id DESC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isAvailable = 1 ORDER BY id DESC")
    fun getAvailableProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun getProductById(id: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductByIdSync(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE categoryName = :category ORDER BY id DESC")
    fun getProductsByCategory(category: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isTrending = 1 AND isAvailable = 1 LIMIT 10")
    fun getTrendingProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isBestSeller = 1 AND isAvailable = 1 LIMIT 10")
    fun getBestSellerProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE dealsOffer = 1 AND isAvailable = 1 LIMIT 10")
    fun getDealsProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' OR categoryName LIKE '%' || :query || '%'")
    fun searchProducts(query: String): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("UPDATE products SET stock = :newStock, isAvailable = CASE WHEN :newStock > 0 THEN 1 ELSE 0 END WHERE id = :productId")
    suspend fun updateProductStock(productId: Long, newStock: Int)

    // --- Cart ---
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE productId = :productId")
    suspend fun getCartItemByProductId(productId: Long): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun deleteCartItem(productId: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // --- Addresses ---
    @Query("SELECT * FROM addresses WHERE userId = :userId ORDER BY id DESC")
    fun getAddressesForUser(userId: String): Flow<List<AddressEntity>>

    @Query("SELECT * FROM addresses WHERE id = :id")
    suspend fun getAddressById(id: Long): AddressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: AddressEntity): Long

    @Delete
    suspend fun deleteAddress(address: AddressEntity)

    // --- Coupons ---
    @Query("SELECT * FROM coupons WHERE isActive = 1")
    fun getActiveCoupons(): Flow<List<CouponEntity>>

    @Query("SELECT * FROM coupons")
    fun getAllCoupons(): Flow<List<CouponEntity>>

    @Query("SELECT * FROM coupons WHERE code = :code LIMIT 1")
    suspend fun getCouponByCode(code: String): CouponEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupon(coupon: CouponEntity)

    @Update
    suspend fun updateCoupon(coupon: CouponEntity)

    @Delete
    suspend fun deleteCoupon(coupon: CouponEntity)

    // --- Orders ---
    @Query("SELECT * FROM orders ORDER BY id DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY id DESC")
    fun getOrdersForCustomer(customerId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id")
    fun getOrderById(id: Long): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderByIdSync(id: Long): OrderEntity?

    @Query("SELECT * FROM orders WHERE orderStatus IN ('PLACED', 'CONFIRMED', 'PICKING') ORDER BY id ASC")
    fun getOrdersNeedingPicker(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE assignedPickerId = :pickerId ORDER BY id DESC")
    fun getOrdersForPicker(pickerId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE orderStatus IN ('PACKED', 'OUT_FOR_DELIVERY') ORDER BY id ASC")
    fun getOrdersNeedingDelivery(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE assignedDeliveryPartnerId = :partnerId ORDER BY id DESC")
    fun getOrdersForDeliveryPartner(partnerId: String): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("UPDATE orders SET orderStatus = :status WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Long, status: String)

    @Query("UPDATE orders SET assignedPickerId = :pickerId, assignedPickerName = :pickerName WHERE id = :orderId")
    suspend fun assignPickerToOrder(orderId: Long, pickerId: String, pickerName: String)

    @Query("UPDATE orders SET assignedDeliveryPartnerId = :partnerId, deliveryPartnerName = :partnerName, deliveryPartnerPhone = :phone WHERE id = :orderId")
    suspend fun assignDeliveryPartnerToOrder(orderId: Long, partnerId: String, partnerName: String, phone: String)

    // --- Order Items ---
    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun getOrderItems(orderId: Long): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getOrderItemsSync(orderId: Long): List<OrderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("UPDATE order_items SET isPicked = :isPicked WHERE id = :itemId")
    suspend fun updateItemPickedState(itemId: Long, isPicked: Boolean)

    // --- Banners ---
    @Query("SELECT * FROM banners WHERE isEnabled = 1")
    fun getActiveBanners(): Flow<List<BannerEntity>>

    @Query("SELECT * FROM banners")
    fun getAllBanners(): Flow<List<BannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanner(banner: BannerEntity)

    @Update
    suspend fun updateBanner(banner: BannerEntity)

    @Delete
    suspend fun deleteBanner(banner: BannerEntity)

    // --- Notifications ---
    @Query("SELECT * FROM notifications WHERE targetRole = :role OR targetRole = 'ALL' ORDER BY timestamp DESC")
    fun getNotificationsForRole(role: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE targetRole = :role")
    suspend fun markNotificationsRead(role: String)

    // --- Store Settings ---
    @Query("SELECT * FROM store_settings WHERE id = 1")
    fun getStoreSettings(): Flow<StoreSettingsEntity?>

    @Query("SELECT * FROM store_settings WHERE id = 1")
    suspend fun getStoreSettingsSync(): StoreSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateStoreSettings(settings: StoreSettingsEntity)

    // --- Partner Earnings ---
    @Query("SELECT * FROM partner_earnings WHERE partnerId = :partnerId ORDER BY timestamp DESC")
    fun getEarningsForPartner(partnerId: String): Flow<List<PartnerEarningEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartnerEarning(earning: PartnerEarningEntity)
}
