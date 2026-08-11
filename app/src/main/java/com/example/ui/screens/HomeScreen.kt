package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.components.AppFooter
import com.example.ui.components.ProductCard
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun HomeScreen(
    trendingProducts: List<Product>,
    newArrivals: List<Product>,
    bestsellers: List<Product>,
    saleProducts: List<Product>,
    wishlistProductIds: Set<Long>,
    onProductClick: (Long) -> Unit,
    onWishlistToggle: (Long) -> Unit,
    onQuickViewClick: (Product) -> Unit,
    onAddToCart: (Product, String, String) -> Unit,
    onCategoryClick: (String) -> Unit,
    onStaticPageClick: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .testTag("home_screen")
    ) {
        // Hero Banner Section
        HeroBannerSection(
            onShopTShirts = { onCategoryClick("Printed T-Shirts") },
            onExploreCollection = { onCategoryClick("Oversized T-Shirts") }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Feature Highlights Bar
        FeatureHighlightsBar()

        Spacer(modifier = Modifier.height(24.dp))

        // Shop by Category Grid
        CategorySection(onCategoryClick = onCategoryClick)

        Spacer(modifier = Modifier.height(28.dp))

        // Trending Now Section
        ProductCarouselSection(
            title = "🔥 TRENDING NOW",
            subtitle = "Streetwear pieces everyone is copping this week",
            products = trendingProducts,
            wishlistProductIds = wishlistProductIds,
            onProductClick = onProductClick,
            onWishlistToggle = onWishlistToggle,
            onQuickViewClick = onQuickViewClick,
            onAddToCart = onAddToCart,
            onViewAll = { onCategoryClick("Trending") }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Oversized Drop Banner
        OversizedPromoBanner(
            onExplore = { onCategoryClick("Oversized T-Shirts") }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // New Arrivals Section
        ProductCarouselSection(
            title = "✨ NEW ARRIVALS",
            subtitle = "Fresh graphic prints & 240 GSM heavy drops",
            products = newArrivals,
            wishlistProductIds = wishlistProductIds,
            onProductClick = onProductClick,
            onWishlistToggle = onWishlistToggle,
            onQuickViewClick = onQuickViewClick,
            onAddToCart = onAddToCart,
            onViewAll = { onCategoryClick("New Arrivals") }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Best Sellers Section
        ProductCarouselSection(
            title = "👑 BEST SELLERS",
            subtitle = "Top rated fits with highest repeat orders",
            products = bestsellers,
            wishlistProductIds = wishlistProductIds,
            onProductClick = onProductClick,
            onWishlistToggle = onWishlistToggle,
            onQuickViewClick = onQuickViewClick,
            onAddToCart = onAddToCart,
            onViewAll = { onCategoryClick("Best Sellers") }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Brand Story
        BrandStorySection()

        Spacer(modifier = Modifier.height(28.dp))

        // Sale & Limited Edition
        ProductCarouselSection(
            title = "🏷️ LIMITED EDITION & SALE",
            subtitle = "Exclusive stock - up to 45% OFF",
            products = saleProducts,
            wishlistProductIds = wishlistProductIds,
            onProductClick = onProductClick,
            onWishlistToggle = onWishlistToggle,
            onQuickViewClick = onQuickViewClick,
            onAddToCart = onAddToCart,
            onViewAll = { onCategoryClick("Sale") }
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Customer Reviews & Fashion Gallery
        InstagramGallerySection()

        Spacer(modifier = Modifier.height(32.dp))

        // Footer
        AppFooter(
            onCategoryClick = onCategoryClick,
            onStaticPageClick = onStaticPageClick
        )
    }
}

@Composable
fun HeroBannerSection(
    onShopTShirts: () -> Unit,
    onExploreCollection: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("hero_banner"),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF220909),
                            Color(0xFF0F0B10),
                            Color(0xFF000000)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterStart),
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    color = CrimsonPrimary,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "NEW SEASON DROP 2026",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "WEAR YOUR\nATTITUDE",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    lineHeight = 36.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Premium 240 GSM heavyweight streetwear designed for your everyday statement.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onShopTShirts,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("hero_shop_tshirts_btn")
                    ) {
                        Text(text = "SHOP T-SHIRTS", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onExploreCollection,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(text = "OVERSIZED DROP", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureHighlightsBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FeatureItem(icon = Icons.Outlined.LocalShipping, title = "FREE SHIPPING", subtitle = "Orders above ₹999")
        FeatureItem(icon = Icons.Outlined.Verified, title = "100% COTTON", subtitle = "240 GSM Bio-washed")
        FeatureItem(icon = Icons.Outlined.Autorenew, title = "7-DAY RETURNS", subtitle = "Hassle free replacement")
    }
}

@Composable
fun FeatureItem(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            Text(text = subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 8.sp)
        }
    }
}

@Composable
fun CategorySection(onCategoryClick: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "EXPLORE CATEGORIES",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )
        Spacer(modifier = Modifier.height(12.dp))

        val catList = listOf(
            Triple("Printed T-Shirts", "GRAPHIC TEES", "🔥"),
            Triple("Oversized T-Shirts", "OVERSIZED TEES", "⚡"),
            Triple("Shirts", "STYLISH SHIRTS", "✨"),
            Triple("Jackets", "STREET JACKETS", "🧥")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            catList.forEach { (catName, label, emoji) ->
                Card(
                    onClick = { onCategoryClick(catName) },
                    modifier = Modifier
                        .weight(1f)
                        .height(85.dp)
                        .testTag("category_card_$catName"),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = emoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCarouselSection(
    title: String,
    subtitle: String,
    products: List<Product>,
    wishlistProductIds: Set<Long>,
    onProductClick: (Long) -> Unit,
    onWishlistToggle: (Long) -> Unit,
    onQuickViewClick: (Product) -> Unit,
    onAddToCart: (Product, String, String) -> Unit,
    onViewAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
            TextButton(onClick = onViewAll) {
                Text(text = "VIEW ALL", fontWeight = FontWeight.Bold, color = CrimsonPrimary, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products) { product ->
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
                    },
                    modifier = Modifier.width(180.dp)
                )
            }
        }
    }
}

@Composable
fun OversizedPromoBanner(onExplore: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .height(140.dp)
            .clickable { onExplore() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(CrimsonPrimary, Color(0xFF880E4F))
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HEAVYWEIGHT 240 GSM",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "OVERSIZED STREET DROPS",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Boxy fits, dropped shoulders & bio-washed cotton",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun BrandStorySection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "OUR BRAND STORY",
                style = MaterialTheme.typography.labelLarge,
                color = GoldAccent,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Born on the streets of India, TeeFusionIndian crafts premium heavyweight cotton streetwear.",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "We combine high-density screen prints, cyberpunk aesthetics, and relaxed boxy cuts to create clothing that speaks attitude. Every piece is built to withstand repeated wears and washes without losing color or structure.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun InstagramGallerySection() {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Text(
            text = "📸 TEEFUSION SQUAD",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )
        Text(
            text = "Tag @TeeFusionIndian on Instagram to get featured",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val handles = listOf("@karan_street", "@ananya_fits", "@rohit_vibe")
            handles.forEach { handle ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Text(
                            text = handle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
