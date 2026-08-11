package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.ui.components.FilterBottomSheet
import com.example.ui.components.ProductCard
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.viewmodel.FilterState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    categoryTitle: String,
    products: List<Product>,
    wishlistProductIds: Set<Long>,
    filterState: FilterState,
    onFilterChange: ((FilterState) -> FilterState) -> Unit,
    onResetFilter: () -> Unit,
    onProductClick: (Long) -> Unit,
    onWishlistToggle: (Long) -> Unit,
    onQuickViewClick: (Product) -> Unit,
    onAddToCart: (Product, String, String) -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }

    // Apply Client Filters
    val filteredProducts = remember(products, filterState, categoryTitle) {
        products.filter { p ->
            // Category filter
            val matchesCategory = when (categoryTitle) {
                "All" -> true
                "Trending" -> p.isTrending
                "New Arrivals" -> p.isNew
                "Best Sellers" -> p.isBestseller
                "Sale" -> p.isSale
                else -> p.category.equals(categoryTitle, ignoreCase = true)
            }
            // Price filter
            val matchesPrice = p.price <= filterState.maxPrice
            // Size filter
            val matchesSize = if (filterState.selectedSizes.isEmpty()) true else {
                val sizes = p.sizesCsv.split(",").map { it.trim() }
                filterState.selectedSizes.any { sizes.contains(it) }
            }

            matchesCategory && matchesPrice && matchesSize
        }.let { list ->
            when (filterState.sortBy) {
                "Price Low to High" -> list.sortedBy { it.price }
                "Price High to Low" -> list.sortedByDescending { it.price }
                "Discount" -> list.sortedByDescending { it.discountPercent }
                "Newest" -> list.sortedByDescending { it.isNew }
                else -> list.sortedByDescending { it.rating }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
            .testTag("catalog_screen")
    ) {
        // Category Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = categoryTitle.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${filteredProducts.size} items found",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { showFilterSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("catalog_filter_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = "Filter",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "FILTER / SORT",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "👕", style = MaterialTheme.typography.displayLarge)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "No streetwear pieces match your filter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onResetFilter,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Text(text = "RESET ALL FILTERS", color = Color.White, fontWeight = FontWeight.Bold)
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
                items(filteredProducts) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = wishlistProductIds.contains(product.id),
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

        if (showFilterSheet) {
            FilterBottomSheet(
                filterState = filterState,
                onFilterChange = onFilterChange,
                onReset = onResetFilter,
                onDismiss = { showFilterSheet = false }
            )
        }
    }
}
