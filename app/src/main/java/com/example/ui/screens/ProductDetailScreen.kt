package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Product
import com.example.data.model.Review
import com.example.data.payment.RazorpayManager
import com.example.ui.components.ApparelIllustrationCanvas
import com.example.ui.components.BadgeChip
import com.example.ui.components.ProductCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product?,
    reviews: List<Review>,
    recommendations: List<Product>,
    isWishlisted: Boolean,
    onWishlistToggle: () -> Unit,
    onAddToCart: (Product, String, String, Int) -> Unit,
    onBuyNow: (Product, String, String, Int) -> Unit,
    onOpenSizeChart: () -> Unit,
    onSubmitReview: (Int, String) -> Unit,
    onProductClick: (Long) -> Unit
) {
    if (product == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = CrimsonPrimary)
        }
        return
    }

    val sizes = remember(product) { product.sizesCsv.split(",").map { it.trim() } }
    val colors = remember(product) { product.colorsCsv.split(",").map { it.trim() } }

    var selectedSize by remember { mutableStateOf(sizes.firstOrNull() ?: "L") }
    var selectedColor by remember { mutableStateOf(colors.firstOrNull() ?: "Black") }
    var quantity by remember { mutableStateOf(1) }
    var isSecondaryView by remember { mutableStateOf(false) }

    // Pincode Checker State
    var pincodeText by remember { mutableStateOf("110001") }
    var pincodeResultMsg by remember { mutableStateOf<String?>(null) }

    // Write Review State
    var newRating by remember { mutableStateOf(5) }
    var newComment by remember { mutableStateOf("") }
    var isReviewFormOpen by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .testTag("product_detail_screen")
    ) {
        // Image Gallery Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            ApparelIllustrationCanvas(
                category = product.category,
                primaryColorHex = if (selectedColor.contains("White")) "#FFFFFF" else "#111111",
                isSecondaryView = isSecondaryView
            )

            // View Toggle Button (Front vs Back)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { isSecondaryView = false },
                    shape = RoundedCornerShape(6.dp),
                    color = if (!isSecondaryView) CrimsonPrimary else Color.Black.copy(alpha = 0.6f)
                ) {
                    Text(text = "FRONT PRINT", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
                Surface(
                    onClick = { isSecondaryView = true },
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSecondaryView) CrimsonPrimary else Color.Black.copy(alpha = 0.6f)
                ) {
                    Text(text = "BACK GRAPHIC", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }

            // Wishlist Toggle Top Right
            IconButton(
                onClick = onWishlistToggle,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
            ) {
                Icon(
                    imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Wishlist",
                    tint = if (isWishlisted) CrimsonPrimary else Color.White
                )
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            // Category & Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.category.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (product.isNew) BadgeChip("NEW", BadgeNewGreen)
                    if (product.isBestseller) BadgeChip("BESTSELLER", BadgeBestsellerOrange)
                    if (product.isLimitedEdition) BadgeChip("LIMITED DROP", BadgeLimitedPurple)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Rating & Review Summary Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "${product.rating}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "• ${product.reviewCount} verified customer reviews", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pricing Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "₹${product.price.toInt()}",
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Black,
                    color = CrimsonPrimary,
                    fontSize = 28.sp
                )
                Text(
                    text = "₹${product.originalPrice.toInt()}",
                    style = MaterialTheme.typography.titleLarge,
                    textDecoration = TextDecoration.LineThrough,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = CrimsonPrimary.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "SAVE ${product.discountPercent}%",
                        color = CrimsonPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "Inclusive of all taxes. Free shipping on orders above ₹999.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Size Selector & Size Chart Trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SELECT SIZE: $selectedSize",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onOpenSizeChart) {
                    Icon(imageVector = Icons.Outlined.Straighten, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "SIZE GUIDE", fontWeight = FontWeight.Bold, color = GoldAccent, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sizes.forEach { size ->
                    val isSelected = selectedSize == size
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CrimsonPrimary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { selectedSize = size }
                            .testTag("size_chip_$size"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = size,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Color Selector
            Text(
                text = "SELECT COLOR: $selectedColor",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colors.forEach { col ->
                    val isSelected = selectedColor == col
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedColor = col },
                        label = { Text(col) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quantity Counter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "QUANTITY:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = { if (quantity > 1) quantity-- },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text(text = "-", fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }

                    Text(
                        text = "$quantity",
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    IconButton(
                        onClick = { if (quantity < product.stockCount) quantity++ },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Text(text = "+", fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }

                Text(
                    text = "Only ${product.stockCount} left in stock",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrimsonPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons: ADD TO BAG & BUY NOW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onAddToCart(product, selectedSize, selectedColor, quantity) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("detail_add_to_bag_btn"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(imageVector = Icons.Outlined.ShoppingBag, contentDescription = null, tint = CrimsonPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "ADD TO BAG", fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                }

                Button(
                    onClick = { onBuyNow(product, selectedSize, selectedColor, quantity) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("detail_buy_now_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "BUY NOW", fontWeight = FontWeight.Black, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pincode & Delivery Checker Box
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "DELIVERY & COD CHECKER",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = pincodeText,
                            onValueChange = { pincodeText = it },
                            placeholder = { Text("Enter 6-digit Pincode") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                        )
                        Button(
                            onClick = {
                                val eligibility = RazorpayManager.checkCodEligibility(pincodeText, product.price)
                                pincodeResultMsg = if (eligibility.isEligible) {
                                    "✅ Express 2-3 Days Delivery to $pincodeText. Cash on Delivery Available!"
                                } else {
                                    "ℹ️ Delivery available to $pincodeText. ${eligibility.reason}"
                                }
                            },
                            modifier = Modifier.height(50.dp),
                            shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                        ) {
                            Text(text = "CHECK", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    if (pincodeResultMsg != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = pincodeResultMsg!!,
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Fabric & Care Specifications Accordion
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "FABRIC & SPECIFICATIONS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "• Material: ${product.fabricInfo}", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "• Care: ${product.careInstructions}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "DESCRIPTION", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = product.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Customer Reviews Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "CUSTOMER REVIEWS (${reviews.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)

                TextButton(onClick = { isReviewFormOpen = !isReviewFormOpen }) {
                    Text(text = if (isReviewFormOpen) "CANCEL" else "+ WRITE REVIEW", fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                }
            }

            AnimatedVisibility(visible = isReviewFormOpen) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "Write a Review", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Rating: ")
                            (1..5).forEach { star ->
                                IconButton(onClick = { newRating = star }) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (star <= newRating) GoldAccent else Color.Gray
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = newComment,
                            onValueChange = { newComment = it },
                            placeholder = { Text("Share your experience with fit, fabric & style...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (newComment.isNotBlank()) {
                                    onSubmitReview(newRating, newComment)
                                    newComment = ""
                                    isReviewFormOpen = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                        ) {
                            Text(text = "SUBMIT REVIEW", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            reviews.forEach { rev ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = rev.userName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(color = BadgeNewGreen, shape = RoundedCornerShape(4.dp)) {
                                    Text(text = "VERIFIED PURCHASER", color = Color.White, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                            Text(text = rev.date, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            (1..rev.rating).forEach {
                                Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(12.dp))
                            }
                        }
                        Text(text = rev.comment, style = MaterialTheme.typography.bodyMedium, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Recommendation Carousel
            Text(text = "PEOPLE ALSO BOUGHT", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recommendations) { rec ->
                    ProductCard(
                        product = rec,
                        isWishlisted = isWishlisted,
                        onCardClick = { onProductClick(rec.id) },
                        onWishlistToggle = { },
                        onQuickViewClick = { },
                        onAddToCartClick = { onAddToCart(rec, "L", "Black", 1) },
                        modifier = Modifier.width(170.dp)
                    )
                }
            }
        }
    }
}
