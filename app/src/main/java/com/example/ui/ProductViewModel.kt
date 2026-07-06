package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Coupon
import com.example.data.Product
import com.example.data.ProductRepository
import com.example.data.StorePrice
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    // Lists of products, prices and coupons from repository
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val prices: StateFlow<List<StorePrice>> = repository.allPrices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val coupons: StateFlow<List<Coupon>> = repository.allCoupons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and Filter States
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Tümü")
    val selectedCategory = _selectedCategory.asStateFlow()

    // Filtered products flow
    val filteredProducts: StateFlow<List<Product>> = combine(products, _searchQuery, _selectedCategory) { list, query, category ->
        list.filter { product ->
            val matchesQuery = product.name.contains(query, ignoreCase = true) || 
                               product.category.contains(query, ignoreCase = true)
            val matchesCategory = category == "Tümü" || product.category == category
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Unique Categories List
    val categories: StateFlow<List<String>> = products.combine(MutableStateFlow(Unit)) { list, _ ->
        val cats = list.map { it.category }.distinct().toMutableList()
        cats.add(0, "Tümü")
        cats
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("Tümü"))

    // Unit Price Calculator State
    private val _unitPriceA = MutableStateFlow(0.0)
    private val _unitSizeA = MutableStateFlow(0.0)
    private val _unitPriceB = MutableStateFlow(0.0)
    private val _unitSizeB = MutableStateFlow(0.0)

    val unitPriceA = _unitPriceA.asStateFlow()
    val unitSizeA = _unitSizeA.asStateFlow()
    val unitPriceB = _unitPriceB.asStateFlow()
    val unitSizeB = _unitSizeB.asStateFlow()

    // Cart Simulator State for Automatic Coupon Finder
    private val _simStore = MutableStateFlow("Trendyol")
    val simStore = _simStore.asStateFlow()

    private val _simCartTotal = MutableStateFlow(0.0)
    val simCartTotal = _simCartTotal.asStateFlow()

    private val _isSimulating = MutableStateFlow(false)
    val isSimulating = _isSimulating.asStateFlow()

    private val _simResult = MutableStateFlow<SimulationResult?>(null)
    val simResult = _simResult.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    // Product actions
    fun addProductWithPrice(name: String, category: String, desc: String, storeName: String, price: Double) {
        viewModelScope.launch {
            val prodId = repository.insertProduct(Product(name = name, category = category, description = desc))
            if (price > 0 && storeName.isNotBlank()) {
                repository.insertPrice(StorePrice(productId = prodId, storeName = storeName, price = price))
            }
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun addPriceForProduct(productId: Long, storeName: String, price: Double) {
        viewModelScope.launch {
            repository.insertPrice(StorePrice(productId = productId, storeName = storeName, price = price))
        }
    }

    // Coupon actions
    fun addCoupon(storeName: String, code: String, discount: Double, isPercent: Boolean, minPurchase: Double, desc: String) {
        viewModelScope.launch {
            repository.insertCoupon(
                Coupon(
                    storeName = storeName,
                    code = code,
                    discountValue = discount,
                    isPercent = isPercent,
                    minPurchase = minPurchase,
                    description = desc
                )
            )
        }
    }

    fun deleteCoupon(coupon: Coupon) {
        viewModelScope.launch {
            repository.deleteCoupon(coupon)
        }
    }

    // Unit calculator actions
    fun setCalculatorValues(priceA: Double, sizeA: Double, priceB: Double, sizeB: Double) {
        _unitPriceA.value = priceA
        _unitSizeA.value = sizeA
        _unitPriceB.value = priceB
        _unitSizeB.value = sizeB
    }

    // Automatic Coupon Application simulation
    fun setSimStore(store: String) {
        _simStore.value = store
        _simResult.value = null // reset result on change
    }

    fun setSimCartTotal(total: Double) {
        _simCartTotal.value = total
        _simResult.value = null // reset result on change
    }

    fun runCouponOptimization() {
        val total = _simCartTotal.value
        val store = _simStore.value
        if (total <= 0) return

        viewModelScope.launch {
            _isSimulating.value = true
            _simResult.value = null
            
            // Artificial delay to make it feel like "scanning and applying coupons in real-time"
            delay(1500)

            // Find valid coupons for this store
            val storeCoupons = coupons.value.filter { 
                it.storeName.equals(store, ignoreCase = true) && total >= it.minPurchase 
            }

            if (storeCoupons.isEmpty()) {
                _simResult.value = SimulationResult(
                    originalTotal = total,
                    finalTotal = total,
                    discountAmount = 0.0,
                    appliedCoupon = null,
                    message = "Bu mağaza veya sepet tutarı için geçerli kupon bulunamadı."
                )
                _isSimulating.value = false
                return@launch
            }

            // Test and find the best coupon (the one that gives the maximum discount)
            var bestCoupon: Coupon? = null
            var maxDiscount = 0.0

            for (coupon in storeCoupons) {
                val discount = if (coupon.isPercent) {
                    (total * (coupon.discountValue / 100.0))
                } else {
                    coupon.discountValue
                }

                // Cap discount to total (cannot discount more than cart value)
                val actualDiscount = kotlin.math.min(discount, total)

                if (actualDiscount > maxDiscount) {
                    maxDiscount = actualDiscount
                    bestCoupon = coupon
                }
            }

            val finalTotal = total - maxDiscount
            _simResult.value = SimulationResult(
                originalTotal = total,
                finalTotal = finalTotal,
                discountAmount = maxDiscount,
                appliedCoupon = bestCoupon,
                message = "${bestCoupon?.code} kuponu başarıyla uygulandı! %${if (bestCoupon?.isPercent == true) bestCoupon.discountValue.toInt().toString() + " indirim" else maxDiscount.toString() + " TL indirim"} kazanıldı."
            )
            _isSimulating.value = false
        }
    }
}

data class SimulationResult(
    val originalTotal: Double,
    val finalTotal: Double,
    val discountAmount: Double,
    val appliedCoupon: Coupon?,
    val message: String
)
