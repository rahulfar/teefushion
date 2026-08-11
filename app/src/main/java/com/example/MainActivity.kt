package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.TeeFusionTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TeeFusionTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp(viewModel: MainViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val trendingProducts by viewModel.trendingProducts.collectAsState()
    val newArrivals by viewModel.newArrivals.collectAsState()
    val bestsellers by viewModel.bestsellers.collectAsState()
    val saleProducts by viewModel.saleProducts.collectAsState()
    val selectedProduct by viewModel.selectedProduct.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val cartSummary by viewModel.cartSummary.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val notification by viewModel.userNotification.collectAsState()
    val quickViewProduct by viewModel.quickViewProduct.collectAsState()
    val isSizeChartOpen by viewModel.isSizeChartOpen.collectAsState()
    val context = LocalContext.current

    val totalCartCount = cartItems.sumOf { it.quantity }
    val wishlistProductIds = remember(wishlistItems) { wishlistItems.map { it.productId }.toSet() }

    // Handle toast notifications
    LaunchedEffect(notification) {
        notification?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.dismissNotification()
        }
    }

    // System Back Handler
    BackHandler(enabled = currentScreen != Screen.Home) {
        viewModel.navigateTo(Screen.Home)
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_app_scaffold"),
        topBar = {
            if (currentScreen != Screen.AdminDashboard) {
                AppHeader(
                    cartCount = totalCartCount,
                    wishlistCount = wishlistProductIds.size,
                    isAdminMode = isAdminMode,
                    onSearchClick = { viewModel.navigateTo(Screen.Search) },
                    onWishlistClick = { viewModel.navigateTo(Screen.Wishlist) },
                    onCartClick = { viewModel.navigateTo(Screen.Cart) },
                    onAccountClick = { viewModel.navigateTo(Screen.CustomerAccount) },
                    onLogoClick = { viewModel.navigateTo(Screen.Home) },
                    onToggleAdminMode = { viewModel.toggleAdminMode() }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (val screen = currentScreen) {
                    is Screen.Home -> {
                        HomeScreen(
                            trendingProducts = trendingProducts,
                            newArrivals = newArrivals,
                            bestsellers = bestsellers,
                            saleProducts = saleProducts,
                            wishlistProductIds = wishlistProductIds,
                            onProductClick = { productId ->
                                viewModel.navigateTo(Screen.ProductDetail(productId))
                            },
                            onWishlistToggle = { productId ->
                                viewModel.toggleWishlist(productId)
                            },
                            onQuickViewClick = { product ->
                                viewModel.openQuickView(product)
                            },
                            onAddToCart = { product, size, color ->
                                viewModel.addToCart(product, size, color)
                            },
                            onCategoryClick = { category ->
                                viewModel.navigateTo(Screen.Catalog(category = category))
                            },
                            onStaticPageClick = { pageType ->
                                viewModel.navigateTo(Screen.StaticPage(pageType))
                            }
                        )
                    }

                    is Screen.Catalog -> {
                        CatalogScreen(
                            categoryTitle = screen.category,
                            products = allProducts,
                            wishlistProductIds = wishlistProductIds,
                            filterState = filterState,
                            onFilterChange = { updateFn -> viewModel.updateFilter(updateFn) },
                            onResetFilter = { viewModel.resetFilter() },
                            onProductClick = { productId ->
                                viewModel.navigateTo(Screen.ProductDetail(productId))
                            },
                            onWishlistToggle = { productId ->
                                viewModel.toggleWishlist(productId)
                            },
                            onQuickViewClick = { product ->
                                viewModel.openQuickView(product)
                            },
                            onAddToCart = { product, size, color ->
                                viewModel.addToCart(product, size, color)
                            }
                        )
                    }

                    is Screen.ProductDetail -> {
                        ProductDetailScreen(
                            product = selectedProduct,
                            reviews = emptyList(),
                            recommendations = trendingProducts,
                            isWishlisted = selectedProduct?.let { p -> wishlistProductIds.contains(p.id) } ?: false,
                            onWishlistToggle = { selectedProduct?.let { viewModel.toggleWishlist(it.id) } },
                            onAddToCart = { product, size, color, qty ->
                                viewModel.addToCart(product, size, color, qty)
                            },
                            onBuyNow = { product, size, color, qty ->
                                viewModel.addToCart(product, size, color, qty)
                                viewModel.navigateTo(Screen.Checkout)
                            },
                            onOpenSizeChart = { viewModel.openSizeChart() },
                            onSubmitReview = { rating, comment ->
                                selectedProduct?.let { viewModel.submitReview(it.id, rating, comment) }
                            },
                            onProductClick = { id ->
                                viewModel.navigateTo(Screen.ProductDetail(id))
                            }
                        )
                    }

                    is Screen.Search -> {
                        SearchScreen(
                            searchQuery = searchQuery,
                            onQueryChange = { viewModel.setSearchQuery(it) },
                            searchResults = searchResults,
                            wishlistProductIds = wishlistProductIds,
                            onProductClick = { id ->
                                viewModel.navigateTo(Screen.ProductDetail(id))
                            },
                            onWishlistToggle = { id ->
                                viewModel.toggleWishlist(id)
                            },
                            onQuickViewClick = { product ->
                                viewModel.openQuickView(product)
                            },
                            onAddToCart = { product, size, color ->
                                viewModel.addToCart(product, size, color)
                            }
                        )
                    }

                    is Screen.Wishlist -> {
                        WishlistScreen(
                            allProducts = allProducts,
                            wishlistProductIds = wishlistProductIds,
                            onProductClick = { id ->
                                viewModel.navigateTo(Screen.ProductDetail(id))
                            },
                            onWishlistToggle = { id ->
                                viewModel.toggleWishlist(id)
                            },
                            onQuickViewClick = { product ->
                                viewModel.openQuickView(product)
                            },
                            onAddToCart = { product, size, color ->
                                viewModel.addToCart(product, size, color)
                            },
                            onExplore = {
                                viewModel.navigateTo(Screen.Catalog(category = "All"))
                            }
                        )
                    }

                    is Screen.Cart -> {
                        CartScreen(
                            cartItems = cartItems,
                            summary = cartSummary,
                            onUpdateQuantity = { item, qty ->
                                viewModel.updateCartQuantity(item, qty)
                            },
                            onRemoveItem = { id ->
                                viewModel.removeFromCart(id)
                            },
                            onApplyCoupon = { code ->
                                viewModel.applyCouponCode(code) { _, msg ->
                                    viewModel.showNotification(msg)
                                }
                            },
                            onRemoveCoupon = { viewModel.removeCoupon() },
                            onCheckoutClick = { viewModel.navigateTo(Screen.Checkout) },
                            onExploreProducts = { viewModel.navigateTo(Screen.Catalog(category = "All")) }
                        )
                    }

                    is Screen.Checkout -> {
                        CheckoutScreen(
                            summary = cartSummary,
                            initialName = viewModel.customerName,
                            initialPhone = viewModel.customerPhone,
                            initialEmail = viewModel.customerEmail,
                            initialAddress = viewModel.customerAddress,
                            onPlaceOrder = { paymentMethod ->
                                viewModel.placeOrder(paymentMethod) { orderId ->
                                    viewModel.navigateTo(Screen.OrderSuccess(orderId))
                                }
                            },
                            onNotification = { msg -> viewModel.showNotification(msg) }
                        )
                    }

                    is Screen.OrderSuccess -> {
                        val order = orders.find { it.id == screen.orderId }
                        OrderSuccessScreen(
                            order = order,
                            onTrackOrder = { orderId ->
                                viewModel.navigateTo(Screen.OrderTracking(orderId))
                            },
                            onContinueShopping = { viewModel.navigateTo(Screen.Home) }
                        )
                    }

                    is Screen.OrderTracking -> {
                        OrderTrackingScreen(
                            orders = orders,
                            targetOrderId = screen.orderId,
                            onExplore = { viewModel.navigateTo(Screen.Home) }
                        )
                    }

                    is Screen.CustomerAccount -> {
                        CustomerAccountScreen(
                            customerName = viewModel.customerName,
                            customerPhone = viewModel.customerPhone,
                            customerEmail = viewModel.customerEmail,
                            customerAddress = viewModel.customerAddress,
                            onNavigateOrders = { viewModel.navigateTo(Screen.OrderTracking()) },
                            onNavigateWishlist = { viewModel.navigateTo(Screen.Wishlist) },
                            onStaticPage = { pageType -> viewModel.navigateTo(Screen.StaticPage(pageType)) }
                        )
                    }

                    is Screen.StaticPage -> {
                        StaticPagesScreen(
                            pageType = screen.pageType,
                            onBackToStore = { viewModel.navigateTo(Screen.Home) }
                        )
                    }

                    is Screen.AdminDashboard -> {
                        AdminDashboardScreen(
                            viewModel = viewModel,
                            onBackToStore = { viewModel.toggleAdminMode() }
                        )
                    }
                }
            }

            if (currentScreen != Screen.AdminDashboard && currentScreen !is Screen.Checkout) {
                AppFooter(
                    onCategoryClick = { category ->
                        viewModel.navigateTo(Screen.Catalog(category = category))
                    },
                    onStaticPageClick = { pageType ->
                        viewModel.navigateTo(Screen.StaticPage(pageType))
                    }
                )
            }
        }
    }

    // Quick View Modal
    quickViewProduct?.let { product ->
        QuickViewModal(
            product = product,
            onAddToCart = { prod, size, color, qty ->
                viewModel.addToCart(prod, size, color, qty)
                viewModel.closeQuickView()
            },
            onViewFullDetails = { id ->
                viewModel.closeQuickView()
                viewModel.navigateTo(Screen.ProductDetail(id))
            },
            onDismiss = { viewModel.closeQuickView() }
        )
    }

    // Size Chart Modal
    if (isSizeChartOpen) {
        SizeChartModal(onDismiss = { viewModel.closeSizeChart() })
    }
}
