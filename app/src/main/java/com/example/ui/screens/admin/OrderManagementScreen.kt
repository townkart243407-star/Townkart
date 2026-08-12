package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TwoWheeler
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
fun OrderManagementScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allOrders by viewModel.allOrders.collectAsState()

    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var selectedOrderForAction by remember { mutableStateOf<OrderEntity?>(null) }

    val filteredOrders = remember(allOrders, selectedStatusFilter) {
        if (selectedStatusFilter == "ALL") allOrders
        else allOrders.filter { it.orderStatus == selectedStatusFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Admin Order Dispatch Center",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                ScrollableTabRow(
                    selectedTabIndex = listOf("ALL", "PLACED", "CONFIRMED", "PICKING", "PACKED", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED").indexOf(selectedStatusFilter)
                ) {
                    listOf("ALL", "PLACED", "CONFIRMED", "PICKING", "PACKED", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED").forEach { status ->
                        Tab(
                            selected = selectedStatusFilter == status,
                            onClick = { selectedStatusFilter = status },
                            text = { Text(status) }
                        )
                    }
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No orders found in '$selectedStatusFilter'",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredOrders) { order ->
                    AdminOrderCard(
                        order = order,
                        onActionClick = { selectedOrderForAction = order }
                    )
                }
            }
        }

        // Action Modal
        if (selectedOrderForAction != null) {
            AdminOrderActionDialog(
                order = selectedOrderForAction!!,
                onDismiss = { selectedOrderForAction = null },
                onUpdateStatus = { status ->
                    viewModel.updateOrderStatus(selectedOrderForAction!!.id, status)
                    selectedOrderForAction = null
                },
                onAssignPicker = { pickerName ->
                    viewModel.assignPicker(selectedOrderForAction!!.id, "picker_1", pickerName)
                    selectedOrderForAction = null
                },
                onAssignRider = { partnerName ->
                    viewModel.assignDeliveryPartner(selectedOrderForAction!!.id, "partner_1", partnerName, "+91 95555 44444")
                    selectedOrderForAction = null
                }
            )
        }
    }
}

@Composable
fun AdminOrderCard(
    order: OrderEntity,
    onActionClick: () -> Unit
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
                    fontSize = 15.sp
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

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Customer: ${order.customerName} (${order.customerPhone})",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = "Address: ${order.addressText}",
                fontSize = 12.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Amount: ₹${order.grandTotal.toInt()} • ${order.paymentMethod} (${order.paymentStatus})",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TownKartGreen
            )

            if (order.assignedPickerName.isNotBlank()) {
                Text(text = "Picker: ${order.assignedPickerName}", fontSize = 11.sp, color = Color.Gray)
            }
            if (order.deliveryPartnerName.isNotBlank()) {
                Text(text = "Rider: ${order.deliveryPartnerName}", fontSize = 11.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onActionClick,
                colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Manage Status & Assign Staff", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminOrderActionDialog(
    order: OrderEntity,
    onDismiss: () -> Unit,
    onUpdateStatus: (String) -> Unit,
    onAssignPicker: (String) -> Unit,
    onAssignRider: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Order #${order.orderNumber} Control", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Current Status: ${order.orderStatus}", fontWeight = FontWeight.Bold)

                Divider()

                Text("Workflow Actions:", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                if (order.orderStatus == "PLACED") {
                    Button(
                        onClick = { onUpdateStatus("CONFIRMED") },
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("1. Confirm Order")
                    }
                }

                if (order.orderStatus == "CONFIRMED") {
                    Button(
                        onClick = {
                            onAssignPicker("Suresh (Store Picker)")
                            onUpdateStatus("PICKING")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("2. Assign Store Picker (Suresh)")
                    }
                }

                if (order.orderStatus == "PACKED" || order.orderStatus == "PICKING") {
                    Button(
                        onClick = {
                            onAssignRider("Vikram (TownKart Rider)")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("3. Assign Delivery Partner (Vikram) & Dispatch")
                    }
                }

                if (order.orderStatus == "OUT_FOR_DELIVERY") {
                    Button(
                        onClick = { onUpdateStatus("DELIVERED") },
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("4. Mark Delivered")
                    }
                }

                OutlinedButton(
                    onClick = { onUpdateStatus("CANCELLED") },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel Order")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
