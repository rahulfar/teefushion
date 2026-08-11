package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.SizeOption
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun SizeChartModal(
    onDismiss: () -> Unit
) {
    val sizeList = listOf(
        SizeOption("XS", "Extra Small", "36\"", "26.5\"", "18.5\""),
        SizeOption("S", "Small", "38\"", "27.5\"", "19.5\""),
        SizeOption("M", "Medium", "40\"", "28.5\"", "20.5\""),
        SizeOption("L", "Large", "42\"", "29.5\"", "21.5\""),
        SizeOption("XL", "Extra Large", "44\"", "30.5\"", "22.5\""),
        SizeOption("XXL", "Double XL", "46\"", "31.5\"", "23.5\""),
        SizeOption("3XL", "Triple XL", "48\"", "32.5\"", "24.5\"")
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("size_chart_modal"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Straighten,
                            contentDescription = "Size Chart",
                            tint = GoldAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "STREETWEAR SIZE GUIDE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Fit Note
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "💡 FIT ADVICE: TeeFusionIndian Oversized tees feature a relaxed boxy fit with dropped shoulders. Order your normal size for the intended streetwear oversized aesthetic.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Measurement Table Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CrimsonPrimary, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                ) {
                    Text(text = "SIZE", modifier = Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = "CHEST", modifier = Modifier.weight(1.2f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = "LENGTH", modifier = Modifier.weight(1.2f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = "SHOULDER", modifier = Modifier.weight(1.2f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                // Table Rows
                sizeList.forEachIndexed { idx, item ->
                    val bg = if (idx % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bg)
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = item.size, modifier = Modifier.weight(1f), fontWeight = FontWeight.Black, fontSize = 13.sp)
                        Text(text = item.chestInches, modifier = Modifier.weight(1.2f), fontSize = 12.sp)
                        Text(text = item.lengthInches, modifier = Modifier.weight(1.2f), fontSize = 12.sp)
                        Text(text = item.shoulderInches, modifier = Modifier.weight(1.2f), fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "GOT IT", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
