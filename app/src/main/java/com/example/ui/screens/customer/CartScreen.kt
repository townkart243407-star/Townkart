package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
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
import com.example.ui.components.QuantitySelector
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.CartLineItem
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun CartScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cartItems by viewModel.cartLineItems.collectAsState()
    val itemTotal by viewModel.cartItemTotal.collectAsState()
    val deliveryCharge by viewModel.calculatedDeliveryCharge.collectAsState()
    val couponDiscount by viewModel.calculatedCouponDiscount.collectAsState()
    val grandTotal by viewModel.grandTotal.collectAsState()
    val appliedCoupon by viewModel.appliedCoupon.collectAsState()
    val couponMessage by viewModel.couponMessage.collectAsState()

    var couponInput by remember { mutableStateOf("") }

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
                    text = "My Cart (${cartItems.size} items)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = com.example.ui.theme.TownKartNavy
                )
            }
        }

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = "Empty Cart",
                        tint = Color.Gray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Your cart is empty!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Explore categories & add items to your basket.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onBackClick,
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
                    ) {
                        Text("Start Shopping", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Free Delivery Banner Progress
                item {
                    val threshold = 299.0
                    if (itemTotal < threshold) {
                        val needed = threshold - itemTotal
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Add ₹${needed.toInt()} more items to unlock FREE Delivery!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = TownKartGreen
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "🎉 Congratulations! You unlocked FREE Delivery!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TownKartGreen
                                )
                            }
                        }
                    }
                }

                // Cart Product List Items
                items(cartItems) { lineItem ->
                    CartItemRow(
                        lineItem = lineItem,
                        onAdd = { viewModel.addToCart(lineItem.product.id) },
                        onRemove = { viewModel.updateCartQuantity(lineItem.product.id, lineItem.quantity - 1) },
                        onDelete = { viewModel.removeFromCart(lineItem.product.id) }
                    )
                }

                // Coupon Code Section
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ConfirmationNumber,
                                    contentDescription = "Coupon",
                                    tint = TownKartGreen
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Apply Coupon Code",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (appliedCoupon != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFE8F5E9))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Coupon '${appliedCoupon?.code}' Applied!",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TownKartGreen
                                        )
                                        Text(
                                            text = "You save ₹${couponDiscount.toInt()}",
                                            fontSize = 11.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                    TextButton(onClick = { viewModel.removeCoupon() }) {
                                        Text("Remove", color = Color.Red, fontSize = 12.sp)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = { couponInput = it },
                                        placeholder = { Text("e.g. WELCOME10", fontSize = 12.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.applyCouponCode(couponInput)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
                                    ) {
                                        Text("APPLY", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }

                                if (couponMessage != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = couponMessage ?: "",
                                        fontSize = 11.sp,
                                        color = if (appliedCoupon != null) TownKartGreen else Color.Red
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Quick suggestion chips
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SuggestionChip(
                                        onClick = {
                                            couponInput = "WELCOME10"
                                            viewModel.applyCouponCode("WELCOME10")
                                        },
                                        label = { Text("WELCOME10 (10% OFF)") }
                                    )
                                    SuggestionChip(
                                        onClick = {
                                            couponInput = "TOWNKART50"
                                            viewModel.applyCouponCode("TOWNKART50")
                                        },
                                        label = { Text("TOWNKART50 (₹50 OFF)") }
                                    )
                                }
                            }
                        }
                    }
                }

                // Bill Details Summary Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Bill Details",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            BillRow("Item Total", "₹${itemTotal.toInt()}")
                            BillRow(
                                "Delivery Charge",
                                if (deliveryCharge == 0.0) "FREE" else "₹${deliveryCharge.toInt()}",
                                isFree = deliveryCharge == 0.0
                            )
                            BillRow("Handling / Platform Fee", "₹5")
                            if (couponDiscount > 0) {
                                BillRow("Coupon Discount", "-₹${couponDiscount.toInt()}", isDiscount = true)
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "To Pay",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = com.example.ui.theme.TownKartNavy
                                )
                                Text(
                                    text = "₹${grandTotal.toInt()}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = com.example.ui.theme.TownKartNavy
                                )
                            }
                        }
                    }
                }
            }

            // Checkout Bottom Bar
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
                        Text(
                            text = "Grand Total",
                            fontSize = 11.sp,
                            color = com.example.ui.theme.TownKartNavyMuted
                        )
                        Text(
                            text = "₹${grandTotal.toInt()}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = com.example.ui.theme.TownKartNavy
                        )
                    }

                    Button(
                        onClick = onCheckoutClick,
                        modifier = Modifier
                            .height(48.dp)
                            .width(180.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Proceed Checkout",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    lineItem: CartLineItem,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = lineItem.product.imageUrl,
                contentDescription = lineItem.product.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF9FAFB))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lineItem.product.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = lineItem.product.unit,
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Text(
                    text = "₹${(lineItem.product.sellingPrice * lineItem.quantity).toInt()}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TownKartGreen
                )
            }

            QuantitySelector(
                quantity = lineItem.quantity,
                onAdd = onAdd,
                onRemove = onRemove
            )
        }
    }
}

@Composable
private fun BillRow(label: String, value: String, isDiscount: Boolean = false, isFree: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = Color.DarkGray)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDiscount || isFree) TownKartGreen else Color.Black
        )
    }
}
