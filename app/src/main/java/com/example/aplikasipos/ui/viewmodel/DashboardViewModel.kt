package com.example.aplikasipos.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasipos.data.model.Transaction
import com.example.aplikasipos.data.model.DailySales
import com.example.aplikasipos.data.model.PaymentMethod
import com.example.aplikasipos.data.model.ProductSales
import com.example.aplikasipos.data.model.TransactionStatus
import com.example.aplikasipos.data.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DashboardViewModel : ViewModel() {
    private val repository = TransactionRepository()
    
    private val _todayTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val todayTransactions: StateFlow<List<Transaction>> = _todayTransactions.asStateFlow()
    
    private val _todayRevenue = MutableStateFlow(0.0)
    val todayRevenue: StateFlow<Double> = _todayRevenue.asStateFlow()
    
    private val _todayTransactionCount = MutableStateFlow(0)
    val todayTransactionCount: StateFlow<Int> = _todayTransactionCount.asStateFlow()
    
    private val _todayItemsSold = MutableStateFlow(0)
    val todayItemsSold: StateFlow<Int> = _todayItemsSold.asStateFlow()
    
    private val _todayProfit = MutableStateFlow(0.0)
    val todayProfit: StateFlow<Double> = _todayProfit.asStateFlow()
    
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    init {
        loadTodayData()
    }
    
    private fun loadTodayData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.getTodayTransactions().collect { transactions ->
                    _todayTransactions.value = transactions
                    _todayRevenue.value = transactions.sumOf { it.total }
                    _todayTransactionCount.value = transactions.size
                    _todayItemsSold.value = transactions.sumOf { it.totalItems }
                    _todayProfit.value = transactions.sumOf { it.profit }
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }
    
    fun refreshData() {
        loadTodayData()
    }
}

class ReportViewModel : ViewModel() {
    private val repository = TransactionRepository()
    
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()
    
    private val _dailySales = MutableStateFlow<List<DailySales>>(emptyList())
    val dailySales: StateFlow<List<DailySales>> = _dailySales.asStateFlow()
    
    private val _totalRevenue = MutableStateFlow(0.0)
    val totalRevenue: StateFlow<Double> = _totalRevenue.asStateFlow()
    
    private val _totalProfit = MutableStateFlow(0.0)
    val totalProfit: StateFlow<Double> = _totalProfit.asStateFlow()
    
    private val _totalTransactions = MutableStateFlow(0)
    val totalTransactions: StateFlow<Int> = _totalTransactions.asStateFlow()

    private val _previousRevenue = MutableStateFlow(0.0)
    val previousRevenue: StateFlow<Double> = _previousRevenue.asStateFlow()

    private val _previousProfit = MutableStateFlow(0.0)
    val previousProfit: StateFlow<Double> = _previousProfit.asStateFlow()

    private val _previousTransactions = MutableStateFlow(0)
    val previousTransactions: StateFlow<Int> = _previousTransactions.asStateFlow()

    private val _revenueChangePercent = MutableStateFlow(0.0)
    val revenueChangePercent: StateFlow<Double> = _revenueChangePercent.asStateFlow()

    private val _transactionsChangePercent = MutableStateFlow(0.0)
    val transactionsChangePercent: StateFlow<Double> = _transactionsChangePercent.asStateFlow()

    private val _averageChangePercent = MutableStateFlow(0.0)
    val averageChangePercent: StateFlow<Double> = _averageChangePercent.asStateFlow()

    private val _profitChangePercent = MutableStateFlow(0.0)
    val profitChangePercent: StateFlow<Double> = _profitChangePercent.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _startDate = MutableStateFlow<Date?>(null)
    val startDate: StateFlow<Date?> = _startDate.asStateFlow()

    private val _endDate = MutableStateFlow<Date?>(null)
    val endDate: StateFlow<Date?> = _endDate.asStateFlow()

    data class PaymentBreakdown(
        val method: PaymentMethod,
        val totalAmount: Double,
        val transactionCount: Int
    )

    data class DiscountSummary(
        val totalDiscount: Double,
        val discountedTransactionCount: Int
    )

    private val _paymentBreakdown = MutableStateFlow<List<PaymentBreakdown>>(emptyList())
    val paymentBreakdown: StateFlow<List<PaymentBreakdown>> = _paymentBreakdown.asStateFlow()

    private val _discountSummary = MutableStateFlow(DiscountSummary(0.0, 0))
    val discountSummary: StateFlow<DiscountSummary> = _discountSummary.asStateFlow()

    private val _hourlyTransactions = MutableStateFlow(List(24) { 0 })
    val hourlyTransactions: StateFlow<List<Int>> = _hourlyTransactions.asStateFlow()

    private val _topProducts = MutableStateFlow<List<ProductSales>>(emptyList())
    val topProducts: StateFlow<List<ProductSales>> = _topProducts.asStateFlow()
    
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    fun loadReport(startDate: Date, endDate: Date) {
        viewModelScope.launch {
            _isLoading.value = true
            _startDate.value = startDate
            _endDate.value = endDate
            
            // Load transactions
            val transactionResult = repository.getTransactionsByDateRange(startDate, endDate)
            if (transactionResult.isSuccess) {
                val transactions = transactionResult.getOrNull() ?: emptyList()
                _transactions.value = transactions
                _totalRevenue.value = transactions.sumOf { it.total }
                _totalProfit.value = transactions.sumOf { it.profit }
                _totalTransactions.value = transactions.size

                computeDerivedMetrics(transactions)
            }

            // Load previous period for comparison
            val periodDurationMs = (endDate.time - startDate.time).coerceAtLeast(0L)
            val prevEnd = Date(startDate.time - 1L)
            val prevStart = Date((prevEnd.time - periodDurationMs).coerceAtLeast(0L))
            val prevTransactionResult = repository.getTransactionsByDateRange(prevStart, prevEnd)
            if (prevTransactionResult.isSuccess) {
                val prevTransactions = prevTransactionResult.getOrNull() ?: emptyList()
                val prevRevenue = prevTransactions.sumOf { it.total }
                val prevProfit = prevTransactions.sumOf { it.profit }
                val prevCount = prevTransactions.size

                _previousRevenue.value = prevRevenue
                _previousProfit.value = prevProfit
                _previousTransactions.value = prevCount

                val currentRevenue = _totalRevenue.value
                val currentProfit = _totalProfit.value
                val currentCount = _totalTransactions.value

                _revenueChangePercent.value = percentChange(currentRevenue, prevRevenue)
                _profitChangePercent.value = percentChange(currentProfit, prevProfit)
                _transactionsChangePercent.value = percentChange(currentCount.toDouble(), prevCount.toDouble())

                val currentAvg = if (currentCount > 0) currentRevenue / currentCount else 0.0
                val prevAvg = if (prevCount > 0) prevRevenue / prevCount else 0.0
                _averageChangePercent.value = percentChange(currentAvg, prevAvg)
            } else {
                _previousRevenue.value = 0.0
                _previousProfit.value = 0.0
                _previousTransactions.value = 0
                _revenueChangePercent.value = 0.0
                _profitChangePercent.value = 0.0
                _transactionsChangePercent.value = 0.0
                _averageChangePercent.value = 0.0
            }
            
            // Load daily sales
            val startDateStr = dateFormat.format(startDate)
            val endDateStr = dateFormat.format(endDate)
            val dailySalesResult = repository.getDailySalesByDateRange(startDateStr, endDateStr)
            if (dailySalesResult.isSuccess) {
                _dailySales.value = dailySalesResult.getOrNull() ?: emptyList()
            }
            
            _isLoading.value = false
        }
    }

    private fun percentChange(current: Double, previous: Double): Double {
        if (previous <= 0.0) return 0.0
        return ((current - previous) / previous) * 100.0
    }

    private fun computeDerivedMetrics(transactions: List<Transaction>) {
        // Payment method breakdown
        val paymentMap = transactions
            .filter { it.status == TransactionStatus.COMPLETED }
            .groupBy { it.paymentMethod }
            .map { (method, list) ->
                PaymentBreakdown(
                    method = method,
                    totalAmount = list.sumOf { it.total },
                    transactionCount = list.size
                )
            }
            .sortedByDescending { it.totalAmount }
        _paymentBreakdown.value = paymentMap

        // Discounts
        val discounted = transactions.filter { (it.discount ?: 0.0) > 0.0 }
        _discountSummary.value = DiscountSummary(
            totalDiscount = transactions.sumOf { it.discount },
            discountedTransactionCount = discounted.size
        )

        // Hourly histogram
        val hourCounts = IntArray(24)
        transactions.forEach { trx ->
            val date = trx.createdAt
            if (date != null) {
                val cal = Calendar.getInstance().apply { time = date }
                val hour = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
                hourCounts[hour] += 1
            }
        }
        _hourlyTransactions.value = hourCounts.toList()

        // Top products
        val byProduct = transactions
            .flatMap { it.items }
            .groupBy { it.productId.ifBlank { it.productName } }
            .map { (productKey, items) ->
                val name = items.firstOrNull()?.productName.orEmpty()
                ProductSales(
                    productId = productKey,
                    productName = name,
                    quantitySold = items.sumOf { it.quantity },
                    revenue = items.sumOf { it.total },
                    profit = items.sumOf { it.profit }
                )
            }
            .sortedByDescending { it.revenue }
        _topProducts.value = byProduct.take(10)
    }
    
    fun loadTodayReport() {
        val today = Calendar.getInstance().time
        loadReport(getTodayStart(), today)
    }
    
    fun loadWeekReport() {
        val weekStart = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val weekEnd = (weekStart.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 6)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        loadReport(weekStart.time, weekEnd.time)
    }
    
    fun loadMonthReport() {
        val yearStart = Calendar.getInstance().apply {
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val yearEnd = (yearStart.clone() as Calendar).apply {
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 31)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        loadReport(yearStart.time, yearEnd.time)
    }
    
    private fun getTodayStart(): Date {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }
}

