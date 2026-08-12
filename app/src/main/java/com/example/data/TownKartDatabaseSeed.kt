package com.example.data

object TownKartDatabaseSeed {

    val seedUsers = listOf(
        UserEntity(
            id = "cust_1",
            name = "Rahul Sharma",
            phone = "+91 98765 43210",
            email = "rahul.sharma@townkart.app",
            role = "CUSTOMER",
            activeAddressId = 1L
        ),
        UserEntity(
            id = "admin_1",
            name = "TownKart Manager",
            phone = "+91 99999 88888",
            email = "admin@townkart.app",
            role = "ADMIN"
        ),
        UserEntity(
            id = "picker_1",
            name = "Suresh (Store Picker)",
            phone = "+91 97777 66666",
            email = "picker.suresh@townkart.app",
            role = "PICKER"
        ),
        UserEntity(
            id = "partner_1",
            name = "Vikram (Rider)",
            phone = "+91 95555 44444",
            email = "rider.vikram@townkart.app",
            role = "DELIVERY_PARTNER"
        )
    )

    val seedAddresses = listOf(
        AddressEntity(
            id = 1L,
            userId = "cust_1",
            title = "Home",
            fullAddress = "Flat 402, Sunshine Apartments, MG Road, Town Center",
            landmark = "Opp. City Hospital",
            receiverName = "Rahul Sharma",
            receiverPhone = "+91 98765 43210",
            isDefault = true
        ),
        AddressEntity(
            id = 2L,
            userId = "cust_1",
            title = "Work",
            fullAddress = "Tech Park Tower B, 3rd Floor, Silicon Avenue",
            landmark = "Near Metro Station",
            receiverName = "Rahul Sharma",
            receiverPhone = "+91 98765 43210",
            isDefault = false
        )
    )

    val seedCategories = listOf(
        CategoryEntity(id = 1L, name = "Dairy & Milk", iconName = "local_drink", displayOrder = 1),
        CategoryEntity(id = 2L, name = "Fruits & Veggies", iconName = "eco", displayOrder = 2),
        CategoryEntity(id = 3L, name = "Snacks & Chips", iconName = "fastfood", displayOrder = 3),
        CategoryEntity(id = 4L, name = "Beverages & Drinks", iconName = "local_cafe", displayOrder = 4),
        CategoryEntity(id = 5L, name = "Instant Food", iconName = "ramen_dining", displayOrder = 5),
        CategoryEntity(id = 6L, name = "Chocolates & Sweets", iconName = "cake", displayOrder = 6),
        CategoryEntity(id = 7L, name = "Biscuits & Bakery", iconName = "bakery_dining", displayOrder = 7),
        CategoryEntity(id = 8L, name = "Personal Care", iconName = "spa", displayOrder = 8),
        CategoryEntity(id = 9L, name = "Household Essentials", iconName = "cleaning_services", displayOrder = 9),
        CategoryEntity(id = 10L, name = "Atta, Rice & Oil", iconName = "grain", displayOrder = 10),
        CategoryEntity(id = 11L, name = "Ice Creams", iconName = "icecream", displayOrder = 11)
    )

    val seedProducts = listOf(
        // Dairy & Milk
        ProductEntity(
            id = 1L,
            name = "Amul Taaza Toned Fresh Milk",
            brand = "Amul",
            categoryName = "Dairy & Milk",
            mrp = 28.0,
            sellingPrice = 27.0,
            discountPercent = 3,
            unit = "500 ml Pouch",
            stock = 45,
            imageUrl = "https://images.unsplash.com/photo-1563636619-e9143da7973b?w=500",
            description = "Pasteurised toned milk with essential nutrients for daily health.",
            isTrending = true,
            isBestSeller = true
        ),
        ProductEntity(
            id = 2L,
            name = "Amul Pasteurised Butter",
            brand = "Amul",
            categoryName = "Dairy & Milk",
            mrp = 60.0,
            sellingPrice = 56.0,
            discountPercent = 6,
            unit = "100 g Box",
            stock = 30,
            imageUrl = "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=500",
            description = "Utterly butterly delicious cream butter made from fresh cow milk.",
            isBestSeller = true
        ),
        ProductEntity(
            id = 3L,
            name = "Amul Processed Cheese Slices",
            brand = "Amul",
            categoryName = "Dairy & Milk",
            mrp = 145.0,
            sellingPrice = 135.0,
            discountPercent = 7,
            unit = "200 g (10 Slices)",
            stock = 20,
            imageUrl = "https://images.unsplash.com/photo-1618160702438-9b02ab6515c9?w=500",
            description = "Rich, creamy cheese slices ideal for breakfast sandwiches and burgers."
        ),
        ProductEntity(
            id = 4L,
            name = "Heritage Fresh Mango Lassi",
            brand = "Heritage",
            categoryName = "Dairy & Milk",
            mrp = 25.0,
            sellingPrice = 22.0,
            discountPercent = 12,
            unit = "200 ml Bottle",
            stock = 25,
            imageUrl = "https://images.unsplash.com/photo-1553530666-ba11a7da3888?w=500",
            description = "Refreshing chilled yogurt drink blended with sweet Alphonso mango pulp.",
            isRecommended = true
        ),

        // Fruits & Veggies
        ProductEntity(
            id = 5L,
            name = "Fresh Robusta Bananas",
            brand = "FarmFresh",
            categoryName = "Fruits & Veggies",
            mrp = 50.0,
            sellingPrice = 39.0,
            discountPercent = 22,
            unit = "1 kg (approx 6-8 pcs)",
            stock = 50,
            imageUrl = "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=500",
            description = "Naturally ripened sweet bananas packed with potassium and energy.",
            isTrending = true,
            isRecommended = true
        ),
        ProductEntity(
            id = 6L,
            name = "Hybrid Red Tomatoes",
            brand = "FarmFresh",
            categoryName = "Fruits & Veggies",
            mrp = 40.0,
            sellingPrice = 28.0,
            discountPercent = 30,
            unit = "1 kg Pack",
            stock = 40,
            imageUrl = "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?w=500",
            description = "Juicy firm red tomatoes grown locally without harsh chemicals.",
            dealsOffer = true
        ),
        ProductEntity(
            id = 7L,
            name = "Fresh Country Potatoes",
            brand = "FarmFresh",
            categoryName = "Fruits & Veggies",
            mrp = 35.0,
            sellingPrice = 26.0,
            discountPercent = 25,
            unit = "1 kg Pack",
            stock = 60,
            imageUrl = "https://images.unsplash.com/photo-1518977676601-b53f82aba655?w=500",
            description = "Versatile clean potatoes perfect for curries, fries and snacks."
        ),

        // Instant Food & Snacks
        ProductEntity(
            id = 8L,
            name = "Maggi 2-Minute Masala Noodles",
            brand = "Nestle",
            categoryName = "Instant Food",
            mrp = 56.0,
            sellingPrice = 49.0,
            discountPercent = 12,
            unit = "280 g (4 Packs)",
            stock = 100,
            imageUrl = "https://images.unsplash.com/photo-1612927601601-6638404737ce?w=500",
            description = "Classic Indian masala instant noodles made with roasted spices.",
            isBestSeller = true,
            isTrending = true
        ),
        ProductEntity(
            id = 9L,
            name = "Lay's India's Magic Masala Chips",
            brand = "Lay's",
            categoryName = "Snacks & Chips",
            mrp = 30.0,
            sellingPrice = 28.0,
            discountPercent = 6,
            unit = "85 g Party Pack",
            stock = 80,
            imageUrl = "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=500",
            description = "Crispy potato chips seasoned with Indian spices.",
            isBestSeller = true
        ),
        ProductEntity(
            id = 10L,
            name = "Campa Cola Original Carbonated Drink",
            brand = "Campa",
            categoryName = "Beverages & Drinks",
            mrp = 20.0,
            sellingPrice = 15.0,
            discountPercent = 25,
            unit = "200 ml Glass/Can",
            stock = 90,
            imageUrl = "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=500",
            description = "Great taste of Campa cola refreshment.",
            dealsOffer = true,
            isNewArrival = true
        ),
        ProductEntity(
            id = 11L,
            name = "Cadbury Dairy Milk Silk Chocolate Bar",
            brand = "Cadbury",
            categoryName = "Chocolates & Sweets",
            mrp = 180.0,
            sellingPrice = 162.0,
            discountPercent = 10,
            unit = "150 g Pack",
            stock = 35,
            imageUrl = "https://images.unsplash.com/photo-1548907040-4baa42d10919?w=500",
            description = "Ultra smooth melted milk chocolate bar for chocolate lovers.",
            isRecommended = true
        ),
        ProductEntity(
            id = 12L,
            name = "Oreo Original Chocolate Cream Biscuits",
            brand = "Cadbury",
            categoryName = "Biscuits & Bakery",
            mrp = 40.0,
            sellingPrice = 35.0,
            discountPercent = 12,
            unit = "120 g Pack",
            stock = 50,
            imageUrl = "https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=500",
            description = "Twist, lick and dunk dark cocoa biscuit cookies filled with vanilla cream."
        ),
        ProductEntity(
            id = 13L,
            name = "Kwality Wall's Vanilla Magic Ice Cream Tub",
            brand = "Kwality Wall's",
            categoryName = "Ice Creams",
            mrp = 160.0,
            sellingPrice = 139.0,
            discountPercent = 13,
            unit = "700 ml Family Tub",
            stock = 15,
            imageUrl = "https://images.unsplash.com/photo-1570197788417-0e82375c9371?w=500",
            description = "Smooth rich vanilla frozen dessert for hot summer days.",
            dealsOffer = true
        ),
        ProductEntity(
            id = 14L,
            name = "Aashirvaad Shudh Chakki Fresh Atta",
            brand = "Aashirvaad",
            categoryName = "Atta, Rice & Oil",
            mrp = 280.0,
            sellingPrice = 249.0,
            discountPercent = 11,
            unit = "5 kg Bag",
            stock = 25,
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=500",
            description = "100% whole wheat chakki flour for soft and fluffy rotis.",
            isBestSeller = true
        ),
        ProductEntity(
            id = 15L,
            name = "Fortune Sunlite Refined Sunflower Oil",
            brand = "Fortune",
            categoryName = "Atta, Rice & Oil",
            mrp = 165.0,
            sellingPrice = 142.0,
            discountPercent = 14,
            unit = "1 Litre Pouch",
            stock = 30,
            imageUrl = "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=500",
            description = "Light healthy cooking oil rich in Vitamin E."
        ),
        ProductEntity(
            id = 16L,
            name = "Surf Excel Matic Front Load Powder",
            brand = "Surf Excel",
            categoryName = "Household Essentials",
            mrp = 230.0,
            sellingPrice = 199.0,
            discountPercent = 13,
            unit = "1 kg Pack",
            stock = 20,
            imageUrl = "https://images.unsplash.com/photo-1583947215259-38e31be8751f?w=500",
            description = "Superior stain removal detergent powder designed for washing machines."
        ),
        ProductEntity(
            id = 17L,
            name = "Dove Deep Moisture Body Wash",
            brand = "Dove",
            categoryName = "Personal Care",
            mrp = 299.0,
            sellingPrice = 249.0,
            discountPercent = 16,
            unit = "250 ml Bottle",
            stock = 18,
            imageUrl = "https://images.unsplash.com/photo-1556228720-195a672e8a03?w=500",
            description = "Nourishing shower gel with 1/4th moisturizing cream."
        ),
        ProductEntity(
            id = 18L,
            name = "Britannia 100% Whole Wheat Bread",
            brand = "Britannia",
            categoryName = "Biscuits & Bakery",
            mrp = 50.0,
            sellingPrice = 45.0,
            discountPercent = 10,
            unit = "400 g Pack",
            stock = 30,
            imageUrl = "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=500",
            description = "Freshly baked whole grain brown bread slice loaf.",
            isTrending = true
        )
    )

    val seedBanners = listOf(
        BannerEntity(
            id = 1L,
            title = "Superfast 10-Min Delivery",
            subtitle = "Get your fresh daily groceries delivered instantly in town",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?w=800",
            categoryFilter = "All",
            isEnabled = true
        ),
        BannerEntity(
            id = 2L,
            title = "Fresh Farm Fruits & Veggies",
            subtitle = "Up to 30% OFF on organic direct farm harvest today",
            imageUrl = "https://images.unsplash.com/photo-1610832958506-aa56368176cf?w=800",
            categoryFilter = "Fruits & Veggies",
            isEnabled = true
        ),
        BannerEntity(
            id = 3L,
            title = "Late Night Snacks Craving?",
            subtitle = "Chips, Chocolates & Drinks delivered right now!",
            imageUrl = "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=800",
            categoryFilter = "Snacks & Chips",
            isEnabled = true
        )
    )

    val seedCoupons = listOf(
        CouponEntity(
            code = "WELCOME10",
            discountType = "PERCENT",
            discountValue = 10.0,
            minOrderValue = 199.0,
            maxDiscount = 100.0,
            isFirstOrderOnly = true,
            isActive = true,
            description = "10% OFF on your first order above ₹199"
        ),
        CouponEntity(
            code = "TOWNKART50",
            discountType = "FIXED",
            discountValue = 50.0,
            minOrderValue = 299.0,
            maxDiscount = 50.0,
            isFirstOrderOnly = false,
            isActive = true,
            description = "Flat ₹50 OFF on orders above ₹299"
        ),
        CouponEntity(
            code = "FREEDEL",
            discountType = "FIXED",
            discountValue = 15.0,
            minOrderValue = 149.0,
            maxDiscount = 15.0,
            isFirstOrderOnly = false,
            isActive = true,
            description = "Free Delivery discount on orders above ₹149"
        )
    )

    val seedNotifications = listOf(
        NotificationEntity(
            targetRole = "CUSTOMER",
            title = "Welcome to TownKart!",
            message = "Get everything delivered in minutes. Use coupon WELCOME10 for 10% off!"
        ),
        NotificationEntity(
            targetRole = "ADMIN",
            title = "Store Dashboard Online",
            message = "TownKart central hub is active and accepting live customer orders."
        )
    )

    val seedStoreSettings = StoreSettingsEntity(
        id = 1,
        storeName = "TownKart Central Hub",
        isOpen = true,
        openingTime = "06:00 AM",
        closingTime = "11:00 PM",
        baseDeliveryCharge = 15.0,
        freeDeliveryThreshold = 299.0,
        minOrderValue = 50.0,
        isCodAvailable = true,
        isOnlinePaymentAvailable = true,
        perOrderPartnerEarning = 35.0,
        estimatedDeliveryTimeMinutes = 10
    )
}
