package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun CustomerAccountScreen(
    customerName: String,
    customerPhone: String,
    customerEmail: String,
    customerAddress: String,
    onNavigateOrders: () -> Unit,
    onNavigateWishlist: () -> Unit,
    onStaticPage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("account_screen")
    ) {
        // User Profile Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(CrimsonPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = customerName.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 24.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(text = customerName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    Text(text = customerEmail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = customerPhone, style = MaterialTheme.typography.bodyMedium, color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Saved Address Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "PRIMARY DEFAULT ADDRESS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = GoldAccent)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = customerAddress, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Navigation Options List
        Text(text = "MY ACCOUNT & ORDERS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(8.dp))

        AccountOptionTile(icon = Icons.Outlined.LocalShipping, title = "My Orders & Delivery Tracking", onClick = onNavigateOrders)
        AccountOptionTile(icon = Icons.Outlined.FavoriteBorder, title = "My Wishlist", onClick = onNavigateWishlist)
        AccountOptionTile(icon = Icons.Outlined.SupportAgent, title = "Customer Support & Helpline", onClick = { onStaticPage("contact") })
        AccountOptionTile(icon = Icons.Outlined.Straighten, title = "Streetwear Size Guide", onClick = { onStaticPage("size_guide") })
        AccountOptionTile(icon = Icons.Outlined.AssignmentReturn, title = "Returns & Replacement Policy", onClick = { onStaticPage("return") })
        AccountOptionTile(icon = Icons.Outlined.HelpOutline, title = "Frequently Asked Questions", onClick = { onStaticPage("faq") })
        AccountOptionTile(icon = Icons.Outlined.Info, title = "About TeeFusionIndian", onClick = { onStaticPage("about") })
    }
}

@Composable
fun AccountOptionTile(icon: ImageVector, title: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
