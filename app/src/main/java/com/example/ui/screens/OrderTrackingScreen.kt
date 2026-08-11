package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Order
import com.example.ui.components.OrderTimelineView
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun OrderTrackingScreen(
    orders: List<Order>,
    targetOrderId: Long?,
    onExplore: () -> Unit
) {
    if (orders.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp)
                .testTag("orders_empty_state"),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "NO ORDERS FOUND", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "When you purchase items, your delivery tracking timeline will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onExplore, colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)) {
                    Text(text = "SHOP NOW", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    var expandedOrderId by remember { mutableStateOf(targetOrderId ?: orders.firstOrNull()?.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("order_tracking_screen")
    ) {
        Text(
            text = "MY ORDERS & TRACKING (${orders.size})",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(orders) { order ->
                val isExpanded = expandedOrderId == order.id

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = order.orderNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                                Text(text = "AWB Tracking: ${order.trackingNumber}", fontSize = 11.sp, color = GoldAccent, fontWeight = FontWeight.Bold)
                            }

                            IconButton(onClick = { expandedOrderId = if (isExpanded) null else order.id }) {
                                Icon(imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Items: ${order.itemsJson}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Total Amount: ₹${order.totalAmount.toInt()}", fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                            Text(text = "Status: ${order.orderStatus}", fontWeight = FontWeight.Bold)
                        }

                        AnimatedVisibility(visible = isExpanded) {
                            Column(modifier = Modifier.padding(top = 16.dp)) {
                                Divider()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "DELIVERY TIMELINE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                OrderTimelineView(currentStatus = order.orderStatus)
                            }
                        }
                    }
                }
            }
        }
    }
}
