package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.BannerEntity
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.components.ProductCard
import com.example.ui.theme.TownKartGreen
import com.example.ui.theme.TownKartGreenDark
import com.example.ui.viewmodel.TownKartViewModel

@Composable
fun HomeScreen(
    viewModel: TownKartViewModel,
    onNavigateToSearch: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onProductClick: (ProductEntity) -> Unit,
    onAddressClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val storeSettings by viewModel.storeSettings.collectAsState()
    val selectedAddress by viewModel.selectedAddress.collectAsState()

    val banners by viewModel.activeBanners.collectAsState()
    val categories by viewModel.activeCategories.collectAsState()
    val trendingProducts by viewModel.trendingProducts.collectAsState()
    val bestSellerProducts by viewModel.bestSellerProducts.collectAsState()
    val dealsProducts by viewModel.dealsProducts.collectAsState()
    val cartItems by viewModel.cartLineItems.collectAsState()
    val cartMap = remember(cartItems) { cartItems.associate { it.product.id to it.quantity } }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Store Closed Banner if applicable
        if (storeSettings?.isOpen == false) {
            Surface(
                color = Color(0xFFEF4444),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = "Closed",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TownKart is currently closed. Orders will open at ${storeSettings?.openingTime ?: "06:00 AM"}.",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Top Header
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Brand Header Row: Logo & Profile
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo and Location
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onAddressClick() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(com.example.ui.theme.TownKartGreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = TownKartGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Delivery in 10 mins",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = com.example.ui.theme.TownKartNavy
                                )
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Select",
                                    tint = com.example.ui.theme.TownKartNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = selectedAddress?.let { "${it.title}: ${it.fullAddress}" } ?: "Select Delivery Location",
                                fontSize = 11.sp,
                                color = com.example.ui.theme.TownKartNavyMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.TownKartGreenLight)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = com.example.ui.theme.TownKartNavy,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(com.example.ui.theme.TownKartBackground)
                        .border(1.dp, com.example.ui.theme.TownKartBorder, RoundedCornerShape(12.dp))
                        .clickable { onNavigateToSearch() }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = com.example.ui.theme.TownKartNavy,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Search 'Milk', 'Maggi', 'Chips' or 'Butter'",
                            color = com.example.ui.theme.TownKartNavyMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Scrollable Body
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp)
        ) {
            // Hero Banner Section
            if (banners.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(banners) { banner ->
                        HeroBannerCard(banner = banner)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Categories Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Explore Categories",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextTextButton(text = "See All", onClick = onNavigateToCategories)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Categories Grid / Row
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories) { category ->
                    CategoryItemPill(category = category, onClick = onNavigateToCategories)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Trending Products Section
            if (trendingProducts.isNotEmpty()) {
                SectionHeader(title = "Trending Right Now 🔥")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(trendingProducts) { product ->
                        ProductCard(
                            product = product,
                            cartQuantity = cartMap[product.id] ?: 0,
                            onAddToCart = { viewModel.addToCart(product.id) },
                            onRemoveFromCart = { viewModel.updateCartQuantity(product.id, (cartMap[product.id] ?: 1) - 1) },
                            onProductClick = { onProductClick(product) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Deals & Offers Section
            if (dealsProducts.isNotEmpty()) {
                SectionHeader(title = "Super Savings Deals ⚡")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(dealsProducts) { product ->
                        ProductCard(
                            product = product,
                            cartQuantity = cartMap[product.id] ?: 0,
                            onAddToCart = { viewModel.addToCart(product.id) },
                            onRemoveFromCart = { viewModel.updateCartQuantity(product.id, (cartMap[product.id] ?: 1) - 1) },
                            onProductClick = { onProductClick(product) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Best Sellers Section
            if (bestSellerProducts.isNotEmpty()) {
                SectionHeader(title = "Town Best Sellers ⭐")
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bestSellerProducts) { product ->
                        ProductCard(
                            product = product,
                            cartQuantity = cartMap[product.id] ?: 0,
                            onAddToCart = { viewModel.addToCart(product.id) },
                            onRemoveFromCart = { viewModel.updateCartQuantity(product.id, (cartMap[product.id] ?: 1) - 1) },
                            onProductClick = { onProductClick(product) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeroBannerCard(banner: BannerEntity) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(130.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = banner.imageUrl,
                contentDescription = banner.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.75f), Color.Transparent)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp)
                    .width(180.dp)
            ) {
                Text(
                    text = banner.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = banner.subtitle,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun CategoryItemPill(category: CategoryEntity, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(Color(0xFFE8F5E9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (category.iconName) {
                    "eco" -> Icons.Default.Eco
                    "fastfood" -> Icons.Default.Fastfood
                    "local_cafe" -> Icons.Default.LocalCafe
                    "ramen_dining" -> Icons.Default.RamenDining
                    "cake" -> Icons.Default.Cake
                    "bakery_dining" -> Icons.Default.BakeryDining
                    "spa" -> Icons.Default.Spa
                    "cleaning_services" -> Icons.Default.CleaningServices
                    "grain" -> Icons.Default.Grain
                    "icecream" -> Icons.Default.Icecream
                    else -> Icons.Default.LocalDrink
                },
                contentDescription = category.name,
                tint = TownKartGreen,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = category.name,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
fun TextTextButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = TownKartGreen,
        modifier = Modifier.clickable { onClick() }
    )
}
