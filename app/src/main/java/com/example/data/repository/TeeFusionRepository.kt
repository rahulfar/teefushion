package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TeeFusionRepository(private val db: AppDatabase) {
    val allProducts: Flow<List<Product>> = db.productDao().getAllProducts()
    val cartItems: Flow<List<CartItem>> = db.cartDao().getCartItems()
    val wishlistItems: Flow<List<WishlistItem>> = db.wishlistDao().getWishlistItems()
    val allOrders: Flow<List<Order>> = db.orderDao().getAllOrders()
    val addresses: Flow<List<Address>> = db.addressDao().getAddresses()
    val activeCoupons: Flow<List<Coupon>> = db.couponDao().getActiveCoupons()

    fun getProductsByCategory(category: String): Flow<List<Product>> =
        db.productDao().getProductsByCategory(category)

    fun getTrendingProducts(): Flow<List<Product>> = db.productDao().getTrendingProducts()
    fun getNewArrivals(): Flow<List<Product>> = db.productDao().getNewArrivals()
    fun getBestsellers(): Flow<List<Product>> = db.productDao().getBestsellers()
    fun getSaleProducts(): Flow<List<Product>> = db.productDao().getSaleProducts()
    fun searchProducts(query: String): Flow<List<Product>> = db.productDao().searchProducts(query)

    suspend fun getProductById(id: Long): Product? = db.productDao().getProductById(id)
    fun isWishlisted(productId: Long): Flow<Boolean> = db.wishlistDao().isWishlisted(productId)

    suspend fun addToCart(cartItem: CartItem) = db.cartDao().addToCart(cartItem)
    suspend fun removeFromCart(id: Long) = db.cartDao().removeFromCart(id)
    suspend fun updateCartItem(cartItem: CartItem) = db.cartDao().updateCartItem(cartItem)
    suspend fun clearCart() = db.cartDao().clearCart()

    suspend fun toggleWishlist(productId: Long) {
        val isItemWishlisted = db.wishlistDao().isWishlisted(productId).first()
        if (isItemWishlisted) {
            db.wishlistDao().removeFromWishlist(productId)
        } else {
            db.wishlistDao().addToWishlist(WishlistItem(productId = productId))
        }
    }

    suspend fun createOrder(order: Order): Long = db.orderDao().createOrder(order)
    suspend fun updateOrderStatus(id: Long, status: String) = db.orderDao().updateOrderStatus(id, status)
    suspend fun getOrderById(id: Long): Order? = db.orderDao().getOrderById(id)

    suspend fun insertAddress(address: Address) = db.addressDao().insertAddress(address)
    suspend fun deleteAddress(id: Long) = db.addressDao().deleteAddress(id)

    fun getReviewsForProduct(productId: Long): Flow<List<Review>> = db.reviewDao().getReviewsForProduct(productId)
    suspend fun addReview(review: Review) = db.reviewDao().addReview(review)

    suspend fun addProduct(product: Product): Long = db.productDao().insertProduct(product)
    suspend fun updateProduct(product: Product) = db.productDao().updateProduct(product)
    suspend fun deleteProduct(product: Product) = db.productDao().deleteProduct(product)

    suspend fun seedDefaultDataIfEmpty() {
        if (db.productDao().getProductCount() == 0) {
            val sampleProducts = listOf(
                Product(
                    name = "Urban Typography Printed Tee",
                    category = "Printed T-Shirts",
                    subcategory = "Streetwear Graphic",
                    price = 799.0,
                    originalPrice = 1499.0,
                    discountPercent = 46,
                    rating = 4.9f,
                    reviewCount = 182,
                    isTrending = true,
                    isBestseller = true,
                    description = "Heavyweight 240 GSM super-combed cotton printed t-shirt with signature high-density front typography print. Raw street style fit.",
                    imagePrimary = "tee_urban_print",
                    imageSecondary = "tee_urban_print_back",
                    sizesCsv = "XS,S,M,L,XL,XXL,3XL",
                    colorsCsv = "Onyx Black,Vintage Off-White",
                    stockCount = 45,
                    tagsCsv = "printed,t-shirt,graphic,urban"
                ),
                Product(
                    name = "Street Culture Oversized Tee",
                    category = "Oversized T-Shirts",
                    subcategory = "Heavyweight Oversized",
                    price = 999.0,
                    originalPrice = 1799.0,
                    discountPercent = 44,
                    rating = 4.8f,
                    reviewCount = 210,
                    isNew = true,
                    isTrending = true,
                    isBestseller = true,
                    description = "Boxy relaxed fit oversized tee featuring dropped shoulders and custom Japanese cyberpunk art graphic print on the back.",
                    imagePrimary = "tee_oversized_culture",
                    imageSecondary = "tee_oversized_culture_back",
                    sizesCsv = "S,M,L,XL,XXL",
                    colorsCsv = "Acid Charcoal,Washed Olive",
                    stockCount = 30,
                    tagsCsv = "oversized,t-shirt,streetwear,drop-shoulder"
                ),
                Product(
                    name = "Cyber Matrix Oversized Graphic Tee",
                    category = "Oversized T-Shirts",
                    subcategory = "Anime Cyberpunk",
                    price = 1099.0,
                    originalPrice = 1999.0,
                    discountPercent = 45,
                    rating = 4.9f,
                    reviewCount = 94,
                    isNew = true,
                    isLimitedEdition = true,
                    description = "Limited edition drop featuring reflective puff print and custom futuristic matrix art. Bio-washed anti-shrink fabric.",
                    imagePrimary = "tee_cyber_matrix",
                    imageSecondary = "tee_cyber_matrix_back",
                    sizesCsv = "S,M,L,XL,XXL",
                    colorsCsv = "Phantom Black,Neon Crimson",
                    stockCount = 12,
                    tagsCsv = "oversized,limited,cyberpunk,graphic"
                ),
                Product(
                    name = "Relaxed Fit Printed Cuban Shirt",
                    category = "Shirts",
                    subcategory = "Resort Collar",
                    price = 1299.0,
                    originalPrice = 2299.0,
                    discountPercent = 43,
                    rating = 4.7f,
                    reviewCount = 76,
                    isTrending = true,
                    isSale = true,
                    description = "Breathable viscose-blend open resort collar casual shirt with custom hand-drawn abstract streetwear motif.",
                    imagePrimary = "shirt_cuban_print",
                    imageSecondary = "shirt_cuban_print_model",
                    sizesCsv = "S,M,L,XL,XXL",
                    colorsCsv = "Earthy Terracotta,Monochrome Black",
                    stockCount = 20,
                    tagsCsv = "shirt,printed,resort-collar,cuban"
                ),
                Product(
                    name = "Urban Denim Streetwear Jacket",
                    category = "Jackets",
                    subcategory = "Denim Outerwear",
                    price = 2499.0,
                    originalPrice = 3999.0,
                    discountPercent = 37,
                    rating = 4.9f,
                    reviewCount = 115,
                    isBestseller = true,
                    isTrending = true,
                    description = "14oz heavy distressed denim jacket with custom back embroidery and branded matte black metal rivets.",
                    imagePrimary = "jacket_urban_denim",
                    imageSecondary = "jacket_urban_denim_back",
                    sizesCsv = "M,L,XL,XXL",
                    colorsCsv = "Washed Indigo,Worse Black",
                    stockCount = 18,
                    tagsCsv = "jacket,denim,streetwear,embroidery"
                ),
                Product(
                    name = "Varsity Leather Sleeve Bomber Jacket",
                    category = "Jackets",
                    subcategory = "Varsity Bomber",
                    price = 2999.0,
                    originalPrice = 4999.0,
                    discountPercent = 40,
                    rating = 5.0f,
                    reviewCount = 88,
                    isNew = true,
                    isLimitedEdition = true,
                    description = "Premium heavy wool body varsity jacket with faux leather contrast sleeves and chenille TF embroidered chest patches.",
                    imagePrimary = "jacket_varsity_bomber",
                    imageSecondary = "jacket_varsity_bomber_model",
                    sizesCsv = "S,M,L,XL,XXL",
                    colorsCsv = "Crimson / Cream,All Black",
                    stockCount = 8,
                    tagsCsv = "jacket,varsity,bomber,limited"
                ),
                Product(
                    name = "Vintage Wash Heavyweight Tee",
                    category = "Printed T-Shirts",
                    subcategory = "Vintage Wash",
                    price = 899.0,
                    originalPrice = 1599.0,
                    discountPercent = 43,
                    rating = 4.6f,
                    reviewCount = 62,
                    isSale = true,
                    description = "Acid-washed vintage finish tee made with 100% carded cotton. Minimal chest insignia and raw hem detailing.",
                    imagePrimary = "tee_vintage_wash",
                    imageSecondary = "tee_vintage_wash_back",
                    sizesCsv = "S,M,L,XL",
                    colorsCsv = "Washed Slate,Desert Dust",
                    stockCount = 28,
                    tagsCsv = "printed,t-shirt,vintage,acid-wash"
                ),
                Product(
                    name = "Monochrome Patterned Casual Shirt",
                    category = "Shirts",
                    subcategory = "Casual Shirt",
                    price = 1199.0,
                    originalPrice = 1999.0,
                    discountPercent = 40,
                    rating = 4.7f,
                    reviewCount = 49,
                    description = "Crisp matte cotton shirt with geometric streetwear prints. Perfect for layering over graphic tees.",
                    imagePrimary = "shirt_monochrome",
                    imageSecondary = "shirt_monochrome_back",
                    sizesCsv = "M,L,XL,XXL",
                    colorsCsv = "Black & White",
                    stockCount = 22,
                    tagsCsv = "shirt,casual,monochrome,pattern"
                )
            )
            db.productDao().insertProducts(sampleProducts)
        }

        val coupons = listOf(
            Coupon("TEE100", "Instant ₹100 OFF on your order", fixedDiscount = 100.0, minOrderAmount = 600.0),
            Coupon("FUSION20", "20% OFF on all streetwear collections", discountPercent = 20, minOrderAmount = 1200.0),
            Coupon("FIRSTOVERSZ", "Flat 15% OFF for Oversized lovers", discountPercent = 15, minOrderAmount = 800.0)
        )
        db.couponDao().insertCoupons(coupons)

        // Seed initial sample reviews for first product
        if (db.reviewDao().getReviewsForProduct(1).first().isEmpty()) {
            db.reviewDao().addReview(
                Review(
                    productId = 1,
                    userName = "Karan Sharma",
                    rating = 5,
                    comment = "Insane quality! The 240 GSM weight is real and print doesn't fade after 5 washes. Worth every rupee.",
                    date = "Yesterday"
                )
            )
            db.reviewDao().addReview(
                Review(
                    productId = 1,
                    userName = "Ananya Roy",
                    rating = 5,
                    comment = "Bought for my boyfriend in size L. Fits perfectly boxy and streetwear ready!",
                    date = "3 days ago"
                )
            )
        }
    }
}
