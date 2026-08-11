package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // T-Shirts, Oversized T-Shirts, Shirts, Jackets
    val subcategory: String = "",
    val price: Double,
    val originalPrice: Double,
    val discountPercent: Int,
    val rating: Float = 4.8f,
    val reviewCount: Int = 124,
    val isNew: Boolean = false,
    val isBestseller: Boolean = false,
    val isSale: Boolean = false,
    val isTrending: Boolean = false,
    val isLimitedEdition: Boolean = false,
    val description: String,
    val fabricInfo: String = "100% Super Combed Heavyweight Cotton, 240 GSM, Bio-washed",
    val careInstructions: String = "Machine wash cold inside out, tumble dry low, do not iron on print",
    val imagePrimary: String, // Vector or drawable key
    val imageSecondary: String,
    val sizesCsv: String = "S,M,L,XL,XXL", // CSV of sizes
    val colorsCsv: String = "Black,White,Charcoal",
    val stockCount: Int = 25,
    val tagsCsv: String = "streetwear,oversized,graphic,printed"
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val category: String,
    val price: Double,
    val originalPrice: Double,
    val selectedSize: String,
    val selectedColor: String,
    val quantity: Int,
    val image: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String, // e.g. #TFI-89210
    val timestamp: Long = System.currentTimeMillis(),
    val itemsJson: String, // JSON string or summary of items
    val subtotal: Double,
    val discountAmount: Double,
    val shippingFee: Double,
    val totalAmount: Double,
    val paymentMethod: String, // "Razorpay Test" or "Cash on Delivery"
    val paymentId: String = "", // Razorpay pay_id
    val paymentStatus: String, // "PAID", "PENDING_COD", "FAILED"
    val orderStatus: String, // Order Placed, Payment Confirmed, Processing, Packed, Shipped, Out for Delivery, Delivered, Cancelled
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val shippingAddress: String,
    val trackingNumber: String = ""
)

@Entity(tableName = "addresses")
data class Address(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    val pincode: String,
    val houseNo: String,
    val street: String,
    val city: String,
    val state: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey val code: String,
    val description: String,
    val discountPercent: Int = 0,
    val fixedDiscount: Double = 0.0,
    val minOrderAmount: Double = 0.0,
    val active: Boolean = true
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val userName: String,
    val rating: Int,
    val comment: String,
    val date: String,
    val isVerifiedPurchase: Boolean = true
)

data class SizeOption(
    val size: String,
    val label: String,
    val chestInches: String,
    val lengthInches: String,
    val shoulderInches: String
)

data class ReturnRequest(
    val orderId: Long,
    val reason: String,
    val comments: String,
    val requestType: String // Return or Replacement
)

data class CodSettings(
    val isCodEnabled: Boolean = true,
    val minOrderValue: Double = 300.0,
    val maxOrderValue: Double = 5000.0,
    val codCharge: Double = 49.0,
    val blockedPincodesCsv: String = "700000,800000"
)
