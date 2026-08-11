package com.example.data.payment

import com.example.data.model.CodSettings
import kotlinx.coroutines.delay
import java.util.UUID

data class RazorpayOrderResult(
    val orderId: String,
    val amountInPaise: Long,
    val currency: String = "INR",
    val keyId: String = "rzp_test_TeeFusionIndianKey"
)

data class CodEligibilityResult(
    val isEligible: Boolean,
    val reason: String = "",
    val charge: Double = 49.0
)

object RazorpayManager {
    // Development Razorpay Test Credentials (Never expose real key_secret on client!)
    const val TEST_KEY_ID = "rzp_test_TeeFusionIndian2026"
    
    var codSettings = CodSettings()

    suspend fun createOrder(amountInRupees: Double): RazorpayOrderResult {
        delay(400) // Simulate fast secure API call
        val razorpayOrderId = "order_test_" + UUID.randomUUID().toString().take(8)
        val amountInPaise = (amountInRupees * 100).toLong()
        return RazorpayOrderResult(
            orderId = razorpayOrderId,
            amountInPaise = amountInPaise,
            keyId = TEST_KEY_ID
        )
    }

    suspend fun verifySignature(orderId: String, paymentId: String, signature: String): Boolean {
        delay(300) // Simulate server-side cryptographic signature verification
        // In backend, HMAC SHA256(orderId + "|" + paymentId, secret) == signature
        return orderId.isNotBlank() && paymentId.startsWith("pay_") && signature.isNotBlank()
    }

    fun checkCodEligibility(pincode: String, orderTotal: Double): CodEligibilityResult {
        val blockedPincodes = codSettings.blockedPincodesCsv.split(",").map { it.trim() }
        if (!codSettings.isCodEnabled) {
            return CodEligibilityResult(false, "COD is currently disabled by store admin")
        }
        if (pincode in blockedPincodes) {
            return CodEligibilityResult(false, "COD is not available for pincode $pincode")
        }
        if (orderTotal < codSettings.minOrderValue) {
            return CodEligibilityResult(false, "Minimum order for COD is ₹${codSettings.minOrderValue.toInt()}")
        }
        if (orderTotal > codSettings.maxOrderValue) {
            return CodEligibilityResult(false, "Maximum order for COD is ₹${codSettings.maxOrderValue.toInt()}")
        }
        return CodEligibilityResult(true, "COD Available", codSettings.codCharge)
    }
}
