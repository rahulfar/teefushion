package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonPrimary

@Composable
fun OrderTimelineView(
    currentStatus: String,
    modifier: Modifier = Modifier
) {
    val statuses = listOf(
        "Order Placed",
        "Payment Confirmed",
        "Processing",
        "Packed",
        "Shipped",
        "Out for Delivery",
        "Delivered"
    )

    val currentIndex = statuses.indexOf(currentStatus).let { if (it == -1) 0 else it }

    Column(modifier = modifier.fillMaxWidth()) {
        statuses.forEachIndexed { idx, status ->
            val isCompleted = idx <= currentIndex
            val isCurrent = idx == currentIndex

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                // Circle Node
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            if (isCompleted) CrimsonPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = "${idx + 1}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isCurrent) FontWeight.Black else if (isCompleted) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isCurrent) {
                        Text(
                            text = "Current Status",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrimsonPrimary,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            if (idx < statuses.size - 1) {
                Box(
                    modifier = Modifier
                        .padding(start = 11.dp)
                        .width(2.dp)
                        .height(18.dp)
                        .background(if (idx < currentIndex) CrimsonPrimary else MaterialTheme.colorScheme.surfaceVariant)
                )
            }
        }
    }
}
