package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CouponEntity
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun CouponManagementScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coupons by viewModel.allCoupons.collectAsState()
    var isAddingNew by remember { mutableStateOf(false) }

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(text = "Manage Coupons (${coupons.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }

                FloatingActionButton(
                    onClick = { isAddingNew = true },
                    containerColor = TownKartGreen,
                    contentColor = Color.White,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(coupons) { coupon ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Code: ${coupon.code}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = TownKartGreen)
                            Text(text = coupon.description.ifBlank { "${coupon.discountType} Discount" }, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = "Min Order: ₹${coupon.minOrderValue.toInt()} • Max Discount: ₹${coupon.maxDiscount.toInt()}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Switch(
                            checked = coupon.isActive,
                            onCheckedChange = { active ->
                                viewModel.saveCoupon(coupon.copy(isActive = active))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = TownKartGreen)
                        )

                        IconButton(onClick = { viewModel.deleteCoupon(coupon) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }

        if (isAddingNew) {
            CouponCreateDialog(
                onDismiss = { isAddingNew = false },
                onSave = { newCoupon ->
                    viewModel.saveCoupon(newCoupon)
                    isAddingNew = false
                }
            )
        }
    }
}

@Composable
fun CouponCreateDialog(
    onDismiss: () -> Unit,
    onSave: (CouponEntity) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var discountType by remember { mutableStateOf("PERCENT") } // PERCENT vs FLAT
    var discountValueStr by remember { mutableStateOf("10") }
    var minOrderStr by remember { mutableStateOf("199") }
    var maxDiscStr by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Coupon Code", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = code, onValueChange = { code = it.uppercase() }, label = { Text("Coupon Code (e.g. FESTIVE20)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title Description") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = discountValueStr, onValueChange = { discountValueStr = it }, label = { Text("Discount Value") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = minOrderStr, onValueChange = { minOrderStr = it }, label = { Text("Min Order (₹)") }, modifier = Modifier.weight(1f))
                }

                OutlinedTextField(value = maxDiscStr, onValueChange = { maxDiscStr = it }, label = { Text("Max Discount Limit (₹)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank()) {
                        val coupon = CouponEntity(
                            code = code,
                            discountType = discountType,
                            discountValue = discountValueStr.toDoubleOrNull() ?: 10.0,
                            minOrderValue = minOrderStr.toDoubleOrNull() ?: 199.0,
                            maxDiscount = maxDiscStr.toDoubleOrNull() ?: 100.0,
                            description = title
                        )
                        onSave(coupon)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
            ) {
                Text("Save Coupon")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
