package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.ui.theme.*

@Composable
fun ProductCard(
    product: Product,
    isWishlisted: Boolean,
    onCardClick: () -> Unit,
    onWishlistToggle: () -> Unit,
    onQuickViewClick: () -> Unit,
    onAddToCartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isHovered by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCardClick() }
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Product Apparel Canvas Image Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E1E22),
                                Color(0xFF121214)
                            )
                        )
                    )
            ) {
                // Apparel Canvas Illustration
                ApparelIllustrationCanvas(
                    category = product.category,
                    primaryColorHex = if (product.colorsCsv.contains("Black")) "#111111" else "#EAEAEA",
                    isSecondaryView = isHovered
                )

                // Top Badges Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (product.isNew) {
                            BadgeChip("NEW", BadgeNewGreen)
                        }
                        if (product.isBestseller) {
                            BadgeChip("BESTSELLER", BadgeBestsellerOrange)
                        }
                        if (product.isLimitedEdition) {
                            BadgeChip("LIMITED", BadgeLimitedPurple)
                        }
                        if (product.isSale) {
                            BadgeChip("${product.discountPercent}% OFF", BadgeSaleRed)
                        }
                    }

                    // Wishlist Heart Icon
                    val scale by animateFloatAsState(targetValue = if (isWishlisted) 1.2f else 1.0f)
                    val iconTint by animateColorAsState(targetValue = if (isWishlisted) CrimsonPrimary else Color.White)

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable { onWishlistToggle() }
                            .scale(scale)
                            .testTag("wishlist_btn_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Quick View overlay button at bottom right
                IconButton(
                    onClick = onQuickViewClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(30.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        .testTag("quick_view_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = "Quick View",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Product Information
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.category.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent,
                    fontSize = 10.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Rating & Review Count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = GoldAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${product.rating}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "(${product.reviewCount})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Price Section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "₹${product.price.toInt()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "₹${product.originalPrice.toInt()}",
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = TextDecoration.LineThrough,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${product.discountPercent}% OFF",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Add to Cart Button
                Button(
                    onClick = onAddToCartClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .testTag("add_to_cart_btn_${product.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "ADD TO BAG",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun BadgeChip(text: String, containerColor: Color) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            fontSize = 9.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ApparelIllustrationCanvas(
    category: String,
    primaryColorHex: String,
    isSecondaryView: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val mainColor = if (primaryColorHex == "#111111") Color(0xFF222226) else Color(0xFFE8E8EC)
        val printColor = CrimsonPrimary

        when {
            category.contains("T-Shirt") || category.contains("Tee") -> {
                // Draw T-Shirt Silhouette
                val shirtPath = Path().apply {
                    moveTo(w * 0.35f, h * 0.22f)
                    quadraticTo(w * 0.5f, h * 0.28f, w * 0.65f, h * 0.22f)
                    lineTo(w * 0.82f, h * 0.34f)
                    lineTo(w * 0.74f, h * 0.46f)
                    lineTo(w * 0.68f, h * 0.42f)
                    lineTo(w * 0.68f, h * 0.85f)
                    lineTo(w * 0.32f, h * 0.85f)
                    lineTo(w * 0.32f, h * 0.42f)
                    lineTo(w * 0.26f, h * 0.46f)
                    lineTo(w * 0.18f, h * 0.34f)
                    close()
                }
                drawPath(shirtPath, color = mainColor)

                // Neckband
                drawCircle(
                    color = Color.Black.copy(alpha = 0.3f),
                    radius = w * 0.08f,
                    center = Offset(w * 0.5f, h * 0.22f)
                )

                // Streetwear Front Print / Back Graphic Print
                if (!isSecondaryView) {
                    // Front Typography Insignia Print
                    val printPath = Path().apply {
                        moveTo(w * 0.42f, h * 0.45f)
                        lineTo(w * 0.58f, h * 0.45f)
                        lineTo(w * 0.58f, h * 0.58f)
                        lineTo(w * 0.42f, h * 0.58f)
                        close()
                    }
                    drawPath(printPath, color = printColor)
                } else {
                    // Back Graphic Oversized Cyberpunk Art
                    drawCircle(
                        color = printColor,
                        radius = w * 0.12f,
                        center = Offset(w * 0.5f, h * 0.50f)
                    )
                }
            }
            category.contains("Shirt") -> {
                // Draw Collar Shirt
                val shirtPath = Path().apply {
                    moveTo(w * 0.35f, h * 0.25f)
                    lineTo(w * 0.65f, h * 0.25f)
                    lineTo(w * 0.78f, h * 0.38f)
                    lineTo(w * 0.70f, h * 0.46f)
                    lineTo(w * 0.66f, h * 0.42f)
                    lineTo(w * 0.66f, h * 0.85f)
                    lineTo(w * 0.34f, h * 0.85f)
                    lineTo(w * 0.34f, h * 0.42f)
                    lineTo(w * 0.30f, h * 0.46f)
                    lineTo(w * 0.22f, h * 0.38f)
                    close()
                }
                drawPath(shirtPath, color = mainColor)

                // Buttons Line
                drawLine(
                    color = Color.Gray,
                    start = Offset(w * 0.5f, h * 0.25f),
                    end = Offset(w * 0.5f, h * 0.85f),
                    strokeWidth = 2f
                )
            }
            else -> {
                // Jacket Outerwear
                val jacketPath = Path().apply {
                    moveTo(w * 0.32f, h * 0.20f)
                    lineTo(w * 0.68f, h * 0.20f)
                    lineTo(w * 0.85f, h * 0.36f)
                    lineTo(w * 0.74f, h * 0.88f)
                    lineTo(w * 0.26f, h * 0.88f)
                    lineTo(w * 0.15f, h * 0.36f)
                    close()
                }
                drawPath(jacketPath, color = mainColor)

                // Zipper Line
                drawLine(
                    color = GoldAccent,
                    start = Offset(w * 0.5f, h * 0.20f),
                    end = Offset(w * 0.5f, h * 0.88f),
                    strokeWidth = 4f
                )
            }
        }
    }
}
