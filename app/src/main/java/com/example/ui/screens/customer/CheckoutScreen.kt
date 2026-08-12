package com.example.ui.screens.customer

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.QrCode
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
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun CheckoutScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    onOrderPlacedSuccess: (Long) -> Unit,
    onAddressManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storeSettings by viewModel.storeSettings.collectAsState()
    val selectedAddress by viewModel.selectedAddress.collectAsState()
    val cartItems by viewModel.cartLineItems.collectAsState()

    val itemTotal by viewModel.cartItemTotal.collectAsState()
    val deliveryCharge by viewModel.calculatedDeliveryCharge.collectAsState()
    val couponDiscount by viewModel.calculatedCouponDiscount.collectAsState()
    val grandTotal by viewModel.grandTotal.collectAsState()

    var paymentMethod by remember { mutableStateOf("COD") } // COD vs UPI_ONLINE
    var isProcessingPayment by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                    text = "Checkout",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Store Closed Warning Banner
            if (storeSettings?.isOpen == false) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "TownKart is currently closed. Please order during store hours (${storeSettings?.openingTime} - ${storeSettings?.closingTime}).",
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Delivery Address Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = TownKartGreen
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Delivery Address",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        TextButton(onClick = onAddressManageClick) {
                            Text("Change", color = TownKartGreen, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (selectedAddress != null) {
                        Text(
                            text = "${selectedAddress?.title}: ${selectedAddress?.receiverName} (${selectedAddress?.receiverPhone})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedAddress?.fullAddress ?: "",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    } else {
                        Text(
                            text = "No address selected. Tap 'Change' to add address.",
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Payment Method Selector Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Select Payment Method",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // COD Option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (paymentMethod == "COD") com.example.ui.theme.TownKartGreenLight else Color.Transparent)
                            .border(
                                width = if (paymentMethod == "COD") 2.dp else 1.dp,
                                color = if (paymentMethod == "COD") TownKartGreen else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { paymentMethod = "COD" }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = paymentMethod == "COD",
                            onClick = { paymentMethod = "COD" },
                            colors = RadioButtonDefaults.colors(selectedColor = TownKartGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.Money, contentDescription = "COD", tint = TownKartGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Cash on Delivery (COD)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = com.example.ui.theme.TownKartNavy)
                            Text(text = "Pay cash or UPI at doorstep", fontSize = 11.sp, color = com.example.ui.theme.TownKartNavyMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // UPI / Online Option
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (paymentMethod == "UPI_ONLINE") com.example.ui.theme.TownKartGreenLight else Color.Transparent)
                            .border(
                                width = if (paymentMethod == "UPI_ONLINE") 2.dp else 1.dp,
                                color = if (paymentMethod == "UPI_ONLINE") TownKartGreen else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { paymentMethod = "UPI_ONLINE" }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = paymentMethod == "UPI_ONLINE",
                            onClick = { paymentMethod = "UPI_ONLINE" },
                            colors = RadioButtonDefaults.colors(selectedColor = TownKartGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.QrCode, contentDescription = "UPI", tint = TownKartGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "UPI / Card / NetBanking", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = com.example.ui.theme.TownKartNavy)
                            Text(text = "Instant 100% verified digital payment", fontSize = 11.sp, color = com.example.ui.theme.TownKartNavyMuted)
                        }
                    }
                }
            }

            // Order Summary List Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Order Items (${cartItems.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.quantity}x ${item.product.name}",
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "₹${(item.product.sellingPrice * item.quantity).toInt()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Payable Amount", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = "₹${grandTotal.toInt()}", fontWeight = FontWeight.Black, fontSize = 16.sp, color = TownKartGreen)
                    }
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = Color.Red,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Place Order Bottom Action
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Total Amount", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "₹${grandTotal.toInt()}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = {
                        errorMessage = null
                        if (storeSettings?.isOpen == false) {
                            errorMessage = "Store is currently closed."
                            return@Button
                        }
                        if (selectedAddress == null) {
                            errorMessage = "Please select or add a delivery address."
                            return@Button
                        }

                        isProcessingPayment = true
                        viewModel.placeOrder(
                            paymentMethod = paymentMethod,
                            onSuccess = { orderId ->
                                isProcessingPayment = false
                                onOrderPlacedSuccess(orderId)
                            },
                            onError = { err ->
                                isProcessingPayment = false
                                errorMessage = err
                            }
                        )
                    },
                    enabled = !isProcessingPayment && storeSettings?.isOpen == true && selectedAddress != null,
                    modifier = Modifier
                        .height(48.dp)
                        .width(180.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isProcessingPayment) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = if (paymentMethod == "COD") "PLACE ORDER" else "PAY & PLACE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
