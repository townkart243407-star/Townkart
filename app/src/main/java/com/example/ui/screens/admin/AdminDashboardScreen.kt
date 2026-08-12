package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun AdminDashboardScreen(
    viewModel: TownKartViewModel,
    onNavigateToOrders: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToBanners: () -> Unit,
    onNavigateToCoupons: () -> Unit,
    onNavigateToStoreSettings: () -> Unit,
    onNavigateToInventory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val storeSettings by viewModel.storeSettings.collectAsState()
    val allOrders by viewModel.allOrders.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()

    val todayOrdersCount = allOrders.size
    val todaySalesTotal = allOrders.filter { it.orderStatus != "CANCELLED" }.sumOf { it.grandTotal }
    val pendingOrdersCount = allOrders.count { it.orderStatus in listOf("PLACED", "CONFIRMED", "PICKING") }
    val completedOrdersCount = allOrders.count { it.orderStatus == "DELIVERED" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Admin Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TownKart Admin Console",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = com.example.ui.theme.TownKartNavy
                        )
                        Text(
                            text = storeSettings?.storeName ?: "Central Hub",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    // Store Open / Closed Switch
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (storeSettings?.isOpen == true) "STORE OPEN" else "CLOSED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (storeSettings?.isOpen == true) TownKartGreen else Color.Red
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = storeSettings?.isOpen == true,
                            onCheckedChange = { viewModel.toggleStoreOpenStatus(it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = TownKartGreen)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Business Overview Analytics Cards
            Text(
                text = "Today's Business Metrics",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricCard(
                    title = "Today's Orders",
                    value = "$todayOrdersCount",
                    icon = Icons.Default.ShoppingBag,
                    color = Color(0xFF2563EB),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Today's Revenue",
                    value = "₹${todaySalesTotal.toInt()}",
                    icon = Icons.Default.Payments,
                    color = TownKartGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MetricCard(
                    title = "Pending Action",
                    value = "$pendingOrdersCount",
                    icon = Icons.Default.HourglassTop,
                    color = Color(0xFFD97706),
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Completed",
                    value = "$completedOrdersCount",
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF059669),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Management Navigation Grid
            Text(
                text = "Management Control Center",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            AdminOptionTile(
                title = "Order Management (${allOrders.size})",
                subtitle = "Accept live orders, assign pickers & riders",
                icon = Icons.Default.ReceiptLong,
                onClick = onNavigateToOrders
            )

            AdminOptionTile(
                title = "Product Catalog Management (${allProducts.size})",
                subtitle = "Add, edit prices, update stock & availability",
                icon = Icons.Default.Inventory,
                onClick = onNavigateToProducts
            )

            AdminOptionTile(
                title = "Category Management",
                subtitle = "Organize categories, display order & icons",
                icon = Icons.Default.Category,
                onClick = onNavigateToCategories
            )

            AdminOptionTile(
                title = "Promo Banners Management",
                subtitle = "Manage home screen marketing slides",
                icon = Icons.Default.ViewCarousel,
                onClick = onNavigateToBanners
            )

            AdminOptionTile(
                title = "Coupons & Discounts System",
                subtitle = "Create percentage & flat discount codes",
                icon = Icons.Default.ConfirmationNumber,
                onClick = onNavigateToCoupons
            )

            AdminOptionTile(
                title = "Inventory & Stock Levels",
                subtitle = "View low stock & out of stock products",
                icon = Icons.Default.Warehouse,
                onClick = onNavigateToInventory
            )

            AdminOptionTile(
                title = "Store & Delivery Settings",
                subtitle = "Configure store hours, charges & partner fees",
                icon = Icons.Default.Settings,
                onClick = onNavigateToStoreSettings
            )
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun AdminOptionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = TownKartGreen)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}
