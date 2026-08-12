package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.repository.TownKartRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CartLineItem(
    val product: ProductEntity,
    val quantity: Int
)

class TownKartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TownKartRepository

    init {
        val database = TownKartDatabase.getInstance(application)
        repository = TownKartRepository(database.townKartDao())
    }

    // Role state
    private val _currentRole = MutableStateFlow("CUSTOMER") // CUSTOMER, ADMIN, PICKER, DELIVERY_PARTNER
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    fun setRole(role: String) {
        _currentRole.value = role
    }

    // Current Customer User
    val customerUser: StateFlow<UserEntity?> = repository.getUserById("cust_1")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Store Settings
    val storeSettings: StateFlow<StoreSettingsEntity?> = repository.storeSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TownKartDatabaseSeed.seedStoreSettings)

    // Search and Category filters
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")

    // Products
    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableProducts: StateFlow<List<ProductEntity>> = repository.availableProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCategories: StateFlow<List<CategoryEntity>> = repository.activeCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCategories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeBanners: StateFlow<List<BannerEntity>> = repository.activeBanners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trendingProducts: StateFlow<List<ProductEntity>> = repository.trendingProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bestSellerProducts: StateFlow<List<ProductEntity>> = repository.bestSellerProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dealsProducts: StateFlow<List<ProductEntity>> = repository.dealsProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResults: StateFlow<List<ProductEntity>> = searchQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.isBlank()) flowOf(emptyList())
            else repository.searchProducts(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart Items & Combined Products
    private val rawCartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartLineItems: StateFlow<List<CartLineItem>> = combine(rawCartItems, allProducts) { items, products ->
        val productMap = products.associateBy { it.id }
        items.mapNotNull { item ->
            val product = productMap[item.productId]
            if (product != null) CartLineItem(product, item.quantity) else null
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItemCount: StateFlow<Int> = cartLineItems.map { items ->
        items.sumOf { it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cartItemTotal: StateFlow<Double> = cartLineItems.map { items ->
        items.sumOf { it.product.sellingPrice * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartMrpTotal: StateFlow<Double> = cartLineItems.map { items ->
        items.sumOf { it.product.mrp * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalSavings: StateFlow<Double> = combine(cartMrpTotal, cartItemTotal) { mrp, selling ->
        (mrp - selling).coerceAtLeast(0.0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Applied Coupon
    val appliedCoupon = MutableStateFlow<CouponEntity?>(null)
    val couponMessage = MutableStateFlow<String?>(null)

    val activeCoupons: StateFlow<List<CouponEntity>> = repository.activeCoupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCoupons: StateFlow<List<CouponEntity>> = repository.allCoupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calculated Delivery Charge & Final Total
    val calculatedDeliveryCharge: StateFlow<Double> = combine(cartItemTotal, storeSettings) { total, settings ->
        val threshold = settings?.freeDeliveryThreshold ?: 299.0
        val baseCharge = settings?.baseDeliveryCharge ?: 15.0
        if (total >= threshold || total == 0.0) 0.0 else baseCharge
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val calculatedCouponDiscount: StateFlow<Double> = combine(cartItemTotal, appliedCoupon) { itemTotal, coupon ->
        if (coupon == null || itemTotal < coupon.minOrderValue) 0.0
        else {
            if (coupon.discountType == "PERCENT") {
                val disc = (itemTotal * coupon.discountValue / 100.0)
                disc.coerceAtMost(coupon.maxDiscount)
            } else {
                coupon.discountValue.coerceAtMost(itemTotal)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val grandTotal: StateFlow<Double> = combine(
        cartItemTotal,
        calculatedDeliveryCharge,
        calculatedCouponDiscount,
        storeSettings
    ) { itemTotal, delCharge, couponDisc, settings ->
        if (itemTotal == 0.0) 0.0
        else {
            val platformCharge = 5.0
            (itemTotal + delCharge + platformCharge - couponDisc).coerceAtLeast(0.0)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Addresses
    val userAddresses: StateFlow<List<AddressEntity>> = repository.getAddressesForUser("cust_1")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedAddress = MutableStateFlow<AddressEntity?>(null)

    init {
        // Auto select default address when loaded
        viewModelScope.launch {
            userAddresses.collect { list ->
                if (selectedAddress.value == null && list.isNotEmpty()) {
                    selectedAddress.value = list.firstOrNull { it.isDefault } ?: list.first()
                }
            }
        }
    }

    // Orders
    val customerOrders: StateFlow<List<OrderEntity>> = repository.getOrdersForCustomer("cust_1")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ordersNeedingPicker: StateFlow<List<OrderEntity>> = repository.ordersNeedingPicker
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pickerOrders: StateFlow<List<OrderEntity>> = repository.getOrdersForPicker("picker_1")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ordersNeedingDelivery: StateFlow<List<OrderEntity>> = repository.ordersNeedingDelivery
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deliveryPartnerOrders: StateFlow<List<OrderEntity>> = repository.getOrdersForDeliveryPartner("partner_1")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notifications
    val notifications: StateFlow<List<NotificationEntity>> = currentRole.flatMapLatest { role ->
        repository.getNotificationsForRole(role)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Partner Earnings
    val partnerEarnings: StateFlow<List<PartnerEarningEntity>> = repository.getEarningsForPartner("partner_1")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayPartnerEarnings: StateFlow<Double> = partnerEarnings.map { list ->
        list.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // --- Cart Actions ---
    fun addToCart(productId: Long) {
        viewModelScope.launch {
            repository.addToCart(productId)
        }
    }

    fun updateCartQuantity(productId: Long, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: Long) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            appliedCoupon.value = null
            couponMessage.value = null
        }
    }

    // --- Coupon Actions ---
    fun applyCouponCode(code: String) {
        viewModelScope.launch {
            val cleanCode = code.trim().uppercase()
            val coupon = repository.getCouponByCode(cleanCode)
            val currentTotal = cartItemTotal.value

            if (coupon == null) {
                couponMessage.value = "Invalid coupon code '$cleanCode'"
                appliedCoupon.value = null
            } else if (!coupon.isActive) {
                couponMessage.value = "Coupon '$cleanCode' is expired or inactive"
                appliedCoupon.value = null
            } else if (currentTotal < coupon.minOrderValue) {
                couponMessage.value = "Min order value ₹${coupon.minOrderValue.toInt()} required for '$cleanCode'"
                appliedCoupon.value = null
            } else {
                appliedCoupon.value = coupon
                couponMessage.value = "Coupon '$cleanCode' applied successfully!"
            }
        }
    }

    fun removeCoupon() {
        appliedCoupon.value = null
        couponMessage.value = null
    }

    // --- Address Actions ---
    fun saveAddress(address: AddressEntity) {
        viewModelScope.launch {
            val id = repository.saveAddress(address)
            selectedAddress.value = address.copy(id = id)
        }
    }

    fun selectAddress(address: AddressEntity) {
        selectedAddress.value = address
    }

    // --- Place Order Action ---
    fun placeOrder(
        paymentMethod: String,
        onSuccess: (Long) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val settings = storeSettings.value
            if (settings?.isOpen == false) {
                onError("TownKart store is currently closed. Please order during store hours.")
                return@launch
            }

            val currentCart = cartLineItems.value
            if (currentCart.isEmpty()) {
                onError("Your cart is empty. Add items to checkout!")
                return@launch
            }

            val address = selectedAddress.value
            if (address == null) {
                onError("Please select or enter a delivery address.")
                return@launch
            }

            val user = customerUser.value ?: UserEntity("cust_1", "Rahul Sharma", "+91 98765 43210")
            val itemTot = cartItemTotal.value
            val delCharge = calculatedDeliveryCharge.value
            val coupDisc = calculatedCouponDiscount.value
            val finalGrandTotal = grandTotal.value

            val orderNum = "TK-${System.currentTimeMillis().toString().takeLast(5)}"

            val newOrder = OrderEntity(
                orderNumber = orderNum,
                customerId = user.id,
                customerName = address.receiverName.ifBlank { user.name },
                customerPhone = address.receiverPhone.ifBlank { user.phone },
                addressText = "${address.title}: ${address.fullAddress}${if (address.landmark.isNotBlank()) ", Near " + address.landmark else ""}",
                itemTotal = itemTot,
                deliveryCharge = delCharge,
                platformCharge = 5.0,
                couponDiscount = coupDisc,
                couponCode = appliedCoupon.value?.code ?: "",
                grandTotal = finalGrandTotal,
                paymentMethod = paymentMethod,
                paymentStatus = if (paymentMethod == "UPI_ONLINE") "PAID" else "PENDING_COD",
                orderStatus = "PLACED",
                estimatedDeliveryMinutes = settings?.estimatedDeliveryTimeMinutes ?: 10
            )

            val orderItems = currentCart.map { lineItem ->
                OrderItemEntity(
                    orderId = 0L,
                    productId = lineItem.product.id,
                    productName = lineItem.product.name,
                    productImage = lineItem.product.imageUrl,
                    unit = lineItem.product.unit,
                    price = lineItem.product.sellingPrice,
                    quantity = lineItem.quantity
                )
            }

            val createdId = repository.placeOrder(newOrder, orderItems)
            appliedCoupon.value = null
            couponMessage.value = null
            onSuccess(createdId)
        }
    }

    // Order items helper query
    fun getOrderItems(orderId: Long): Flow<List<OrderItemEntity>> {
        return repository.getOrderItems(orderId)
    }

    fun getOrderById(orderId: Long): Flow<OrderEntity?> {
        return repository.getOrderById(orderId)
    }

    // --- Admin Panel Actions ---
    fun toggleStoreOpenStatus(isOpen: Boolean) {
        viewModelScope.launch {
            val current = storeSettings.value ?: TownKartDatabaseSeed.seedStoreSettings
            repository.saveStoreSettings(current.copy(isOpen = isOpen))
        }
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            if (product.id == 0L) {
                repository.saveProduct(product)
            } else {
                repository.updateProduct(product)
            }
        }
    }

    fun updateProductStock(productId: Long, newStock: Int) {
        viewModelScope.launch {
            repository.updateStock(productId, newStock)
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun updateOrderStatus(orderId: Long, status: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, status)
        }
    }

    fun assignPicker(orderId: Long, pickerId: String, pickerName: String) {
        viewModelScope.launch {
            repository.assignPicker(orderId, pickerId, pickerName)
        }
    }

    fun assignDeliveryPartner(orderId: Long, partnerId: String, partnerName: String, phone: String) {
        viewModelScope.launch {
            repository.assignDeliveryPartner(orderId, partnerId, partnerName, phone)
            repository.updateOrderStatus(orderId, "OUT_FOR_DELIVERY")
        }
    }

    fun saveCoupon(coupon: CouponEntity) {
        viewModelScope.launch {
            repository.saveCoupon(coupon)
        }
    }

    fun deleteCoupon(coupon: CouponEntity) {
        viewModelScope.launch {
            repository.deleteCoupon(coupon)
        }
    }

    fun saveCategory(category: CategoryEntity) {
        viewModelScope.launch {
            if (category.id == 0L) repository.saveCategory(category)
            else repository.updateCategory(category)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    fun saveBanner(banner: BannerEntity) {
        viewModelScope.launch {
            if (banner.id == 0L) repository.saveBanner(banner)
            else repository.updateBanner(banner)
        }
    }

    fun deleteBanner(banner: BannerEntity) {
        viewModelScope.launch {
            repository.deleteBanner(banner)
        }
    }

    fun saveStoreSettings(settings: StoreSettingsEntity) {
        viewModelScope.launch {
            repository.saveStoreSettings(settings)
        }
    }

    // --- Picker Actions ---
    fun toggleItemPicked(itemId: Long, isPicked: Boolean) {
        viewModelScope.launch {
            repository.updateItemPickedState(itemId, isPicked)
        }
    }

    fun markOrderPacked(orderId: Long) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, "PACKED")
        }
    }

    // --- Delivery Partner Actions ---
    fun markOrderOutForDelivery(orderId: Long) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, "OUT_FOR_DELIVERY")
        }
    }

    fun markOrderDelivered(orderId: Long, partnerId: String = "partner_1") {
        viewModelScope.launch {
            val settings = storeSettings.value
            val earning = settings?.perOrderPartnerEarning ?: 35.0
            repository.recordDeliveryComplete(orderId, partnerId, earning)
        }
    }

    // --- Review & Rating ---
    fun submitOrderReview(orderId: Long, stars: Float, comment: String) {
        viewModelScope.launch {
            val order = repository.getOrderByIdSync(orderId)
            if (order != null) {
                repository.updateOrder(
                    order.copy(
                        isRated = true,
                        ratingStars = stars,
                        reviewComment = comment
                    )
                )
            }
        }
    }
}
