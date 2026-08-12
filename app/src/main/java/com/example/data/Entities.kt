package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val role: String = "CUSTOMER", // CUSTOMER, ADMIN, PICKER, DELIVERY_PARTNER
    val activeAddressId: Long = 1L
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconName: String, // e.g. "dairy", "vegetables", "snacks", "beverages", etc.
    val displayOrder: Int = 0,
    val isEnabled: Boolean = true
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val categoryName: String,
    val mrp: Double,
    val sellingPrice: Double,
    val discountPercent: Int,
    val unit: String,
    val stock: Int,
    val imageUrl: String,
    val isAvailable: Boolean = true,
    val rating: Float = 4.5f,
    val reviewCount: Int = 120,
    val description: String = "",
    val isTrending: Boolean = false,
    val isBestSeller: Boolean = false,
    val isNewArrival: Boolean = false,
    val isRecommended: Boolean = false,
    val dealsOffer: Boolean = false
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Long,
    val quantity: Int
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "cust_1",
    val title: String, // Home, Work, Other
    val fullAddress: String,
    val landmark: String = "",
    val receiverName: String,
    val receiverPhone: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val discountType: String, // PERCENT, FIXED
    val discountValue: Double,
    val minOrderValue: Double,
    val maxDiscount: Double = 500.0,
    val isFirstOrderOnly: Boolean = false,
    val isActive: Boolean = true,
    val description: String = ""
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val customerId: String = "cust_1",
    val customerName: String,
    val customerPhone: String,
    val addressText: String,
    val itemTotal: Double,
    val deliveryCharge: Double,
    val platformCharge: Double = 5.0,
    val couponDiscount: Double = 0.0,
    val couponCode: String = "",
    val grandTotal: Double,
    val paymentMethod: String, // COD, UPI_ONLINE
    val paymentStatus: String, // PAID, PENDING_COD
    val orderStatus: String, // PLACED, CONFIRMED, PICKING, PACKED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
    val assignedPickerId: String = "",
    val assignedPickerName: String = "",
    val assignedDeliveryPartnerId: String = "",
    val deliveryPartnerName: String = "",
    val deliveryPartnerPhone: String = "",
    val placedAtTimestamp: Long = System.currentTimeMillis(),
    val estimatedDeliveryMinutes: Int = 10,
    val isRated: Boolean = false,
    val ratingStars: Float = 0f,
    val reviewComment: String = ""
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val productImage: String,
    val unit: String,
    val price: Double,
    val quantity: Int,
    val isPicked: Boolean = false
)

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val categoryFilter: String = "All",
    val isEnabled: Boolean = true
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val targetRole: String, // CUSTOMER, ADMIN, PICKER, DELIVERY_PARTNER, ALL
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val storeName: String = "TownKart Central Hub",
    val isOpen: Boolean = true,
    val openingTime: String = "06:00 AM",
    val closingTime: String = "11:00 PM",
    val baseDeliveryCharge: Double = 15.0,
    val freeDeliveryThreshold: Double = 299.0,
    val minOrderValue: Double = 50.0,
    val isCodAvailable: Boolean = true,
    val isOnlinePaymentAvailable: Boolean = true,
    val perOrderPartnerEarning: Double = 35.0,
    val estimatedDeliveryTimeMinutes: Int = 10
)

@Entity(tableName = "partner_earnings")
data class PartnerEarningEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val partnerId: String,
    val orderId: Long,
    val amount: Double,
    val dateString: String,
    val timestamp: Long = System.currentTimeMillis()
)
