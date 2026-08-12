package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun MyOrdersScreen(
    viewModel: TownKartViewModel,
    onTrackOrderClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.customerOrders.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Active, 1: Completed, 2: Cancelled
    var reviewDialogOrderId by remember { mutableStateOf<Long?>(null) }

    val activeOrders = remember(orders) { orders.filter { it.orderStatus in listOf("PLACED", "CONFIRMED", "PICKING", "PACKED", "OUT_FOR_DELIVERY") } }
    val completedOrders = remember(orders) { orders.filter { it.orderStatus == "DELIVERED" } }
    val cancelledOrders = remember(orders) { orders.filter { it.orderStatus == "CANCELLED" } }

    val currentTabOrders = when (selectedTab) {
        0 -> activeOrders
        1 -> completedOrders
        else -> cancelledOrders
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "My Orders",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Active (${activeOrders.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Completed (${completedOrders.size})") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Cancelled (${cancelledOrders.size})") }
                    )
                }
            }
        }

        if (currentTabOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No orders in this tab",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(currentTabOrders) { order ->
                    CustomerOrderCard(
                        order = order,
                        onTrackClick = { onTrackOrderClick(order.id) },
                        onRateClick = { reviewDialogOrderId = order.id }
                    )
                }
            }
        }

        // Review Dialog
        if (reviewDialogOrderId != null) {
            ReviewDialog(
                orderId = reviewDialogOrderId!!,
                onDismiss = { reviewDialogOrderId = null },
                onSubmit = { stars, comment ->
                    viewModel.submitOrderReview(reviewDialogOrderId!!, stars, comment)
                    reviewDialogOrderId = null
                }
            )
        }
    }
}

@Composable
fun CustomerOrderCard(
    order: OrderEntity,
    onTrackClick: () -> Unit,
    onRateClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order #${order.orderNumber}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                Surface(
                    color = when (order.orderStatus) {
                        "DELIVERED" -> Color(0xFFE8F5E9)
                        "CANCELLED" -> Color(0xFFFEE2E2)
                        else -> Color(0xFFFFF8E1)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = order.orderStatus,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (order.orderStatus) {
                            "DELIVERED" -> TownKartGreen
                            "CANCELLED" -> Color(0xFFDC2626)
                            else -> Color(0xFFB45309)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Total Amount: ₹${order.grandTotal.toInt()} • ${if (order.paymentMethod == "UPI_ONLINE") "Online Paid" else "COD"}",
                fontSize = 12.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (order.orderStatus in listOf("PLACED", "CONFIRMED", "PICKING", "PACKED", "OUT_FOR_DELIVERY")) {
                    Button(
                        onClick = onTrackClick,
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
                    ) {
                        Text("Track Live Order", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (order.orderStatus == "DELIVERED") {
                    if (!order.isRated) {
                        OutlinedButton(onClick = onRateClick) {
                            Icon(imageVector = Icons.Default.StarOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rate & Review", fontSize = 12.sp)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                            Text(" ${order.ratingStars} / 5 Rated", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewDialog(
    orderId: Long,
    onDismiss: () -> Unit,
    onSubmit: (Float, String) -> Unit
) {
    var ratingStars by remember { mutableFloatStateOf(5f) }
    var reviewComment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate your TownKart Order", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("How was your delivery experience?", fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..5).forEach { star ->
                        IconButton(onClick = { ratingStars = star.toFloat() }) {
                            Icon(
                                imageVector = if (star <= ratingStars) Icons.Default.Star else Icons.Default.StarOutline,
                                contentDescription = null,
                                tint = Color(0xFFFFB300)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reviewComment,
                    onValueChange = { reviewComment = it },
                    placeholder = { Text("Write a quick review...") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(ratingStars, reviewComment) },
                colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
            ) {
                Text("Submit Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
