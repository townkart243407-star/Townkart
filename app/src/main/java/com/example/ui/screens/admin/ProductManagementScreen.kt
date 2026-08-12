package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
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
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun ProductManagementScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allProducts by viewModel.allProducts.collectAsState()
    val categories by viewModel.allCategories.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var isAddingNew by remember { mutableStateOf(false) }

    val filteredList = remember(allProducts, searchQuery) {
        if (searchQuery.isBlank()) allProducts
        else allProducts.filter { it.name.contains(searchQuery, ignoreCase = true) || it.brand.contains(searchQuery, ignoreCase = true) }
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
            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBackClick) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            text = "Catalog (${allProducts.size} Products)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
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

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search catalog...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredList) { product ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF9FAFB))
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "${product.brand} • ${product.unit} • Stock: ${product.stock}", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "Price: ₹${product.sellingPrice.toInt()} (MRP ₹${product.mrp.toInt()})", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TownKartGreen)
                        }

                        IconButton(onClick = { editingProduct = product }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = TownKartGreen)
                        }

                        IconButton(onClick = { viewModel.deleteProduct(product) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }

        if (isAddingNew || editingProduct != null) {
            ProductEditDialog(
                product = editingProduct,
                categories = categories,
                onDismiss = {
                    isAddingNew = false
                    editingProduct = null
                },
                onSave = { updated ->
                    viewModel.saveProduct(updated)
                    isAddingNew = false
                    editingProduct = null
                }
            )
        }
    }
}

@Composable
fun ProductEditDialog(
    product: ProductEntity?,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var brand by remember { mutableStateOf(product?.brand ?: "") }
    var categoryName by remember { mutableStateOf(product?.categoryName ?: (categories.firstOrNull()?.name ?: "Dairy & Milk")) }
    var mrpStr by remember { mutableStateOf(product?.mrp?.toInt()?.toString() ?: "50") }
    var priceStr by remember { mutableStateOf(product?.sellingPrice?.toInt()?.toString() ?: "45") }
    var unit by remember { mutableStateOf(product?.unit ?: "500 ml") }
    var stockStr by remember { mutableStateOf(product?.stock?.toString() ?: "50") }
    var imageUrl by remember { mutableStateOf(product?.imageUrl ?: "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=500") }
    var isTrending by remember { mutableStateOf(product?.isTrending ?: false) }
    var isBestSeller by remember { mutableStateOf(product?.isBestSeller ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "Add New Product" else "Edit Product", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = categoryName, onValueChange = { categoryName = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = mrpStr, onValueChange = { mrpStr = it }, label = { Text("MRP (₹)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Selling Price (₹)") }, modifier = Modifier.weight(1f))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit / Pack Size") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = stockStr, onValueChange = { stockStr = it }, label = { Text("Stock Quantity") }, modifier = Modifier.weight(1f))
                }

                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL") }, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isTrending, onCheckedChange = { isTrending = it })
                    Text("Trending", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Checkbox(checked = isBestSeller, onCheckedChange = { isBestSeller = it })
                    Text("Best Seller", fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mrp = mrpStr.toDoubleOrNull() ?: 50.0
                    val price = priceStr.toDoubleOrNull() ?: 45.0
                    val stock = stockStr.toIntOrNull() ?: 50
                    val discount = if (mrp > price) (((mrp - price) / mrp) * 100).toInt() else 0

                    val newProd = (product ?: ProductEntity(
                        name = "", brand = "", categoryName = "", mrp = 0.0, sellingPrice = 0.0, discountPercent = 0, unit = "", stock = 0, imageUrl = ""
                    )).copy(
                        name = name,
                        brand = brand,
                        categoryName = categoryName,
                        mrp = mrp,
                        sellingPrice = price,
                        discountPercent = discount,
                        unit = unit,
                        stock = stock,
                        imageUrl = imageUrl,
                        isTrending = isTrending,
                        isBestSeller = isBestSeller,
                        isAvailable = stock > 0
                    )
                    onSave(newProd)
                },
                colors = ButtonDefaults.buttonColors(containerColor = TownKartGreen)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
