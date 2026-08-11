package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.payment.RazorpayManager
import com.example.ui.components.RazorpayCheckoutDialog
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.CartSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    summary: CartSummary,
    initialName: String,
    initialPhone: String,
    initialEmail: String,
    initialAddress: String,
    onPlaceOrder: (paymentMethod: String) -> Unit,
    onNotification: (String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var email by remember { mutableStateOf(initialEmail) }
    var pincode by remember { mutableStateOf("110001") }
    var houseNo by remember { mutableStateOf("House No. 104") }
    var streetArea by remember { mutableStateOf("Sector 15, Streetwear Enclave") }
    var city by remember { mutableStateOf("New Delhi") }
    var state by remember { mutableStateOf("Delhi") }

    var selectedPaymentOption by remember { mutableStateOf("Razorpay") } // "Razorpay" or "COD"
    var showRazorpayDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
            .testTag("checkout_screen")
    ) {
        Text(
            text = "EXPRESS CHECKOUT",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Shipping Address Section
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "1. SHIPPING ADDRESS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldAccent)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("checkout_input_name")
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Mobile Number") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("checkout_input_phone")
                    )
                    OutlinedTextField(
                        value = pincode,
                        onValueChange = { pincode = it },
                        label = { Text("Pincode") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("checkout_input_pincode")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("checkout_input_email")
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = houseNo,
                    onValueChange = { houseNo = it },
                    label = { Text("Flat / House No. / Building") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = streetArea,
                    onValueChange = { streetArea = it },
                    label = { Text("Street Address / Locality") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Payment Mode Selection
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "2. PAYMENT METHOD", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldAccent)
                Spacer(modifier = Modifier.height(12.dp))

                // Razorpay Card
                Surface(
                    onClick = { selectedPaymentOption = "Razorpay" },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedPaymentOption == "Razorpay") CrimsonPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (selectedPaymentOption == "Razorpay") CrimsonPrimary else Color.Transparent),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("checkout_pay_razorpay_option")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentOption == "Razorpay",
                            onClick = { selectedPaymentOption = "Razorpay" }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.CreditCard, contentDescription = null, tint = CrimsonPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = "Razorpay Secure (UPI / Cards / NetBanking)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "Instant order dispatch • 100% Encrypted", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Cash on Delivery Card
                val codEligibility = remember(pincode, summary.totalAmount) {
                    RazorpayManager.checkCodEligibility(pincode, summary.totalAmount)
                }

                Surface(
                    onClick = {
                        if (codEligibility.isEligible) {
                            selectedPaymentOption = "COD"
                        } else {
                            onNotification("COD Notice: ${codEligibility.reason}")
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = if (selectedPaymentOption == "COD") CrimsonPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (selectedPaymentOption == "COD") CrimsonPrimary else Color.Transparent),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("checkout_pay_cod_option")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentOption == "COD",
                            onClick = { if (codEligibility.isEligible) selectedPaymentOption = "COD" },
                            enabled = codEligibility.isEligible
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.LocalAtm, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = "Cash on Delivery (COD)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = if (codEligibility.isEligible) "Pay cash at doorstep (+₹${codEligibility.charge.toInt()} COD Fee)" else codEligibility.reason,
                                fontSize = 11.sp,
                                color = if (codEligibility.isEligible) MaterialTheme.colorScheme.onSurfaceVariant else CrimsonPrimary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Order Total & Confirm Action
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val payableTotal = if (selectedPaymentOption == "COD") summary.totalAmount + summary.codFee else summary.totalAmount
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "FINAL PAYABLE AMOUNT", fontWeight = FontWeight.Bold)
                    Text(
                        text = "₹${payableTotal.toInt()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = CrimsonPrimary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (name.isBlank() || phone.isBlank() || houseNo.isBlank()) {
                            onNotification("Please fill in required shipping information!")
                            return@Button
                        }
                        if (selectedPaymentOption == "Razorpay") {
                            showRazorpayDialog = true
                        } else {
                            onPlaceOrder("Cash on Delivery")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("checkout_place_order_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (selectedPaymentOption == "Razorpay") "PAY NOW VIA RAZORPAY →" else "CONFIRM COD ORDER →",
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }

        if (showRazorpayDialog) {
            RazorpayCheckoutDialog(
                amount = summary.totalAmount,
                customerName = name,
                customerPhone = phone,
                customerEmail = email,
                onPaymentSuccess = { paymentId, signature ->
                    showRazorpayDialog = false
                    onPlaceOrder("Razorpay Online")
                },
                onPaymentFailed = { err ->
                    showRazorpayDialog = false
                    onNotification("Payment Failed: $err")
                },
                onDismiss = { showRazorpayDialog = false }
            )
        }
    }
}
