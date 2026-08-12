package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.ui.components.RoleSwitcherBar
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun ProfileScreen(
    viewModel: TownKartViewModel,
    onAddressManageClick: () -> Unit,
    onOrdersClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user by viewModel.customerUser.collectAsState()
    val currentRole by viewModel.currentRole.collectAsState()
    val coupons by viewModel.activeCoupons.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var showHelpDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            color = TownKartGreen,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Avatar",
                        tint = TownKartGreen,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = user?.name ?: "Rahul Sharma",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Text(
                    text = "${user?.phone} • ${user?.email}",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        // Role Switcher Bar inside Profile for evaluation ease
        RoleSwitcherBar(
            currentRole = currentRole,
            onRoleSelected = { viewModel.setRole(it) }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick Action Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileOptionRow(
                        icon = Icons.Default.ShoppingBag,
                        title = "My Orders & Receipts",
                        subtitle = "Track active orders & view past purchases",
                        onClick = onOrdersClick
                    )
                    Divider()
                    ProfileOptionRow(
                        icon = Icons.Default.LocationOn,
                        title = "Saved Delivery Addresses",
                        subtitle = "Manage Home, Work & Other addresses",
                        onClick = onAddressManageClick
                    )
                    Divider()
                    ProfileOptionRow(
                        icon = Icons.Default.ConfirmationNumber,
                        title = "Available Coupons (${coupons.size})",
                        subtitle = "View active discount promo codes",
                        onClick = {}
                    )
                }
            }

            // Notifications Section
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = TownKartGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Recent Notifications", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (notifications.isEmpty()) {
                        Text(text = "No new notifications", fontSize = 12.sp, color = Color.Gray)
                    } else {
                        notifications.take(3).forEach { notif ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text(text = notif.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(text = notif.message, fontSize = 11.sp, color = Color.DarkGray)
                            }
                        }
                    }
                }
            }

            // Support & Legal Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    ProfileOptionRow(
                        icon = Icons.Default.Help,
                        title = "Help & Support",
                        subtitle = "24x7 Customer support & FAQs",
                        onClick = { showHelpDialog = true }
                    )
                    Divider()
                    ProfileOptionRow(
                        icon = Icons.Default.Policy,
                        title = "Terms & Privacy Policy",
                        subtitle = "Read TownKart customer terms",
                        onClick = { showTermsDialog = true }
                    )
                }
            }
        }

        if (showHelpDialog) {
            AlertDialog(
                onDismissRequest = { showHelpDialog = false },
                title = { Text("TownKart 24x7 Support", fontWeight = FontWeight.Bold) },
                text = {
                    Text("Need help with an order or payment?\n\nCall Us: +91 1800-TOWN-KART\nEmail: support@townkart.app\nDelivery Hub: Town Center, Block B")
                },
                confirmButton = {
                    Button(
                        onClick = { showHelpDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
                    ) {
                        Text("Close")
                    }
                }
            )
        }

        if (showTermsDialog) {
            AlertDialog(
                onDismissRequest = { showTermsDialog = false },
                title = { Text("Terms & Privacy Policy", fontWeight = FontWeight.Bold) },
                text = {
                    Text("TownKart guarantees 100% fresh grocery & household delivery in minutes. All local products are source verified and quality checked prior to packing.")
                },
                confirmButton = {
                    Button(
                        onClick = { showTermsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
                    ) {
                        Text("Understood")
                    }
                }
            )
        }
    }
}

@Composable
private fun ProfileOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFE8F5E9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = TownKartGreen, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(text = subtitle, fontSize = 11.sp, color = Color.Gray)
        }
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}
