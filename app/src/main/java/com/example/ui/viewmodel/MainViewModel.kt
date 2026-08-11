package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.payment.RazorpayManager
import com.example.data.payment.RazorpayOrderResult
import com.example.data.repository.TeeFusionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface Screen {
    object Home : Screen
    data class Catalog(val category: String = "All", val filterTag: String = "") : Screen
    data class ProductDetail(val productId: Long) : Screen
    object Search : Screen
    object Wishlist : Screen
    object Cart : Screen
    object Checkout : Screen
    data class OrderSuccess(val orderId: Long) : Screen
    data class OrderTracking(val orderId: Long? = null) : Screen
    object CustomerAccount : Screen
    data class StaticPage(val pageType: String) : Screen // "about", "contact", "faq", "shipping", "return", "size_guide"
    object AdminDashboard : Screen
}

data class FilterState(
    val selectedCategory: String = "All",
    val minPrice: Float = 0f,
    val maxPrice: Float = 5000f,
    val selectedSizes: Set<String> = emptySet(),
    val selectedColors: Set<String> = emptySet(),
    val sortBy: String = "Popularity" // "Popularity", "Price Low to High", "Price High to Low", "Discount", "Newest"
)

data class CartSummary(
    val subtotal: Double = 0.0,
    val discount: Double = 0.0,
    val shippingFee: Double = 0.0,
    val codFee: Double = 0.0,
    val totalAmount: Double = 0.0,
    val appliedCoupon: Coupon? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    val repository = TeeFusionRepository(db)

    // Navigation state
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Home)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Admin toggle
    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    // Products & Collections
    val allProducts = repository.allProducts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val trendingProducts = repository.getTrendingProducts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val newArrivals = repository.getNewArrivals().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val bestsellers = repository.getBestsellers().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val saleProducts = repository.getSaleProducts().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart & Wishlist
    val cartItems = repository.cartItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val wishlistItems = repository.wishlistItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val orders = repository.allOrders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active product detail
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    // Quick View product modal
    private val _quickViewProduct = MutableStateFlow<Product?>(null)
    val quickViewProduct: StateFlow<Product?> = _quickViewProduct.asStateFlow()

    // Size Chart modal state
    private val _isSizeChartOpen = MutableStateFlow(false)
    val isSizeChartOpen: StateFlow<Boolean> = _isSizeChartOpen.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults = searchQuery.debounce(200).flatMapLatest { query ->
        if (query.isBlank()) repository.allProducts else repository.searchProducts(query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filter State
    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    // Applied Coupon Code in Cart
    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    // Cart Summary
    val cartSummary: StateFlow<CartSummary> = combine(cartItems, appliedCoupon) { items, coupon ->
        val subtotal = items.sumOf { it.price * it.quantity }
        var discount = 0.0
        if (coupon != null) {
            if (coupon.discountPercent > 0) {
                discount = (subtotal * coupon.discountPercent) / 100.0
            } else if (coupon.fixedDiscount > 0) {
                discount = coupon.fixedDiscount
            }
        }
        val shippingFee = if (subtotal > 999.0 || items.isEmpty()) 0.0 else 99.0
        val total = (subtotal - discount + shippingFee).coerceAtLeast(0.0)
        CartSummary(
            subtotal = subtotal,
            discount = discount,
            shippingFee = shippingFee,
            codFee = RazorpayManager.codSettings.codCharge,
            totalAmount = total,
            appliedCoupon = coupon
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartSummary())

    // User Profile / Address
    var customerName = "Rahul Sharma"
    var customerPhone = "+91 9876543210"
    var customerEmail = "rahul.teefusion@gmail.com"
    var customerAddress = "House No. 104, Modern Streetwear Enclave, Sector 15, New Delhi - 110001"

    // Toast / Banner Notifications
    private val _userNotification = MutableStateFlow<String?>(null)
    val userNotification: StateFlow<String?> = _userNotification.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDefaultDataIfEmpty()
        }
    }

    fun navigateTo(screen: Screen) {
        if (screen is Screen.ProductDetail) {
            viewModelScope.launch {
                _selectedProduct.value = repository.getProductById(screen.productId)
            }
        }
        _currentScreen.value = screen
    }

    fun toggleAdminMode() {
        _isAdminMode.value = !_isAdminMode.value
        if (_isAdminMode.value) {
            _currentScreen.value = Screen.AdminDashboard
            showNotification("Switched to Admin Control Panel")
        } else {
            _currentScreen.value = Screen.Home
            showNotification("Switched to Customer Store View")
        }
    }

    fun openQuickView(product: Product) {
        _quickViewProduct.value = product
    }

    fun closeQuickView() {
        _quickViewProduct.value = null
    }

    fun openSizeChart() {
        _isSizeChartOpen.value = true
    }

    fun closeSizeChart() {
        _isSizeChartOpen.value = false
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(update: (FilterState) -> FilterState) {
        _filterState.value = update(_filterState.value)
    }

    fun resetFilter() {
        _filterState.value = FilterState()
    }

    fun toggleWishlist(productId: Long) {
        viewModelScope.launch {
            repository.toggleWishlist(productId)
            showNotification("Wishlist updated")
        }
    }

    fun addToCart(product: Product, size: String, color: String, quantity: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(
                CartItem(
                    productId = product.id,
                    productName = product.name,
                    category = product.category,
                    price = product.price,
                    originalPrice = product.originalPrice,
                    selectedSize = size,
                    selectedColor = color,
                    quantity = quantity,
                    image = product.imagePrimary
                )
            )
            showNotification("Added ${product.name} ($size) to bag!")
        }
    }

    fun removeFromCart(id: Long) {
        viewModelScope.launch {
            repository.removeFromCart(id)
            showNotification("Item removed from bag")
        }
    }

    fun updateCartQuantity(cartItem: CartItem, newQty: Int) {
        viewModelScope.launch {
            if (newQty <= 0) {
                repository.removeFromCart(cartItem.id)
            } else {
                repository.updateCartItem(cartItem.copy(quantity = newQty))
            }
        }
    }

    fun applyCouponCode(code: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val coupon = repository.activeCoupons.first().find { it.code.equals(code, ignoreCase = true) }
            if (coupon != null) {
                val currentSubtotal = cartSummary.value.subtotal
                if (currentSubtotal < coupon.minOrderAmount) {
                    onResult(false, "Minimum order ₹${coupon.minOrderAmount.toInt()} required for coupon ${coupon.code}")
                } else {
                    _appliedCoupon.value = coupon
                    onResult(true, "Coupon ${coupon.code} applied successfully!")
                }
            } else {
                onResult(false, "Invalid or expired coupon code")
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
        showNotification("Coupon removed")
    }

    fun placeOrder(paymentMethod: String, onComplete: (Long) -> Unit) {
        viewModelScope.launch {
            val items = cartItems.value
            if (items.isEmpty()) return@launch

            val summary = cartSummary.value
            val orderNum = "#TFI-" + (10000..99999).random()
            val totalPayable = if (paymentMethod == "Cash on Delivery") summary.totalAmount + summary.codFee else summary.totalAmount

            val itemsSummaryJson = items.joinToString("; ") { "${it.productName} (${it.selectedSize}/${it.selectedColor}) x${it.quantity}" }

            val order = Order(
                orderNumber = orderNum,
                itemsJson = itemsSummaryJson,
                subtotal = summary.subtotal,
                discountAmount = summary.discount,
                shippingFee = summary.shippingFee,
                totalAmount = totalPayable,
                paymentMethod = paymentMethod,
                paymentId = if (paymentMethod == "Cash on Delivery") "COD_PENDING" else "pay_test_" + (100000..999999).random(),
                paymentStatus = if (paymentMethod == "Cash on Delivery") "PENDING_COD" else "PAID",
                orderStatus = "Order Placed",
                customerName = customerName,
                customerPhone = customerPhone,
                customerEmail = customerEmail,
                shippingAddress = customerAddress,
                trackingNumber = "AWB" + (10000000..99999999).random()
            )

            val newOrderId = repository.createOrder(order)
            repository.clearCart()
            _appliedCoupon.value = null
            onComplete(newOrderId)
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: String) {
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
            showNotification("Order status updated to $newStatus")
        }
    }

    fun addProductAdmin(product: Product) {
        viewModelScope.launch {
            repository.addProduct(product)
            showNotification("Product ${product.name} created")
        }
    }

    fun updateProductAdmin(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
            showNotification("Product updated successfully")
        }
    }

    fun deleteProductAdmin(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            showNotification("Product deleted")
        }
    }

    fun submitReview(productId: Long, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.addReview(
                Review(
                    productId = productId,
                    userName = customerName,
                    rating = rating,
                    comment = comment,
                    date = "Just now"
                )
            )
            showNotification("Thank you for your review!")
        }
    }

    fun showNotification(msg: String) {
        _userNotification.value = msg
    }

    fun dismissNotification() {
        _userNotification.value = null
    }
}
