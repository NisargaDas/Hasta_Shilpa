package com.example.hasta_shilpa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.hasta_shilpa.model.Product
import com.example.hasta_shilpa.model.UiState
import com.example.hasta_shilpa.ui.MarketplaceViewModel

@Composable
fun MarketplaceScreen(
    viewModel: MarketplaceViewModel,
    onNavigateToAddProduct: () -> Unit,
    onNavigateToEditProduct: (String) -> Unit
) {
    val productsState by viewModel.products.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5DC)) // BackgroundBeige
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Marketplace",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 36.sp
                    ),
                    color = Color(0xFF3E2723), // BrownDark
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Handcrafted creations by artisans",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF7D6B68) // TextLight
                )
            }
            
            Button(
                onClick = onNavigateToAddProduct,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = productsState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF5D4037))
                }
                is UiState.Empty -> {
                    EmptyMarketplace(onNavigateToAddProduct)
                }
                is UiState.Success<List<Product>> -> {
                    val products = state.data
                    if (products.isEmpty()) {
                        EmptyMarketplace(onNavigateToAddProduct)
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(products) { product ->
                                MarketplaceProductCard(
                                    product = product,
                                    onEditClick = { onNavigateToEditProduct(product.productId) }
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Text(
                        text = state.message,
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                else -> { /* Idle */ }
            }
        }
    }
}

@Composable
fun EmptyMarketplace(onNavigateToAddProduct: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            .border(
                width = 1.dp,
                color = Color(0xFF7D6B68).copy(alpha = 0.2f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Storefront,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Color(0xFF5D4037)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "No products yet",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3E2723)
            )
            Text(
                "Be the first to list a creation.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF7D6B68)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onNavigateToAddProduct,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Add product", modifier = Modifier.padding(horizontal = 8.dp))
            }
        }
    }
}

@Composable
fun MarketplaceProductCard(
    product: Product,
    onEditClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color(0xFFEFEBE9))
            ) {
                if (product.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        "No image",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF7D6B68),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = Color(0xFF3E2723),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = product.name.lowercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color(0xFF7D6B68)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "₹${product.price.toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFC9A227),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
