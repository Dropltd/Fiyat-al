package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Coupon
import com.example.data.Product
import com.example.data.ProductDatabase
import com.example.data.ProductRepository
import com.example.data.StorePrice
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.ProductViewModel
import androidx.compose.foundation.border
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get repository instance
        val database = ProductDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = ProductRepository(database.productDao(), database.couponDao())

        setContent {
            MyApplicationTheme {
                val factory = remember { ViewModelFactory(repository) }
                val viewModel: ProductViewModel = viewModel(factory = factory)
                MainScreen(viewModel)
            }
        }
    }
}

class ViewModelFactory(private val repository: ProductRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(repository) as T
        }
        throw IllegalArgumentException("Bilinmeyen ViewModel sınıfı")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: ProductViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showAddCouponDialog by remember { mutableStateOf(false) }
    var showCalculatorDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        // Sleek App Logo Brand Badge with highly rounded corners
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "FiyatBul Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "FiyatBul",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = (-0.5).sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    // Calculator Icon Action
                    IconButton(
                        onClick = { showCalculatorDialog = true },
                        modifier = Modifier.testTag("calculator_header_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Birim Hesaplayıcı",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    // Profile/Notifications visual icons for Sleek Polish
                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(36.dp)
                            .background(
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3F4F9),
                tonalElevation = 0.dp,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                )
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ShoppingBag, contentDescription = "Ürünler") },
                    label = { Text("Kıyasla", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001A41),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        indicatorColor = Color(0xFFD8E2FF),
                        selectedTextColor = Color(0xFF001A41)
                    ),
                    modifier = Modifier.testTag("tab_compare")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = "Kuponlar") },
                    label = { Text("Kuponlar", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001A41),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        indicatorColor = Color(0xFFD8E2FF),
                        selectedTextColor = Color(0xFF001A41)
                    ),
                    modifier = Modifier.testTag("tab_coupons")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Percent, contentDescription = "Kupon Uygula") },
                    label = { Text("Akıllı Sepet", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF001A41),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        indicatorColor = Color(0xFFD8E2FF),
                        selectedTextColor = Color(0xFF001A41)
                    ),
                    modifier = Modifier.testTag("tab_cart")
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { showAddProductDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_product")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ürün Ekle")
                }
            } else if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddCouponDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_coupon")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Kupon Ekle")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> CompareScreenTab(viewModel)
                1 -> CouponsScreenTab(viewModel)
                2 -> SmartCartScreenTab(viewModel)
            }
        }
    }

    // Modal Dialogs
    if (showAddProductDialog) {
        AddProductDialog(
            viewModel = viewModel,
            onDismiss = { showAddProductDialog = false }
        )
    }

    if (showAddCouponDialog) {
        AddCouponDialog(
            viewModel = viewModel,
            onDismiss = { showAddCouponDialog = false }
        )
    }

    if (showCalculatorDialog) {
        CalculatorDialog(
            onDismiss = { showCalculatorDialog = false }
        )
    }
}

// ==========================================
// PROMO BANNER CAROUSEL (Dynamic 3-4 Banners)
// ==========================================
@Composable
fun PromoBannerCarousel() {
    val banners = listOf(
        R.drawable.img_banner_iphone,
        R.drawable.img_banner_airpods,
        R.drawable.img_banner_ps5,
        R.drawable.img_hero_banner
    )
    var currentIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(4000)
            currentIndex = (currentIndex + 1) % banners.size
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
        ) {
            Crossfade(
                targetState = currentIndex,
                animationSpec = androidx.compose.animation.core.tween(durationMillis = 800),
                label = "BannerTransition"
            ) { index ->
                val bannerRes = banners[index]
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = bannerRes),
                        contentDescription = "Promo Banner ${index + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Overlays / Details for the 4th banner to keep it ultra-premium
                    if (bannerRes == R.drawable.img_hero_banner) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_logo),
                                    contentDescription = "FiyatBul",
                                    modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp))
                                )
                                Text(
                                    text = "FiyatBul",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Alışverişte Akıllı Tasarruf",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "En uygun fiyatları bulun, kuponları otomatik sorgulayın.",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Custom elegant dot indicators
        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            banners.forEachIndexed { index, _ ->
                val isSelected = index == currentIndex
                val width by animateDpAsState(
                    targetValue = if (isSelected) 18.dp else 6.dp,
                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy),
                    label = "IndicatorWidth"
                )
                val color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(width)
                        .background(color, shape = CircleShape)
                        .clickable { currentIndex = index }
                )
            }
        }
    }
}

// ==========================================
// TAB 1: COMPARE PRODUCTS
// ==========================================
@Composable
fun CompareScreenTab(viewModel: ProductViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val prices by viewModel.prices.collectAsState()

    var expandedProductId by remember { mutableStateOf<Long?>(null) }
    var showAddPriceDialogForId by remember { mutableStateOf<Long?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Dynamic Hero Image Carousel
        PromoBannerCarousel()

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(56.dp)
                .testTag("search_product_field"),
            placeholder = { Text("Ürün veya marka ara...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Temizle")
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = Color(0xFFEEF0FA),
                unfocusedContainerColor = Color(0xFFEEF0FA)
            ),
            shape = CircleShape
        )

        // Category Quick Filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = category == selectedCategory
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clickable { viewModel.updateSelectedCategory(category) }
                        .testTag("category_filter_$category")
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Products List
        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ürün Bulunamadı",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "Aradığınız kriterlere uygun kayıt bulunmuyor. Yeni bir ürün ekleyebilirsiniz.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    val productPrices = prices.filter { it.productId == product.id }.sortedBy { it.price }
                    val isExpanded = expandedProductId == product.id

                    ProductCompareCard(
                        product = product,
                        prices = productPrices,
                        isExpanded = isExpanded,
                        onCardClick = {
                            expandedProductId = if (isExpanded) null else product.id
                        },
                        onDeleteClick = {
                            viewModel.deleteProduct(product)
                        },
                        onAddPriceClick = {
                            showAddPriceDialogForId = product.id
                        }
                    )
                }
            }
        }
    }

    if (showAddPriceDialogForId != null) {
        AddPriceDialog(
            productId = showAddPriceDialogForId!!,
            onDismiss = { showAddPriceDialogForId = null },
            onSave = { store, price ->
                viewModel.addPriceForProduct(showAddPriceDialogForId!!, store, price)
                showAddPriceDialogForId = null
            }
        )
    }
}

@Composable
fun ProductCompareCard(
    product: Product,
    prices: List<StorePrice>,
    isExpanded: Boolean,
    onCardClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onAddPriceClick: () -> Unit
) {
    val df = remember { DecimalFormat("#,##0.00") }
    val cheapest = prices.firstOrNull()
    val expensive = prices.lastOrNull()
    val difference = if (cheapest != null && expensive != null) expensive.price - cheapest.price else 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(24.dp)
            )
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        if (cheapest != null) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.secondary,
                                        shape = RoundedCornerShape(50)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "EN İYİ TEKLİF",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = product.category.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Text(
                        text = product.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (cheapest != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "En Ucuz",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${df.format(cheapest.price)} TL",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Text(
                            text = "Fiyat Yok",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Detay",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            if (product.description.isNotBlank()) {
                Text(
                    text = product.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Quick pricing comparison summary
            if (cheapest != null && expensive != null && cheapest.id != expensive.id && !isExpanded) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.04f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mağazalar arası kazanç potansiyeli:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                    Text(
                        text = "${df.format(difference)} TL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Expanded Detail View
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Mağaza Fiyat Karşılaştırması",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (prices.isEmpty()) {
                        Text(
                            text = "Bu ürün için henüz bir fiyat kaydı eklenmedi.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            prices.forEachIndexed { index, storePrice ->
                                val isCheapest = index == 0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isCheapest) MaterialTheme.colorScheme.primary.copy(alpha = 0.06f) else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isCheapest) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Storefront,
                                            contentDescription = null,
                                            tint = if (isCheapest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = storePrice.storeName,
                                            fontSize = 14.sp,
                                            fontWeight = if (isCheapest) FontWeight.Bold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isCheapest) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(MaterialTheme.colorScheme.secondary, shape = RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "En Avantajlı",
                                                    color = Color.White,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "${df.format(storePrice.price)} TL",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCheapest) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onDeleteClick,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("btn_delete_product_${product.id}")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sil", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = onAddPriceClick,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("btn_add_price_${product.id}")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Yeni Fiyat", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TAB 2: DISCOUNT COUPONS SCREEN
// ==========================================
@Composable
fun CouponsScreenTab(viewModel: ProductViewModel) {
    val coupons by viewModel.coupons.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var selectedStoreFilter by remember { mutableStateOf("Tümü") }
    val storesList = remember(coupons) {
        val list = coupons.map { it.storeName }.distinct().toMutableList()
        list.add(0, "Tümü")
        list
    }

    val filteredCoupons = remember(coupons, selectedStoreFilter) {
        if (selectedStoreFilter == "Tümü") {
            coupons
        } else {
            coupons.filter { it.storeName == selectedStoreFilter }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Quick Header Info
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.07f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Güvenilir & Güncel Kuponlar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Kuponları kopyalayarak ödeme adımında kullanabilir veya Akıllı Sepet sayfamızda otomatik test edebilirsiniz.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Store filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(storesList) { store ->
                val isSelected = store == selectedStoreFilter
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                    border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
                    modifier = Modifier
                        .clickable { selectedStoreFilter = store }
                        .testTag("coupon_store_filter_$store")
                ) {
                    Text(
                        text = store,
                        color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Coupon List
        if (filteredCoupons.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Kupon Bulunamadı",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredCoupons, key = { it.id }) { coupon ->
                    CouponCard(
                        coupon = coupon,
                        onCopyClick = {
                            clipboardManager.setText(AnnotatedString(coupon.code))
                            Toast.makeText(context, "${coupon.code} kopyalandı!", Toast.LENGTH_SHORT).show()
                        },
                        onDeleteClick = {
                            viewModel.deleteCoupon(coupon)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CouponCard(
    coupon: Coupon,
    onCopyClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    // Elegant border styling based on the store
    val storeColor = when (coupon.storeName.lowercase()) {
        "trendyol" -> Color(0xFFF97316) // Orange
        "amazon" -> Color(0xFF0284C7)    // Blue
        "hepsiburada" -> Color(0xFFEA580C) // Deep orange
        "migros" -> Color(0xFFF59E0B)    // Amber
        "carrefoursa" -> Color(0xFF1D4ED8) // Navy Blue
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(20.dp)
            )
            .testTag("coupon_card_${coupon.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Content: Discount value & Store info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(storeColor.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = coupon.storeName.uppercase(),
                            color = storeColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    if (coupon.minPurchase > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Min: ${coupon.minPurchase.toInt()} TL",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }

                Text(
                    text = if (coupon.isPercent) "%${coupon.discountValue.toInt()} İndirim" else "${coupon.discountValue.toInt()} TL İndirim",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp)
                )

                if (coupon.description.isNotBlank()) {
                    Text(
                        text = coupon.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Right Content: Code Box and Copy Button
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                // Code box with simulated dash border
                Box(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable { onCopyClick() }
                        .testTag("coupon_code_click_${coupon.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = coupon.code,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Kopyala",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(24.dp)
                        .testTag("btn_delete_coupon_${coupon.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Kupon Sil",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}


// ==========================================
// TAB 3: SMART CART AUTOMATIC COUPON FINDER
// ==========================================
@Composable
fun SmartCartScreenTab(viewModel: ProductViewModel) {
    val simStore by viewModel.simStore.collectAsState()
    val simCartTotal by viewModel.simCartTotal.collectAsState()
    val isSimulating by viewModel.isSimulating.collectAsState()
    val simResult by viewModel.simResult.collectAsState()
    val coupons by viewModel.coupons.collectAsState()

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val df = remember { DecimalFormat("#,##0.00") }

    // Deduplicate store names from actual coupons for selection dropdown
    val storesForSelector = remember(coupons) {
        val list = coupons.map { it.storeName }.distinct().toMutableList()
        if (list.isEmpty()) {
            list.addAll(listOf("Trendyol", "Amazon", "Hepsiburada", "Migros", "CarrefourSA"))
        }
        list
    }

    var dropdownExpanded by remember { mutableStateOf(false) }
    var cartInputString by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Section 1: Intro (Sleek Interface Styled Banner)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F3FF)
                ),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD8E2FF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // White icon box matching HTML "auto_fix_high"
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.White, shape = RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFD8E2FF), shape = RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF006A6A),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Otomatik Kupon Uygulama",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B1B1F)
                        )
                        Text(
                            text = "Sepette en uygun indirim saniyeler içinde hazır!",
                            fontSize = 11.sp,
                            color = Color(0xFF44474E),
                            lineHeight = 15.sp
                        )
                    }

                    // Active badge
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(start = 2.dp)
                    ) {
                        Text(
                            text = "AKTİF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF005AC1)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF006A6A), shape = CircleShape)
                        )
                    }
                }
            }
        }

        // Section 2: Input Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Sepet Detayları",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Mağaza Seçimi Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = simStore,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Alışveriş Yapılan Mağaza") },
                            trailingIcon = {
                                IconButton(onClick = { dropdownExpanded = true }) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Seç")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { dropdownExpanded = true }
                                .testTag("select_store_dropdown"),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )

                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false },
                            modifier = Modifier.fillMaxWidth(0.85f)
                        ) {
                            storesForSelector.forEach { store ->
                                DropdownMenuItem(
                                    text = { Text(store) },
                                    onClick = {
                                        viewModel.setSimStore(store)
                                        dropdownExpanded = false
                                    },
                                    modifier = Modifier.testTag("store_option_$store")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sepet Tutarı Girişi
                    OutlinedTextField(
                        value = cartInputString,
                        onValueChange = {
                            cartInputString = it
                            val parsedValue = it.toDoubleOrNull() ?: 0.0
                            viewModel.setSimCartTotal(parsedValue)
                        },
                        label = { Text("Sepet Toplam Tutarı (TL)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("Örn: 350") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_total_input"),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Optimize Button
                    Button(
                        onClick = { viewModel.runCouponOptimization() },
                        enabled = simCartTotal > 0 && !isSimulating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("btn_apply_coupons"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isSimulating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Kuponlar Deneniyor...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kuponları Otomatik Sorgula", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Section 3: Animated Scanning Simulation State
        if (isSimulating) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Mağazadaki Tüm Kuponlar Test Ediliyor...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Kupon limitleri, minimum sepet koşulları ve en yüksek indirim oranı hesaplanıyor...",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Section 4: Simulation Result Card
        if (simResult != null && !isSimulating) {
            item {
                val result = simResult!!
                val hasDiscount = result.discountAmount > 0

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasDiscount) Color(0xFF006A6A).copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (hasDiscount) Color(0xFF006A6A).copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.testTag("simulation_result_card")
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (hasDiscount) Icons.Default.CheckCircle else Icons.Default.Info,
                                contentDescription = null,
                                tint = if (hasDiscount) Color(0xFF006A6A) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasDiscount) "Harika! En İyi Fırsat Yakalandı" else "Sorgulama Tamamlandı",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasDiscount) Color(0xFF006A6A) else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bill Details
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Sepet Tutarı:",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${df.format(result.originalTotal)} TL",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        if (hasDiscount) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Uygulanan Kupon:",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF006A6A).copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = result.appliedCoupon?.code ?: "",
                                            color = Color(0xFF006A6A),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = "-${df.format(result.discountAmount)} TL",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF006A6A)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ödenecek Net Tutar:",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${df.format(result.finalTotal)} TL",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (hasDiscount) Color(0xFF006A6A) else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (hasDiscount) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF006A6A).copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Tebrikler! Toplamda ${df.format(result.discountAmount)} TL anında tasarruf ettiniz. Kupon kodunu kopyalayarak ödemede kullanabilirsiniz:",
                                        fontSize = 12.sp,
                                        color = Color(0xFF006A6A),
                                        lineHeight = 16.sp
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(result.appliedCoupon?.code ?: ""))
                                            Toast.makeText(context, "${result.appliedCoupon?.code} kopyalandı!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006A6A)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(38.dp)
                                            .testTag("btn_copy_applied_code")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Kodu Kopyala: ${result.appliedCoupon?.code}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = result.message,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// DIALOGS & FORMS
// ==========================================

@Composable
fun AddProductDialog(viewModel: ProductViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Ürün Ekle", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Ürün Adı") },
                    placeholder = { Text("Örn: Sütaş Kaşar Peyniri 500g") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_product_name"),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Kategori") },
                    placeholder = { Text("Örn: Gıda, Elektronik, Temizlik") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_product_category"),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Açıklama (Opsiyonel)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_product_desc"),
                    shape = RoundedCornerShape(16.dp)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Text("İlk Fiyat Kaydı (Opsiyonel)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Mağaza") },
                        placeholder = { Text("Örn: Migros") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_product_store"),
                        shape = RoundedCornerShape(16.dp)
                    )

                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Fiyat") },
                        placeholder = { Text("Örn: 145.90") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_product_price"),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && category.isNotBlank()) {
                        val parsedPrice = priceInput.toDoubleOrNull() ?: 0.0
                        viewModel.addProductWithPrice(name, category, desc, storeName, parsedPrice)
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank() && category.isNotBlank(),
                modifier = Modifier.testTag("btn_save_product")
            ) {
                Text("Ekle")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun AddPriceDialog(
    productId: Long,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {
    var storeName by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Fiyat Ekle", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Mağaza Adı") },
                    placeholder = { Text("Örn: Trendyol, Amazon, A101") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_price_store"),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = priceInput,
                    onValueChange = { priceInput = it },
                    label = { Text("Fiyat (TL)") },
                    placeholder = { Text("Örn: 99.90") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_price_val"),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceInput.toDoubleOrNull() ?: 0.0
                    if (storeName.isNotBlank() && price > 0) {
                        onSave(storeName, price)
                    }
                },
                enabled = storeName.isNotBlank() && (priceInput.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.testTag("btn_save_price")
            ) {
                Text("Fiyatı Kaydet")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun AddCouponDialog(viewModel: ProductViewModel, onDismiss: () -> Unit) {
    var storeName by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var discountInput by remember { mutableStateOf("") }
    var isPercent by remember { mutableStateOf(false) }
    var minPurchaseInput by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni İndirim Kuponu Ekle", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Mağaza Adı") },
                    placeholder = { Text("Örn: Trendyol") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_coupon_store"),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Kupon Kodu") },
                    placeholder = { Text("Örn: SEPETTE50") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_coupon_code"),
                    shape = RoundedCornerShape(16.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = discountInput,
                        onValueChange = { discountInput = it },
                        label = { Text("İndirim Değeri") },
                        placeholder = { Text("Örn: 50") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_coupon_discount"),
                        shape = RoundedCornerShape(16.dp)
                    )

                    // Toggle discount type
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(0.8f)) {
                        Text("Tipi", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (!isPercent) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { isPercent = false }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("TL", color = if (!isPercent) Color.White else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isPercent) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { isPercent = true }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("%", color = if (isPercent) Color.White else MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = minPurchaseInput,
                    onValueChange = { minPurchaseInput = it },
                    label = { Text("Minimum Sepet Tutarı (TL) - Opsiyonel") },
                    placeholder = { Text("Örn: 250") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_coupon_min"),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Kupon Açıklaması (Opsiyonel)") },
                    placeholder = { Text("Örn: 250 TL ve üzeri alışverişlerde geçerlidir.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_coupon_desc"),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val discount = discountInput.toDoubleOrNull() ?: 0.0
                    val minPurchase = minPurchaseInput.toDoubleOrNull() ?: 0.0
                    if (storeName.isNotBlank() && code.isNotBlank() && discount > 0) {
                        viewModel.addCoupon(storeName, code, discount, isPercent, minPurchase, desc)
                        onDismiss()
                    }
                },
                enabled = storeName.isNotBlank() && code.isNotBlank() && (discountInput.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier.testTag("btn_save_coupon")
            ) {
                Text("Kuponu Kaydet")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
fun CalculatorDialog(onDismiss: () -> Unit) {
    var priceA by remember { mutableStateOf("") }
    var sizeA by remember { mutableStateOf("") }
    var priceB by remember { mutableStateOf("") }
    var sizeB by remember { mutableStateOf("") }

    var resultText by remember { mutableStateOf("") }
    var recommendationText by remember { mutableStateOf("") }

    val df = remember { DecimalFormat("#,##0.00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Birim Fiyat Hesaplayıcı", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Aynı ürünün farklı paket boyutlarını kıyaslayarak (örn: 400g vs 1kg) hangisinin bütçenize daha dost olduğunu saniyeler içinde hesaplayın.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                // Ürün A
                Text("1. Ürün (Örn: Küçük Paket)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceA,
                        onValueChange = { priceA = it },
                        label = { Text("Fiyat (TL)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_price_a"),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = sizeA,
                        onValueChange = { sizeA = it },
                        label = { Text("Miktar (gr / kg / lt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_size_a"),
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Ürün B
                Text("2. Ürün (Örn: Büyük Paket)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceB,
                        onValueChange = { priceB = it },
                        label = { Text("Fiyat (TL)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_price_b"),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = sizeB,
                        onValueChange = { sizeB = it },
                        label = { Text("Miktar (gr / kg / lt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("calc_size_b"),
                        shape = RoundedCornerShape(16.dp)
                    )
                }

                // Dynamic calculations
                val pA = priceA.toDoubleOrNull() ?: 0.0
                val sA = sizeA.toDoubleOrNull() ?: 0.0
                val pB = priceB.toDoubleOrNull() ?: 0.0
                val sB = sizeB.toDoubleOrNull() ?: 0.0

                if (pA > 0 && sA > 0 && pB > 0 && sB > 0) {
                    val ratioA = pA / sA
                    val ratioB = pB / sB

                    val percentSavings = if (ratioA > ratioB) {
                        ((ratioA - ratioB) / ratioA) * 100
                    } else {
                        ((ratioB - ratioA) / ratioB) * 100
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF006A6A).copy(alpha = 0.08f), shape = RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF006A6A).copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Kıyaslama Sonucu",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF006A6A)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "1. Ürün Birim Fiyatı: ${df.format(ratioA * 1000)} TL / 1000 birim\n" +
                                       "2. Ürün Birim Fiyatı: ${df.format(ratioB * 1000)} TL / 1000 birim",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (ratioA > ratioB) {
                                    "✨ 2. Ürün yaklaşık %${df.format(percentSavings)} daha avantajlı!"
                                } else if (ratioB > ratioA) {
                                    "✨ 1. Ürün yaklaşık %${df.format(percentSavings)} daha bütçe dostu!"
                                } else {
                                    "İki ürünün de birim maliyeti tamamen eşit."
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF006A6A)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_close_calculator")
            ) {
                Text("Anlaşıldı")
            }
        }
    )
}
