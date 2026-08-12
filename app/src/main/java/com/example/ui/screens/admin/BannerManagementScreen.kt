package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.data.BannerEntity
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun BannerManagementScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val banners by viewModel.activeBanners.collectAsState()

    var isAddingNew by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<BannerEntity?>(null) }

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
                    Text(text = "Manage Banners (${banners.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(banners) { banner ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        AsyncImage(
                            model = banner.imageUrl,
                            contentDescription = banner.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = banner.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = banner.subtitle, fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { editingBanner = banner }) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = TownKartGreen)
                            }
                            IconButton(onClick = { viewModel.deleteBanner(banner) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                            }
                        }
                    }
                }
            }
        }

        if (isAddingNew || editingBanner != null) {
            BannerEditDialog(
                banner = editingBanner,
                onDismiss = {
                    isAddingNew = false
                    editingBanner = null
                },
                onSave = { updated ->
                    viewModel.saveBanner(updated)
                    isAddingNew = false
                    editingBanner = null
                }
            )
        }
    }
}

@Composable
fun BannerEditDialog(
    banner: BannerEntity?,
    onDismiss: () -> Unit,
    onSave: (BannerEntity) -> Unit
) {
    var title by remember { mutableStateOf(banner?.title ?: "") }
    var subtitle by remember { mutableStateOf(banner?.subtitle ?: "") }
    var imageUrl by remember { mutableStateOf(banner?.imageUrl ?: "https://images.unsplash.com/photo-1542838132-92c53300491e?w=800") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (banner == null) "Add Banner" else "Edit Banner", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Banner Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Banner Subtitle") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ban = (banner ?: BannerEntity(title = "", subtitle = "", imageUrl = "")).copy(
                        title = title,
                        subtitle = subtitle,
                        imageUrl = imageUrl
                    )
                    onSave(ban)
                },
                colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
