package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AdminDashboardScreen(
    viewModel: MainViewModel,
    onBackToStore: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val products by viewModel.allProducts.collectAsState()
    val orders by viewModel.orders.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_dashboard_screen")
    ) {
        Surface(
            color = CrimsonPrimary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin",
                        tint = GoldAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TEEFUSION ADMIN PORTAL",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }

                IconButton(onClick = onBackToStore) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Admin", tint = Color.White)
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text(text = "OVERVIEW", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text(text = "PRODUCTS (${products.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                Text(text = "ORDERS (${orders.size})", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        when (selectedTab) {
            0 -> AdminOverview(products = products, orders = orders)
            1 -> AdminProductsList(products = products, onAddProduct = { viewModel.addProductAdmin(it) })
            2 -> AdminOrdersList(orders = orders, onUpdateStatus = { id, status -> viewModel.updateOrderStatus(id, status) })
        }
    }
}

@Composable
fun AdminOverview(products: List<Product>, orders: List<Order>) {
    val totalRevenue = orders.sumOf { it.totalAmount }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(text = "STORE METRICS", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AdminMetricCard(
                title = "Total Revenue",
                value = "₹${"%.2f".format(totalRevenue)}",
                color = CrimsonPrimary,
                modifier = Modifier.weight(1f)
            )
            AdminMetricCard(
                title = "Total Orders",
                value = "${orders.size}",
                color = GoldAccent,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AdminMetricCard(
                title = "Live Catalog",
                value = "${products.size} Items",
                color = Color(0xFF1B5E20),
                modifier = Modifier.weight(1f)
            )
            AdminMetricCard(
                title = "Pending Deliveries",
                value = "${orders.count { it.orderStatus != "DELIVERED" }}",
                color = Color(0xFFE65100),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "RECENT ORDERS", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        orders.take(5).forEach { order ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = order.orderNumber, fontWeight = FontWeight.Bold)
                        Text(text = order.customerName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(text = "₹${order.totalAmount.toInt()}", fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                    Text(text = order.orderStatus, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                }
            }
        }
    }
}

@Composable
fun AdminMetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = color)
        }
    }
}

@Composable
fun AdminProductsList(
    products: List<Product>,
    onAddProduct: (Product) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(products, key = { it.id }) { product ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = product.name, fontWeight = FontWeight.Bold)
                            Text(text = "Category: ${product.category} | Stock: ${product.stockCount}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(text = "₹${product.price.toInt()}", fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = CrimsonPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("admin_add_product_fab")
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Product")
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("T-Shirts") }
        var priceStr by remember { mutableStateOf("899") }
        var originalPriceStr by remember { mutableStateOf("1499") }
        var description by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "ADD NEW PRODUCT", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (Shirts, T-Shirts, Oversized, Jackets)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Discounted Price (₹)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = originalPriceStr, onValueChange = { originalPriceStr = it }, label = { Text("Original Price (₹)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = priceStr.toDoubleOrNull() ?: 799.0
                        val originalPrice = originalPriceStr.toDoubleOrNull() ?: 1299.0
                        val newProduct = Product(
                            name = title.ifBlank { "Custom Tee" },
                            category = category,
                            subcategory = "Streetwear",
                            price = price,
                            originalPrice = originalPrice,
                            discountPercent = (((originalPrice - price) / originalPrice) * 100).toInt(),
                            rating = 4.8f,
                            reviewCount = 12,
                            isNew = true,
                            isBestseller = true,
                            isSale = true,
                            isTrending = true,
                            isLimitedEdition = false,
                            description = description.ifBlank { "Premium 240 GSM bio-washed heavy cotton streetwear tee." },
                            fabricInfo = "100% Super Combed Heavyweight Cotton, 240 GSM",
                            careInstructions = "Machine wash cold inside out",
                            imagePrimary = "https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=800",
                            imageSecondary = "https://images.unsplash.com/photo-1521572267360-ee0c2909d518?w=800",
                            sizesCsv = "S,M,L,XL,XXL",
                            colorsCsv = "Midnight Black,Pure White",
                            stockCount = 50,
                            tagsCsv = "streetwear,graphic,oversized"
                        )
                        onAddProduct(newProduct)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text(text = "SAVE PRODUCT")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(text = "CANCEL")
                }
            }
        )
    }
}

@Composable
fun AdminOrdersList(
    orders: List<Order>,
    onUpdateStatus: (Long, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = order.orderNumber, fontWeight = FontWeight.Bold)
                        Text(text = "₹${order.totalAmount.toInt()}", fontWeight = FontWeight.Bold, color = CrimsonPrimary)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Customer: ${order.customerName} (${order.customerPhone})", fontSize = 12.sp)
                    Text(text = "Address: ${order.shippingAddress}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Current Status: ${order.orderStatus}", fontWeight = FontWeight.Bold, color = GoldAccent, fontSize = 13.sp)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Update Status:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = order.orderStatus == "Order Placed",
                            onClick = { onUpdateStatus(order.id, "Order Placed") },
                            label = { Text("Placed", fontSize = 10.sp) }
                        )
                        FilterChip(
                            selected = order.orderStatus == "Processing",
                            onClick = { onUpdateStatus(order.id, "Processing") },
                            label = { Text("Processing", fontSize = 10.sp) }
                        )
                        FilterChip(
                            selected = order.orderStatus == "Shipped",
                            onClick = { onUpdateStatus(order.id, "Shipped") },
                            label = { Text("Shipped", fontSize = 10.sp) }
                        )
                        FilterChip(
                            selected = order.orderStatus == "Delivered",
                            onClick = { onUpdateStatus(order.id, "Delivered") },
                            label = { Text("Delivered", fontSize = 10.sp) }
                        )
                    }
                }
            }
        }
    }
}
