package com.example.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.data.ProductEntity
import com.example.ui.components.FloatingCartBar
import com.example.ui.screens.admin.*
import com.example.ui.screens.customer.*
import com.example.ui.screens.delivery.DeliveryPartnerDashboardScreen
import com.example.ui.screens.picker.PickerDashboardScreen
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavItem("customer_home", "Home", Icons.Default.Home)
    object Categories : BottomNavItem("customer_categories", "Categories", Icons.Default.Category)
    object Orders : BottomNavItem("customer_my_orders", "Orders", Icons.Default.Receipt)
    object Profile : BottomNavItem("customer_profile", "Profile", Icons.Default.Person)
}

val BOTTOM_NAV_ITEMS = listOf(
    BottomNavItem.Home,
    BottomNavItem.Categories,
    BottomNavItem.Orders,
    BottomNavItem.Profile
)

@Composable
fun TownKartAppContainer(
    viewModel: TownKartViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentRole by viewModel.currentRole.collectAsState()

    val cartItemCount by viewModel.cartItemCount.collectAsState()
    val cartItemTotal by viewModel.cartItemTotal.collectAsState()
    val totalSavings by viewModel.totalSavings.collectAsState()

    var selectedDetailProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddressDialog by remember { mutableStateOf(false) }

    // Auto navigate when role changes via top RoleSwitcherBar
    LaunchedEffect(currentRole) {
        when (currentRole) {
            "ADMIN" -> if (currentRoute?.startsWith("admin") != true) navController.navigate("admin_dashboard")
            "PICKER" -> if (currentRoute != "picker_dashboard") navController.navigate("picker_dashboard")
            "DELIVERY_PARTNER" -> if (currentRoute != "delivery_dashboard") navController.navigate("delivery_dashboard")
            else -> if (currentRoute?.startsWith("customer") != true) navController.navigate("customer_home")
        }
    }

    val showBottomBar = currentRole == "CUSTOMER" && currentRoute in listOf(
        "customer_home", "customer_categories", "customer_my_orders", "customer_profile"
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
                    BOTTOM_NAV_ITEMS.forEach { item ->
                        val isSelected = currentRoute == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(imageVector = item.icon, contentDescription = item.title) },
                            label = { Text(item.title, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = TownKartGreen,
                                selectedTextColor = TownKartGreen,
                                unselectedIconColor = com.example.ui.theme.TownKartNavyMuted,
                                unselectedTextColor = com.example.ui.theme.TownKartNavyMuted,
                                indicatorColor = com.example.ui.theme.TownKartGreenLight
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = "customer_home"
            ) {
                // --- Customer Flow ---
                composable("customer_home") {
                    Box {
                        HomeScreen(
                            viewModel = viewModel,
                            onNavigateToSearch = { navController.navigate("customer_search") },
                            onNavigateToCategories = { navController.navigate("customer_categories") },
                            onNavigateToProfile = { navController.navigate("customer_profile") },
                            onProductClick = { prod -> selectedDetailProduct = prod },
                            onAddressClick = { showAddressDialog = true }
                        )

                        FloatingCartBar(
                            itemCount = cartItemCount,
                            itemTotal = cartItemTotal,
                            totalSavings = totalSavings,
                            onViewCartClick = { navController.navigate("customer_cart") },
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                }

                composable("customer_search") {
                    SearchScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() },
                        onProductClick = { prod -> selectedDetailProduct = prod }
                    )
                }

                composable("customer_categories") {
                    Box {
                        CategoriesScreen(
                            viewModel = viewModel,
                            onProductClick = { prod -> selectedDetailProduct = prod }
                        )

                        FloatingCartBar(
                            itemCount = cartItemCount,
                            itemTotal = cartItemTotal,
                            totalSavings = totalSavings,
                            onViewCartClick = { navController.navigate("customer_cart") },
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                }

                composable("customer_cart") {
                    CartScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() },
                        onCheckoutClick = { navController.navigate("customer_checkout") }
                    )
                }

                composable("customer_checkout") {
                    CheckoutScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() },
                        onOrderPlacedSuccess = { orderId ->
                            viewModel.clearCart()
                            navController.navigate("customer_order_confirmation/$orderId") {
                                popUpTo("customer_home") { inclusive = false }
                            }
                        },
                        onAddressManageClick = { showAddressDialog = true }
                    )
                }

                composable(
                    route = "customer_order_confirmation/{orderId}",
                    arguments = listOf(navArgument("orderId") { type = NavType.LongType })
                ) { entry ->
                    val orderId = entry.arguments?.getLong("orderId") ?: 0L
                    OrderConfirmationScreen(
                        orderId = orderId,
                        viewModel = viewModel,
                        onTrackOrderClick = { id -> navController.navigate("customer_live_tracking/$id") },
                        onHomeClick = { navController.navigate("customer_home") }
                    )
                }

                composable(
                    route = "customer_live_tracking/{orderId}",
                    arguments = listOf(navArgument("orderId") { type = NavType.LongType })
                ) { entry ->
                    val orderId = entry.arguments?.getLong("orderId") ?: 0L
                    LiveTrackingScreen(
                        orderId = orderId,
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable("customer_my_orders") {
                    MyOrdersScreen(
                        viewModel = viewModel,
                        onTrackOrderClick = { id -> navController.navigate("customer_live_tracking/$id") }
                    )
                }

                composable("customer_profile") {
                    ProfileScreen(
                        viewModel = viewModel,
                        onAddressManageClick = { showAddressDialog = true },
                        onOrdersClick = { navController.navigate("customer_my_orders") }
                    )
                }

                // --- Admin Flow ---
                composable("admin_dashboard") {
                    AdminDashboardScreen(
                        viewModel = viewModel,
                        onNavigateToOrders = { navController.navigate("admin_orders") },
                        onNavigateToProducts = { navController.navigate("admin_products") },
                        onNavigateToCategories = { navController.navigate("admin_categories") },
                        onNavigateToBanners = { navController.navigate("admin_banners") },
                        onNavigateToCoupons = { navController.navigate("admin_coupons") },
                        onNavigateToStoreSettings = { navController.navigate("admin_settings") },
                        onNavigateToInventory = { navController.navigate("admin_inventory") }
                    )
                }

                composable("admin_orders") {
                    OrderManagementScreen(viewModel = viewModel, onBackClick = { navController.popBackStack() })
                }

                composable("admin_products") {
                    ProductManagementScreen(viewModel = viewModel, onBackClick = { navController.popBackStack() })
                }

                composable("admin_categories") {
                    CategoryManagementScreen(viewModel = viewModel, onBackClick = { navController.popBackStack() })
                }

                composable("admin_banners") {
                    BannerManagementScreen(viewModel = viewModel, onBackClick = { navController.popBackStack() })
                }

                composable("admin_coupons") {
                    CouponManagementScreen(viewModel = viewModel, onBackClick = { navController.popBackStack() })
                }

                composable("admin_settings") {
                    StoreSettingsScreen(viewModel = viewModel, onBackClick = { navController.popBackStack() })
                }

                composable("admin_inventory") {
                    InventoryScreen(viewModel = viewModel, onBackClick = { navController.popBackStack() })
                }

                // --- Picker Flow ---
                composable("picker_dashboard") {
                    PickerDashboardScreen(viewModel = viewModel)
                }

                // --- Delivery Flow ---
                composable("delivery_dashboard") {
                    DeliveryPartnerDashboardScreen(viewModel = viewModel)
                }
            }
        }

        // Product Detail Sheet Dialog
        if (selectedDetailProduct != null) {
            val prod = selectedDetailProduct!!
            val cartItemsList by viewModel.cartLineItems.collectAsState()
            val quantity = cartItemsList.find { it.product.id == prod.id }?.quantity ?: 0

            ProductDetailSheet(
                product = prod,
                cartQuantity = quantity,
                onAddToCart = { viewModel.addToCart(prod.id) },
                onRemoveFromCart = { viewModel.updateCartQuantity(prod.id, quantity - 1) },
                onBuyNow = {
                    selectedDetailProduct = null
                    navController.navigate("customer_cart")
                },
                onDismiss = { selectedDetailProduct = null }
            )
        }

        // Address Manager Dialog
        if (showAddressDialog) {
            AddressManagerDialog(
                viewModel = viewModel,
                onDismiss = { showAddressDialog = false }
            )
        }
    }
}
