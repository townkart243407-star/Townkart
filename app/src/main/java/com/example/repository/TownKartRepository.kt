package com.example.repository

import com.example.data.*
import kotlinx.coroutines.flow.Flow

class TownKartRepository(private val dao: TownKartDao) {

    // --- Users ---
    fun getUserById(userId: String): Flow<UserEntity?> = dao.getUserById(userId)
    suspend fun getUserByIdSync(userId: String): UserEntity? = dao.getUserByIdSync(userId)
    fun getUsersByRole(role: String): Flow<List<UserEntity>> = dao.getUsersByRole(role)
    suspend fun saveUser(user: UserEntity) = dao.insertUser(user)

    // --- Categories ---
    val activeCategories: Flow<List<CategoryEntity>> = dao.getActiveCategories()
    val allCategories: Flow<List<CategoryEntity>> = dao.getAllCategories()
    suspend fun saveCategory(category: CategoryEntity) = dao.insertCategory(category)
    suspend fun updateCategory(category: CategoryEntity) = dao.updateCategory(category)
    suspend fun deleteCategory(category: CategoryEntity) = dao.deleteCategory(category)

    // --- Products ---
    val allProducts: Flow<List<ProductEntity>> = dao.getAllProducts()
    val availableProducts: Flow<List<ProductEntity>> = dao.getAvailableProducts()
    val trendingProducts: Flow<List<ProductEntity>> = dao.getTrendingProducts()
    val bestSellerProducts: Flow<List<ProductEntity>> = dao.getBestSellerProducts()
    val dealsProducts: Flow<List<ProductEntity>> = dao.getDealsProducts()

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> = dao.getProductsByCategory(category)
    fun getProductById(id: Long): Flow<ProductEntity?> = dao.getProductById(id)
    suspend fun getProductByIdSync(id: Long): ProductEntity? = dao.getProductByIdSync(id)
    fun searchProducts(query: String): Flow<List<ProductEntity>> = dao.searchProducts(query)

    suspend fun saveProduct(product: ProductEntity): Long = dao.insertProduct(product)
    suspend fun updateProduct(product: ProductEntity) = dao.updateProduct(product)
    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)
    suspend fun updateStock(productId: Long, stock: Int) = dao.updateProductStock(productId, stock)

    // --- Cart ---
    val cartItems: Flow<List<CartItemEntity>> = dao.getCartItems()

    suspend fun addToCart(productId: Long) {
        val existing = dao.getCartItemByProductId(productId)
        if (existing != null) {
            dao.insertCartItem(existing.copy(quantity = existing.quantity + 1))
        } else {
            dao.insertCartItem(CartItemEntity(productId = productId, quantity = 1))
        }
    }

    suspend fun updateCartQuantity(productId: Long, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteCartItem(productId)
        } else {
            dao.insertCartItem(CartItemEntity(productId = productId, quantity = quantity))
        }
    }

    suspend fun removeFromCart(productId: Long) = dao.deleteCartItem(productId)
    suspend fun clearCart() = dao.clearCart()

    // --- Addresses ---
    fun getAddressesForUser(userId: String): Flow<List<AddressEntity>> = dao.getAddressesForUser(userId)
    suspend fun getAddressById(id: Long): AddressEntity? = dao.getAddressById(id)
    suspend fun saveAddress(address: AddressEntity): Long = dao.insertAddress(address)
    suspend fun deleteAddress(address: AddressEntity) = dao.deleteAddress(address)

    // --- Coupons ---
    val activeCoupons: Flow<List<CouponEntity>> = dao.getActiveCoupons()
    val allCoupons: Flow<List<CouponEntity>> = dao.getAllCoupons()
    suspend fun getCouponByCode(code: String): CouponEntity? = dao.getCouponByCode(code)
    suspend fun saveCoupon(coupon: CouponEntity) = dao.insertCoupon(coupon)
    suspend fun updateCoupon(coupon: CouponEntity) = dao.updateCoupon(coupon)
    suspend fun deleteCoupon(coupon: CouponEntity) = dao.deleteCoupon(coupon)

    // --- Orders ---
    val allOrders: Flow<List<OrderEntity>> = dao.getAllOrders()
    fun getOrdersForCustomer(customerId: String): Flow<List<OrderEntity>> = dao.getOrdersForCustomer(customerId)
    fun getOrderById(id: Long): Flow<OrderEntity?> = dao.getOrderById(id)
    suspend fun getOrderByIdSync(id: Long): OrderEntity? = dao.getOrderByIdSync(id)
    suspend fun updateOrder(order: OrderEntity) = dao.updateOrder(order)

    val ordersNeedingPicker: Flow<List<OrderEntity>> = dao.getOrdersNeedingPicker()
    fun getOrdersForPicker(pickerId: String): Flow<List<OrderEntity>> = dao.getOrdersForPicker(pickerId)

    val ordersNeedingDelivery: Flow<List<OrderEntity>> = dao.getOrdersNeedingDelivery()
    fun getOrdersForDeliveryPartner(partnerId: String): Flow<List<OrderEntity>> = dao.getOrdersForDeliveryPartner(partnerId)

    suspend fun placeOrder(
        order: OrderEntity,
        items: List<OrderItemEntity>
    ): Long {
        val orderId = dao.insertOrder(order)
        val itemsWithId = items.map { it.copy(orderId = orderId) }
        dao.insertOrderItems(itemsWithId)

        // Automatically reduce inventory stock for each product
        items.forEach { item ->
            val product = dao.getProductByIdSync(item.productId)
            if (product != null) {
                val newStock = (product.stock - item.quantity).coerceAtLeast(0)
                dao.updateProductStock(product.id, newStock)
            }
        }

        // Send Notification to Customer and Admin
        dao.insertNotification(
            NotificationEntity(
                targetRole = "CUSTOMER",
                title = "Order Placed Successfully! 🎉",
                message = "Order #${order.orderNumber} placed for ₹${order.grandTotal}. Delivery in ~${order.estimatedDeliveryMinutes} mins."
            )
        )
        dao.insertNotification(
            NotificationEntity(
                targetRole = "ADMIN",
                title = "New Live Order Received!",
                message = "New order #${order.orderNumber} for ₹${order.grandTotal} by ${order.customerName}."
            )
        )

        // Clear cart after placing order
        dao.clearCart()
        return orderId
    }

    suspend fun updateOrderStatus(orderId: Long, status: String) {
        dao.updateOrderStatus(orderId, status)
        val order = dao.getOrderByIdSync(orderId)
        if (order != null) {
            val statusMsg = when (status) {
                "CONFIRMED" -> "Order #${order.orderNumber} confirmed by store! Store team preparing items."
                "PICKING" -> "Picker started assembling your items for #${order.orderNumber}."
                "PACKED" -> "Order #${order.orderNumber} packed and ready for pickup!"
                "OUT_FOR_DELIVERY" -> "Rider ${order.deliveryPartnerName} is out for delivery with your order #${order.orderNumber}!"
                "DELIVERED" -> "Order #${order.orderNumber} delivered! Enjoy your meal & essentials."
                "CANCELLED" -> "Order #${order.orderNumber} was cancelled."
                else -> "Status update for #${order.orderNumber}: $status"
            }
            dao.insertNotification(
                NotificationEntity(
                    targetRole = "CUSTOMER",
                    title = "Order Update: $status",
                    message = statusMsg
                )
            )
        }
    }

    suspend fun assignPicker(orderId: Long, pickerId: String, pickerName: String) {
        dao.assignPickerToOrder(orderId, pickerId, pickerName)
        dao.updateOrderStatus(orderId, "PICKING")
        val order = dao.getOrderByIdSync(orderId)
        dao.insertNotification(
            NotificationEntity(
                targetRole = "PICKER",
                title = "New Picking Task Assigned",
                message = "Order #${order?.orderNumber ?: orderId} assigned to you for picking."
            )
        )
    }

    suspend fun assignDeliveryPartner(orderId: Long, partnerId: String, partnerName: String, phone: String) {
        dao.assignDeliveryPartnerToOrder(orderId, partnerId, partnerName, phone)
        val order = dao.getOrderByIdSync(orderId)
        dao.insertNotification(
            NotificationEntity(
                targetRole = "DELIVERY_PARTNER",
                title = "New Delivery Order Assigned!",
                message = "Order #${order?.orderNumber ?: orderId} ready for delivery pickup."
            )
        )
    }

    // --- Order Items ---
    fun getOrderItems(orderId: Long): Flow<List<OrderItemEntity>> = dao.getOrderItems(orderId)
    suspend fun updateItemPickedState(itemId: Long, isPicked: Boolean) = dao.updateItemPickedState(itemId, isPicked)

    // --- Banners ---
    val activeBanners: Flow<List<BannerEntity>> = dao.getActiveBanners()
    val allBanners: Flow<List<BannerEntity>> = dao.getAllBanners()
    suspend fun saveBanner(banner: BannerEntity) = dao.insertBanner(banner)
    suspend fun updateBanner(banner: BannerEntity) = dao.updateBanner(banner)
    suspend fun deleteBanner(banner: BannerEntity) = dao.deleteBanner(banner)

    // --- Notifications ---
    fun getNotificationsForRole(role: String): Flow<List<NotificationEntity>> = dao.getNotificationsForRole(role)
    suspend fun markNotificationsRead(role: String) = dao.markNotificationsRead(role)

    // --- Store Settings ---
    val storeSettings: Flow<StoreSettingsEntity?> = dao.getStoreSettings()
    suspend fun getStoreSettingsSync(): StoreSettingsEntity? = dao.getStoreSettingsSync()
    suspend fun saveStoreSettings(settings: StoreSettingsEntity) = dao.insertOrUpdateStoreSettings(settings)

    // --- Earnings ---
    fun getEarningsForPartner(partnerId: String): Flow<List<PartnerEarningEntity>> = dao.getEarningsForPartner(partnerId)

    suspend fun recordDeliveryComplete(orderId: Long, partnerId: String, earningAmount: Double) {
        val order = dao.getOrderByIdSync(orderId)
        if (order != null) {
            dao.updateOrderStatus(orderId, "DELIVERED")
            val earning = PartnerEarningEntity(
                partnerId = partnerId,
                orderId = orderId,
                amount = earningAmount,
                dateString = "Today"
            )
            dao.insertPartnerEarning(earning)
            dao.insertNotification(
                NotificationEntity(
                    targetRole = "CUSTOMER",
                    title = "Order Delivered! 🛵",
                    message = "Order #${order.orderNumber} delivered successfully by ${order.deliveryPartnerName}."
                )
            )
        }
    }
}
