package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CategoryEntity
import com.example.ui.theme.TownKartGreen
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun CategoryManagementScreen(
    viewModel: TownKartViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categories by viewModel.allCategories.collectAsState()

    var isAddingNew by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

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
                    Text(text = "Manage Categories (${categories.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
            items(categories) { category ->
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
                            Text(text = category.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = "Icon: ${category.iconName} • Order: ${category.displayOrder}", fontSize = 11.sp, color = Color.Gray)
                        }

                        IconButton(onClick = { editingCategory = category }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = TownKartGreen)
                        }

                        IconButton(onClick = { viewModel.deleteCategory(category) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                        }
                    }
                }
            }
        }

        if (isAddingNew || editingCategory != null) {
            CategoryEditDialog(
                category = editingCategory,
                onDismiss = {
                    isAddingNew = false
                    editingCategory = null
                },
                onSave = { updated ->
                    viewModel.saveCategory(updated)
                    isAddingNew = false
                    editingCategory = null
                }
            )
        }
    }
}

@Composable
fun CategoryEditDialog(
    category: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    var name by remember { mutableStateOf(category?.name ?: "") }
    var iconName by remember { mutableStateOf(category?.iconName ?: "local_cafe") }
    var displayOrderStr by remember { mutableStateOf(category?.displayOrder?.toString() ?: "1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (category == null) "Add Category" else "Edit Category", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Category Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = iconName, onValueChange = { iconName = it }, label = { Text("Icon Key (eco, fastfood, cake, etc)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = displayOrderStr, onValueChange = { displayOrderStr = it }, label = { Text("Display Order Index") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cat = (category ?: CategoryEntity(name = "", iconName = "")).copy(
                        name = name,
                        iconName = iconName,
                        displayOrder = displayOrderStr.toIntOrNull() ?: 1
                    )
                    onSave(cat)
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
