package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.ui.components.ProductCard
import com.example.ui.theme.CrimsonPrimary

@Composable
fun WishlistScreen(
    allProducts: List<Product>,
    wishlistProductIds: Set<Long>,
    onProductClick: (Long) -> Unit,
    onWishlistToggle: (Long) -> Unit,
    onQuickViewClick: (Product) -> Unit,
    onAddToCart: (Product, String, String) -> Unit,
    onExplore: () -> Unit
) {
    val wishlistedProducts = allProducts.filter { wishlistProductIds.contains(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("wishlist_screen")
    ) {
        Text(
            text = "YOUR WISHLIST (${wishlistedProducts.size})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (wishlistedProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "YOUR WISHLIST IS EMPTY", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Save your favourite graphic tees, oversized fits & jackets to copping later.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onExplore, colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)) {
                        Text(text = "EXPLORE DROPS", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(wishlistedProducts) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = true,
                        onCardClick = { onProductClick(product.id) },
                        onWishlistToggle = { onWishlistToggle(product.id) },
                        onQuickViewClick = { onQuickViewClick(product) },
                        onAddToCartClick = {
                            val firstSize = product.sizesCsv.split(",").firstOrNull() ?: "L"
                            val firstColor = product.colorsCsv.split(",").firstOrNull() ?: "Black"
                            onAddToCart(product, firstSize, firstColor)
                        }
                    )
                }
            }
        }
    }
}
