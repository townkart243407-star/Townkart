package com.example.ui.screens.delivery

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OrderEntity
import com.example.ui.components.RoleSwitcherBar
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun DeliveryPartnerDashboardScreen(
    viewModel: TownKartViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentRole by viewModel.currentRole.collectAsState()
    val ordersNeedingDelivery by viewModel.ordersNeedingDelivery.collectAsState()
    val myDeliveryOrders by viewModel.deliveryPartnerOrders.collectAsState()
    val todayEarnings by viewModel.todayPartnerEarnings.collectAsState()

    val availableDeliveries = remember(ordersNeedingDelivery, myDeliveryOrders) {
        (ordersNeedingDelivery + myDeliveryOrders).distinctBy { it.id }
    }

    var activeDeliveryOrder by remember { mutableStateOf<OrderEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Banner with Earnings
        Surface(
            color = TownKartGreen,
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.TwoWheeler, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Vikram (Rider ID: #882)", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.White)
                            Text(text = "Status: Online • Ready for Deliveries", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(text = "Today's Earnings", fontSize = 10.sp, color = Color.Gray)
                            Text(text = "₹${todayEarnings.toInt()}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = TownKartGreen)
                        }
                    }
                }
            }
        }

        RoleSwitcherBar(
            currentRole = currentRole,
            onRoleSelected = { viewModel.setRole(it) }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Available Delivery Runs (${availableDeliveries.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (availableDeliveries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.ElectricBike, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(60.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No orders currently ready for delivery", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(availableDeliveries) { order ->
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
                                    Text(text = "Order #${order.orderNumber}", fontWeight = FontWeight.Black, fontSize = 15.sp)
                                    Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "Payout: ₹35",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TownKartGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "${order.customerName} (${order.customerPhone})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = TownKartGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = order.addressText, fontSize = 12.sp, color = Color.DarkGray)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Collect: ₹${order.grandTotal.toInt()} (${order.paymentMethod})",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = if (order.paymentMethod == "COD") Color(0xFFD97706) else TownKartGreen
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:${order.customerPhone}")
                                            }
                                            context.startActivity(intent)
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(imageVector = Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Call Customer", fontSize = 12.sp)
                                    }

                                    Button(
                                        onClick = {
                                            if (order.orderStatus == "PACKED") {
                                                viewModel.assignDeliveryPartner(order.id, "partner_1", "Vikram (TownKart Rider)", "+91 95555 44444")
                                                viewModel.markOrderOutForDelivery(order.id)
                                            } else if (order.orderStatus == "OUT_FOR_DELIVERY") {
                                                viewModel.markOrderDelivered(order.id)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (order.orderStatus == "PACKED") "Start Delivery" else "Mark Delivered",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
