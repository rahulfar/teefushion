package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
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
import com.example.data.payment.RazorpayManager
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RazorpayCheckoutDialog(
    amount: Double,
    customerName: String,
    customerPhone: String,
    customerEmail: String,
    onPaymentSuccess: (paymentId: String, signature: String) -> Unit,
    onPaymentFailed: (error: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf("UPI") }
    var isProcessing by remember { mutableStateOf(false) }
    var processingStep by remember { mutableStateOf("Initializing Razorpay Order...") }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = { if (!isProcessing) onDismiss() }) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("razorpay_checkout_dialog"),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0F172A), // Razorpay dark navy branding
            tonalElevation = 10.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Razorpay Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "RAZORPAY",
                                color = Color(0xFF00C853),
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFF1E293B),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "TEST MODE",
                                    color = Color.Yellow,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Merchant: TeeFusionIndian",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }

                    if (!isProcessing) {
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF334155))

                // Amount Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Amount to Pay", color = Color.Gray, fontSize = 11.sp)
                            Text(text = "₹${amount.toInt()}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        }
                        Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = Color(0xFF00C853))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isProcessing) {
                    // Processing Animation State
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color(0xFF00C853))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = processingStep,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please do not refresh or close this window",
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    // Payment Method Selector
                    Text(
                        text = "SELECT PAYMENT METHOD",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val methods = listOf(
                        Triple("UPI", "Google Pay / PhonePe / Paytm / UPI ID", Icons.Outlined.QrCodeScanner),
                        Triple("Card", "Credit / Debit Card (Visa, RuPay, MasterCard)", Icons.Outlined.CreditCard),
                        Triple("NetBanking", "HDFC, SBI, ICICI, Axis Bank", Icons.Outlined.AccountBalance),
                        Triple("Wallet", "Paytm Wallet / Amazon Pay", Icons.Outlined.AccountBalanceWallet)
                    )

                    methods.forEach { (key, desc, icon) ->
                        val isSelected = selectedMethod == key
                        Surface(
                            onClick = { selectedMethod = key },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) Color(0xFF1E293B) else Color.Transparent,
                            border = if (isSelected) BorderStroke(1.dp, Color(0xFF00C853)) else BorderStroke(1.dp, Color(0xFF334155)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = icon, contentDescription = null, tint = if (isSelected) Color(0xFF00C853) else Color.Gray)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = key, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(text = desc, color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Pay Button
                    Button(
                        onClick = {
                            scope.launch {
                                isProcessing = true
                                processingStep = "Creating Razorpay Test Order..."
                                val orderResult = RazorpayManager.createOrder(amount)

                                processingStep = "Processing $selectedMethod Payment..."
                                delay(1200)

                                processingStep = "Verifying Signature on Backend..."
                                val paymentId = "pay_test_" + (100000..999999).random()
                                val testSignature = "sig_test_" + (10000000..99999999).random()

                                val isValid = RazorpayManager.verifySignature(orderResult.orderId, paymentId, testSignature)

                                if (isValid) {
                                    processingStep = "Payment Confirmed!"
                                    delay(400)
                                    onPaymentSuccess(paymentId, testSignature)
                                } else {
                                    onPaymentFailed("Payment Signature Verification Failed")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("razorpay_pay_now_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "PAY ₹${amount.toInt()} VIA RAZORPAY",
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
