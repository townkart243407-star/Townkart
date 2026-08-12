package com.example.ui.screens.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.OrderEntity
import com.example.data.OrderItemEntity
import com.example.ui.components.RoleSwitcherBar
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun PickerDashboardScreen(
    viewModel: TownKartViewModel,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.currentRole.collectAsState()
    val ordersNeedingPicker by viewModel.ordersNeedingPicker.collectAsState()
    val myPickerOrders by viewModel.pickerOrders.collectAsState()

    var activePickingOrderId by remember { mutableStateOf<Long?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Checklist, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TownKart Picker Console",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(text = "Suresh (Hub Staff)", fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }

        RoleSwitcherBar(
            currentRole = currentRole,
            onRoleSelected = { viewModel.setRole(it) }
        )

        val displayOrders = remember(ordersNeedingPicker, myPickerOrders) {
            (ordersNeedingPicker + myPickerOrders).distinctBy { it.id }
        }

        if (activePickingOrderId != null) {
            PickerItemChecklistSheet(
                orderId = activePickingOrderId!!,
                viewModel = viewModel,
                onBack = { activePickingOrderId = null },
                onPackedComplete = {
                    viewModel.markOrderPacked(activePickingOrderId!!)
                    activePickingOrderId = null
                }
            )
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    text = "Active Orders to Pick (${displayOrders.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (displayOrders.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = Icons.Default.Inventory2, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(60.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = "No orders currently waiting for picking", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(displayOrders) { order ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = "Order #${order.orderNumber}", fontWeight = FontWeight.Black, fontSize = 15.sp)
                                        Surface(color = Color(0xFFFFF8E1), shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                text = order.orderStatus,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB45309),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(text = "Delivery Speed: ~${order.estimatedDeliveryMinutes} mins promise", fontSize = 12.sp, color = Color.Gray)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            viewModel.assignPicker(order.id, "picker_1", "Suresh (Store Picker)")
                                            viewModel.updateOrderStatus(order.id, "PICKING")
                                            activePickingOrderId = order.id
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Open Order Picking Checklist", fontWeight = FontWeight.Bold)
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

@Composable
fun PickerItemChecklistSheet(
    orderId: Long,
    viewModel: TownKartViewModel,
    onBack: () -> Unit,
    onPackedComplete: () -> Unit
) {
    val items by viewModel.getOrderItems(orderId).collectAsState(initial = emptyList())
    val allPicked = items.isNotEmpty() && items.all { it.isPicked }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Order Items Checklist", fontWeight = FontWeight.Black, fontSize = 18.sp)
            TextButton(onClick = onBack) { Text("Close") }
        }

        Text(text = "Collect items from store shelves and check each item off", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items) { item ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isPicked) Color(0xFFE8F5E9) else Color(0xFFF9FAFB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isPicked,
                            onCheckedChange = { viewModel.toggleItemPicked(item.id, it) },
                            colors = CheckboxDefaults.colors(checkedColor = TownKartGreen)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        AsyncImage(
                            model = item.productImage,
                            contentDescription = item.productName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.productName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "Qty: ${item.quantity} x ${item.unit}", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = TownKartGreen)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onPackedComplete,
            enabled = allPicked,
            colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Seal & Mark Order PACKED", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
