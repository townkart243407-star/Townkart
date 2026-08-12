package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoreSettingsEntity
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun StoreSettingsScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentSettings by viewModel.storeSettings.collectAsState()

    var storeName by remember(currentSettings) { mutableStateOf(currentSettings?.storeName ?: "TownKart Central Hub") }
    var openingTime by remember(currentSettings) { mutableStateOf(currentSettings?.openingTime ?: "06:00 AM") }
    var closingTime by remember(currentSettings) { mutableStateOf(currentSettings?.closingTime ?: "11:00 PM") }
    var baseDeliveryCharge by remember(currentSettings) { mutableStateOf(currentSettings?.baseDeliveryCharge?.toInt()?.toString() ?: "15") }
    var freeDeliveryThreshold by remember(currentSettings) { mutableStateOf(currentSettings?.freeDeliveryThreshold?.toInt()?.toString() ?: "299") }
    var estDeliveryTime by remember(currentSettings) { mutableStateOf(currentSettings?.estimatedDeliveryTimeMinutes?.toString() ?: "10") }
    var partnerEarning by remember(currentSettings) { mutableStateOf(currentSettings?.perOrderPartnerEarning?.toInt()?.toString() ?: "35") }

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
                Text(text = "Store & Delivery Configuration", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "General Store Info", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Store Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = openingTime,
                            onValueChange = { openingTime = it },
                            label = { Text("Opening Hours") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = closingTime,
                            onValueChange = { closingTime = it },
                            label = { Text("Closing Hours") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Delivery & Fee Rules", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = baseDeliveryCharge,
                            onValueChange = { baseDeliveryCharge = it },
                            label = { Text("Base Delivery Charge (₹)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = freeDeliveryThreshold,
                            onValueChange = { freeDeliveryThreshold = it },
                            label = { Text("Free Delivery Threshold (₹)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = estDeliveryTime,
                            onValueChange = { estDeliveryTime = it },
                            label = { Text("Estimated Speed (Mins)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = partnerEarning,
                            onValueChange = { partnerEarning = it },
                            label = { Text("Rider Fee / Order (₹)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val updated = (currentSettings ?: StoreSettingsEntity()).copy(
                        storeName = storeName,
                        openingTime = openingTime,
                        closingTime = closingTime,
                        baseDeliveryCharge = baseDeliveryCharge.toDoubleOrNull() ?: 15.0,
                        freeDeliveryThreshold = freeDeliveryThreshold.toDoubleOrNull() ?: 299.0,
                        estimatedDeliveryTimeMinutes = estDeliveryTime.toIntOrNull() ?: 10,
                        perOrderPartnerEarning = partnerEarning.toDoubleOrNull() ?: 35.0
                    )
                    viewModel.saveStoreSettings(updated)
                    onBackClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save All Configuration", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
