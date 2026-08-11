package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun StaticPagesScreen(
    pageType: String,
    onBackToStore: () -> Unit
) {
    val scrollState = rememberScrollState()

    var contactName by remember { mutableStateOf("") }
    var contactMessage by remember { mutableStateOf("") }
    var contactSent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
            .testTag("static_page_screen")
    ) {
        when (pageType) {
            "about" -> {
                Text(text = "ABOUT TEEFUSIONINDIAN", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "TeeFusionIndian is an independent streetwear & fashion commerce brand dedicated to printed T-shirts, oversized fits, stylish shirts, and statement jackets.",
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Every garment is produced using 240 GSM bio-washed ring-spun cotton and high-density screen printing técnicas that resist cracking and fading.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            "contact" -> {
                Text(text = "CONTACT & HELPLINE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "📞 Customer Support Line: +91 98765 43210 (Mon-Sat, 10 AM - 7 PM)", fontWeight = FontWeight.Bold)
                Text(text = "📧 Email: support@teefusionindian.com", color = GoldAccent, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))

                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Send us a direct message", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = contactName,
                            onValueChange = { contactName = it },
                            label = { Text("Your Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = contactMessage,
                            onValueChange = { contactMessage = it },
                            label = { Text("Message / Query") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { if (contactMessage.isNotBlank()) contactSent = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                        ) {
                            Text(text = "SEND MESSAGE", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        if (contactSent) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "✅ Thank you! Our support team will get back to you within 2 hours.", color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            "faq" -> {
                Text(text = "FREQUENTLY ASKED QUESTIONS", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(12.dp))

                FaqCard("What is the fabric quality of your T-shirts?", "All our graphic tees are crafted from 100% bio-washed 240 GSM heavy-weight cotton for maximum longevity and drape.")
                FaqCard("How does Cash on Delivery work?", "We offer COD across 25,000+ Indian pincodes. You pay cash to the courier representative upon delivery.")
                FaqCard("What is your replacement policy?", "We offer a 7-day hassle-free replacement window for size exchange or quality concerns.")
            }
            "shipping" -> {
                Text(text = "SHIPPING & DELIVERY POLICY", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "• Orders are processed within 24 hours of placement.\n• Express delivery takes 2-3 business days for metro cities and 3-5 days for rest of India.\n• Free shipping applies automatically on orders over ₹999.")
            }
            "return" -> {
                Text(text = "RETURNS & REPLACEMENT POLICY", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "• 7-day easy return and exchange policy.\n• Items must be unworn, unwashed with original tags attached.\n• Reverse pickup is arranged at no extra charge.")
            }
            else -> {
                Text(text = "STREETWEAR SIZE GUIDE", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Refer to our size chart modal on any product page for chest, length, and shoulder specifications in inches.")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackToStore,
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
        ) {
            Text(text = "BACK TO STORE", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FaqCard(question: String, answer: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "Q: $question", fontWeight = FontWeight.Bold, color = GoldAccent)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = answer, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
