package com.example.aplikasipos.ui.screens.dashboard

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplikasipos.ui.components.LoadingScreen
import com.example.aplikasipos.ui.components.formatCurrency
import com.example.aplikasipos.ui.components.formatNumber
import com.example.aplikasipos.ui.viewmodel.ProductState
import com.example.aplikasipos.ui.viewmodel.ProductViewModel
import com.example.aplikasipos.ui.viewmodel.ReportViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onBack: () -> Unit,
    reportViewModel: ReportViewModel = viewModel(),
    productViewModel: ProductViewModel = viewModel()
) {
    val transactions by reportViewModel.transactions.collectAsState()
    val dailySales by reportViewModel.dailySales.collectAsState()
    val totalRevenue by reportViewModel.totalRevenue.collectAsState()
    val totalProfit by reportViewModel.totalProfit.collectAsState()
    val totalTransactions by reportViewModel.totalTransactions.collectAsState()
    val isLoading by reportViewModel.isLoading.collectAsState()

    val paymentBreakdown by reportViewModel.paymentBreakdown.collectAsState()
    val topProducts by reportViewModel.topProducts.collectAsState()

    val reportStartDate by reportViewModel.startDate.collectAsState()
    val reportEndDate by reportViewModel.endDate.collectAsState()

    val revenueChangePercent by reportViewModel.revenueChangePercent.collectAsState()
    val transactionsChangePercent by reportViewModel.transactionsChangePercent.collectAsState()
    val averageChangePercent by reportViewModel.averageChangePercent.collectAsState()
    val profitChangePercent by reportViewModel.profitChangePercent.collectAsState()

    val productState by productViewModel.productState.collectAsState()

    val context = LocalContext.current

    var selectedPeriod by remember { mutableStateOf("today") }
    var showCustomRangeDialog by remember { mutableStateOf(false) }
    val rangePickerState = rememberDateRangePickerState()

    val shortDate = remember { SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID")) }
    val dailyParser = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val dayLabelFormat = remember { SimpleDateFormat("EEE", Locale.forLanguageTag("id-ID")) }
    val monthLabelFormat = remember { SimpleDateFormat("MMM", Locale.forLanguageTag("id-ID")) }
    val dailyKeyFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    LaunchedEffect(selectedPeriod) {
        when (selectedPeriod) {
            "today" -> reportViewModel.loadTodayReport()
            "week" -> reportViewModel.loadWeekReport()
            "month" -> reportViewModel.loadMonthReport()
            "custom" -> {
                val startMillis = rangePickerState.selectedStartDateMillis
                val endMillis = rangePickerState.selectedEndDateMillis
                if (startMillis != null && endMillis != null) {
                    reportViewModel.loadReport(Date(startMillis), Date(endMillis))
                }
            }
        }
    }

    val averageTransaction = remember(totalRevenue, totalTransactions) {
        if (totalTransactions > 0) totalRevenue / totalTransactions else 0.0
    }

    fun deltaText(percent: Double): String {
        val sign = if (percent >= 0) "+" else ""
        return sign + String.format(Locale.getDefault(), "%.1f", percent) + "% dari periode sebelumnya"
    }

    fun trendSubtitle(): String {
        return when (selectedPeriod) {
            "today" -> "Total penjualan hari ini"
            "week" -> "Total penjualan per hari (Sen–Min)"
            "month" -> "Total penjualan per bulan (Jan–Des)"
            else -> {
                if (reportStartDate != null && reportEndDate != null) {
                    "Tren penjualan ${shortDate.format(reportStartDate!!)} - ${shortDate.format(reportEndDate!!)}"
                } else {
                    "Tren penjualan"
                }
            }
        }
    }

    val productIdToCategory = remember(productState) {
        when (val state = productState) {
            is ProductState.Success -> state.products.associateBy({ it.id }, { it.category })
            else -> emptyMap()
        }
    }

    val topCategories = remember(transactions, productIdToCategory) {
        val categoryMap = linkedMapOf<String, Pair<Int, Double>>()
        transactions.flatMap { it.items }.forEach { item ->
            val category = productIdToCategory[item.productId].orEmpty().ifBlank { "Lainnya" }
            val current = categoryMap[category]
            val qty = (current?.first ?: 0) + item.quantity
            val rev = (current?.second ?: 0.0) + item.total
            categoryMap[category] = qty to rev
        }
        categoryMap
            .map { (cat, pair) -> Triple(cat, pair.first, pair.second) }
            .sortedByDescending { it.third }
            .take(10)
    }

    fun exportExcel() {
        val file = createCsvReportFile(
            context = context,
            reportTitle = "Laporan Penjualan",
            periodLabel = if (reportStartDate != null && reportEndDate != null)
                "${shortDate.format(reportStartDate!!)} - ${shortDate.format(reportEndDate!!)}" else "",
            totalRevenue = totalRevenue,
            totalTransactions = totalTransactions,
            averageTransaction = averageTransaction,
            totalProfit = totalProfit,
            productRows = topProducts.map { Triple(it.productName.ifBlank { it.productId }, it.quantitySold, it.revenue) },
            categoryRows = topCategories.map { Triple(it.first, it.second, it.third) },
            paymentRows = paymentBreakdown.map { Triple(it.method.name.replace("_", "/"), it.transactionCount, it.totalAmount) }
        )
        shareFile(context, file, "text/csv", "Export Excel")
    }

    fun exportPdf() {
        val file = createPdfReportFile(
            context = context,
            reportTitle = "Laporan Penjualan",
            periodLabel = if (reportStartDate != null && reportEndDate != null)
                "${shortDate.format(reportStartDate!!)} - ${shortDate.format(reportEndDate!!)}" else "",
            totalRevenue = totalRevenue,
            totalTransactions = totalTransactions,
            averageTransaction = averageTransaction,
            totalProfit = totalProfit,
            productRows = topProducts.map { Triple(it.productName.ifBlank { it.productId }, it.quantitySold, it.revenue) },
            categoryRows = topCategories.map { Triple(it.first, it.second, it.third) },
            paymentRows = paymentBreakdown.map { Triple(it.method.name.replace("_", "/"), it.transactionCount, it.totalAmount) }
        )
        shareFile(context, file, "application/pdf", "Export PDF")
    }

    if (showCustomRangeDialog) {
        AlertDialog(
            onDismissRequest = { showCustomRangeDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
            icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
            title = { Text("Pilih Rentang Tanggal") },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        // Give a bit more horizontal room so Fri/Sat aren't clipped
                        .padding(horizontal = 12.dp)
                        .widthIn(min = 360.dp, max = 560.dp)
                ) {
                    DateRangePicker(
                        state = rangePickerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        title = null,
                        headline = {
                            val startMillis = rangePickerState.selectedStartDateMillis
                            val endMillis = rangePickerState.selectedEndDateMillis

                            val startText = startMillis?.let { shortDate.format(Date(it)) } ?: "-"
                            val endText = endMillis?.let { shortDate.format(Date(it)) } ?: "-"

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    // Reserve space for the built-in edit/mode icon on the right
                                    .padding(start = 8.dp, end = 56.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Mulai",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = startText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Akhir",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = endText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        colors = DatePickerDefaults.colors(
                            // Make the in-between range highlight transparent (no green block)
                            dayInSelectionRangeContainerColor = Color.Transparent
                        ),
                        showModeToggle = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCustomRangeDialog = false
                        selectedPeriod = "custom"
                    },
                    enabled = rangePickerState.selectedStartDateMillis != null &&
                        rangePickerState.selectedEndDateMillis != null
                ) {
                    Text("Terapkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomRangeDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                LoadingScreen()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        val periodChipColors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                            selectedTrailingIconColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedPeriod == "today",
                                    onClick = { selectedPeriod = "today" },
                                    label = { Text("Hari ini") },
                                    colors = periodChipColors
                                )
                                FilterChip(
                                    selected = selectedPeriod == "week",
                                    onClick = { selectedPeriod = "week" },
                                    label = { Text("Mingguan") },
                                    colors = periodChipColors
                                )
                                FilterChip(
                                    selected = selectedPeriod == "month",
                                    onClick = { selectedPeriod = "month" },
                                    label = { Text("Bulanan") },
                                    colors = periodChipColors
                                )
                                FilterChip(
                                    selected = selectedPeriod == "custom",
                                    onClick = { showCustomRangeDialog = true },
                                    label = { Text("Custom") },
                                    colors = periodChipColors
                                )
                            }

                            if (selectedPeriod == "custom" && reportStartDate != null && reportEndDate != null) {
                                Text(
                                    text = "${shortDate.format(reportStartDate!!)} - ${shortDate.format(reportEndDate!!)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    item {
                        SummaryStatCard(
                            title = "Total Penjualan",
                            value = formatCurrency(totalRevenue),
                            delta = deltaText(revenueChangePercent),
                            isPositive = revenueChangePercent >= 0,
                            icon = Icons.Default.AttachMoney
                        )
                    }

                    item {
                        SummaryStatCard(
                            title = "Total Transaksi",
                            value = formatNumber(totalTransactions),
                            delta = deltaText(transactionsChangePercent),
                            isPositive = transactionsChangePercent >= 0,
                            icon = Icons.Default.ShoppingCart
                        )
                    }

                    item {
                        SummaryStatCard(
                            title = "Rata-rata Transaksi",
                            value = formatCurrency(averageTransaction),
                            delta = deltaText(averageChangePercent),
                            isPositive = averageChangePercent >= 0,
                            icon = Icons.AutoMirrored.Filled.TrendingUp
                        )
                    }

                    item {
                        SummaryStatCard(
                            title = "Total Keuntungan",
                            value = formatCurrency(totalProfit),
                            delta = deltaText(profitChangePercent),
                            isPositive = profitChangePercent >= 0,
                            icon = Icons.Default.CreditCard
                        )
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Grafik Penjualan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = trendSubtitle(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )

                                val chartData = remember(
                                    selectedPeriod,
                                    dailySales,
                                    totalRevenue,
                                    reportStartDate
                                ) {
                                    when (selectedPeriod) {
                                        "today" -> {
                                            val label = dayLabelFormat.format(Date())
                                            ChartData(values = listOf(totalRevenue.toFloat()), labels = listOf(label))
                                        }

                                        "week" -> {
                                            val start = reportStartDate ?: Date()
                                            val cal = Calendar.getInstance().apply {
                                                time = start
                                                set(Calendar.HOUR_OF_DAY, 0)
                                                set(Calendar.MINUTE, 0)
                                                set(Calendar.SECOND, 0)
                                                set(Calendar.MILLISECOND, 0)
                                            }
                                            val salesByDate = dailySales.associateBy({ it.date }, { it.totalRevenue.toFloat() })
                                            val values = mutableListOf<Float>()
                                            val labels = mutableListOf<String>()
                                            repeat(7) {
                                                val day = cal.time
                                                val key = dailyKeyFormat.format(day)
                                                values.add(salesByDate[key] ?: 0f)
                                                labels.add(dayLabelFormat.format(day))
                                                cal.add(Calendar.DAY_OF_YEAR, 1)
                                            }
                                            ChartData(values = values, labels = labels)
                                        }

                                        "month" -> {
                                            val monthTotals = FloatArray(12)
                                            dailySales.forEach { ds ->
                                                val parsed = runCatching { dailyParser.parse(ds.date) }.getOrNull() ?: return@forEach
                                                val cal = Calendar.getInstance().apply { time = parsed }
                                                val month = cal.get(Calendar.MONTH).coerceIn(0, 11)
                                                monthTotals[month] += ds.totalRevenue.toFloat()
                                            }

                                            val labels = (0..11).map { m ->
                                                val cal = Calendar.getInstance().apply {
                                                    set(Calendar.MONTH, m)
                                                    set(Calendar.DAY_OF_MONTH, 1)
                                                }
                                                monthLabelFormat.format(cal.time)
                                            }
                                            ChartData(values = monthTotals.toList(), labels = labels)
                                        }

                                        else -> {
                                            val sorted = dailySales.sortedBy { ds ->
                                                runCatching { dailyParser.parse(ds.date)?.time ?: Long.MAX_VALUE }.getOrDefault(Long.MAX_VALUE)
                                            }
                                            val values = sorted.map { it.totalRevenue.toFloat() }
                                            val labels = sorted.map { ds ->
                                                val parsed = runCatching { dailyParser.parse(ds.date) }.getOrNull()
                                                if (parsed != null) dayLabelFormat.format(parsed) else ds.date
                                            }
                                            ChartData(values = values, labels = labels)
                                        }
                                    }
                                }

                                SalesBarChart(
                                    values = chartData.values,
                                    labels = chartData.labels,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                )
                            }
                        }
                    }

                    item {
                        ReportTableCard(
                            title = "Penjualan per Produk",
                            headerLabels = listOf("NAMA", "QTY", "TOTAL"),
                            rows = topProducts.map {
                                TableRowData(
                                    name = it.productName.ifBlank { it.productId },
                                    qty = it.quantitySold,
                                    total = it.revenue
                                )
                            }
                        )
                    }

                    item {
                        ReportTableCard(
                            title = "Metode Pembayaran",
                            headerLabels = listOf("NAMA", "QTY", "TOTAL"),
                            rows = paymentBreakdown.map {
                                TableRowData(
                                    name = it.method.name.replace("_", "/"),
                                    qty = it.transactionCount,
                                    total = it.totalAmount
                                )
                            }
                        )
                    }

                    item {
                        ReportTableCard(
                            title = "Penjualan per Kategori",
                            headerLabels = listOf("NAMA", "QTY", "TOTAL"),
                            rows = topCategories.map {
                                TableRowData(
                                    name = it.first,
                                    qty = it.second,
                                    total = it.third
                                )
                            }
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { exportPdf() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Export PDF")
                            }

                            Button(
                                onClick = { exportExcel() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Export Excel")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SalesBarChart(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val labelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    val valueColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    val density = LocalDensity.current

    fun formatCompactCurrency(value: Float): String {
        val v = value.coerceAtLeast(0f)
        return when {
            v >= 1_000_000_000f -> String.format(Locale.getDefault(), "%.1fM", v / 1_000_000_000f)
            v >= 1_000_000f -> String.format(Locale.getDefault(), "%.1fjt", v / 1_000_000f)
            v >= 1_000f -> String.format(Locale.getDefault(), "%.0frb", v / 1_000f)
            else -> String.format(Locale.getDefault(), "%.0f", v)
        }
    }

    val valueTextSize: TextUnit = 10.sp
    val labelTextSize: TextUnit = 10.sp

    val count = values.size.coerceAtMost(labels.size)
    val scrollState = rememberScrollState()
    val enableScroll = count > 7
    val chartWidth = if (enableScroll) (count * 44).dp else 0.dp

    Box(
        modifier = modifier.then(if (enableScroll) Modifier.horizontalScroll(scrollState) else Modifier)
    ) {
        Canvas(
            modifier = if (enableScroll) {
                Modifier.width(chartWidth).fillMaxHeight()
            } else {
                Modifier.fillMaxSize()
            }
        ) {
            if (count <= 0) return@Canvas

            val max = (values.take(count).maxOrNull() ?: 0f).coerceAtLeast(0f)
            val range = max.takeIf { it > 0f } ?: 1f

            // Reserve vertical space so value labels above bars don't collide with the bars.
            val bottomY = size.height * 0.9f
            val topPaddingPx = 14.dp.toPx()
            val valueGapPx = 8.dp.toPx()

            val steps = 4
            repeat(steps + 1) { i ->
                val y = size.height * i / steps
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val barSlot = size.width / count
            val barWidth = (barSlot * 0.6f).coerceAtLeast(6.dp.toPx())
            val valuePaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
                color = android.graphics.Color.argb(
                    (valueColor.alpha * 255).toInt(),
                    (valueColor.red * 255).toInt(),
                    (valueColor.green * 255).toInt(),
                    (valueColor.blue * 255).toInt()
                )
                textSize = with(density) { valueTextSize.toPx() }
            }
            val labelPaint = Paint().apply {
                isAntiAlias = true
                typeface = Typeface.DEFAULT
                textAlign = Paint.Align.CENTER
                color = android.graphics.Color.argb(
                    (labelColor.alpha * 255).toInt(),
                    (labelColor.red * 255).toInt(),
                    (labelColor.green * 255).toInt(),
                    (labelColor.blue * 255).toInt()
                )
                textSize = with(density) { labelTextSize.toPx() }
            }

            val valueTextHeight = (valuePaint.fontMetrics.descent - valuePaint.fontMetrics.ascent)
            val maxBarHeight = (bottomY - topPaddingPx - valueTextHeight - valueGapPx).coerceAtLeast(1f)

            for (i in 0 until count) {
                val v = values[i].coerceAtLeast(0f)
                val h = (v / range) * maxBarHeight
                val left = (barSlot * i) + (barSlot - barWidth) / 2f
                val top = bottomY - h
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(barWidth, h),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )

                val cx = left + barWidth / 2f
                drawContext.canvas.nativeCanvas.drawText(
                    formatCompactCurrency(v),
                    cx,
                    (top - valueGapPx).coerceAtLeast(valueTextHeight),
                    valuePaint
                )

                drawContext.canvas.nativeCanvas.drawText(
                    labels[i],
                    cx,
                    size.height - 2.dp.toPx(),
                    labelPaint
                )
            }
        }
    }
}

private data class ChartData(
    val values: List<Float>,
    val labels: List<String>
)

private data class TableRowData(
    val name: String,
    val qty: Int,
    val total: Double
)

@Composable
private fun ReportTableCard(
    title: String,
    headerLabels: List<String>,
    rows: List<TableRowData>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(headerLabels.getOrNull(0).orEmpty(), modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall)
                Text(headerLabels.getOrNull(1).orEmpty(), modifier = Modifier.widthIn(min = 44.dp), style = MaterialTheme.typography.labelSmall)
                Text(headerLabels.getOrNull(2).orEmpty(), modifier = Modifier.widthIn(min = 90.dp), style = MaterialTheme.typography.labelSmall)
            }

            HorizontalDivider()

            if (rows.isEmpty()) {
                Text(
                    text = "Belum ada data",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            } else {
                rows.take(10).forEachIndexed { index, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(row.name, modifier = Modifier.weight(1f))
                        Text(row.qty.toString(), modifier = Modifier.widthIn(min = 44.dp))
                        Text(
                            text = formatCurrency(row.total),
                            modifier = Modifier.widthIn(min = 90.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (index != rows.take(10).lastIndex) {
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    value: String,
    delta: String,
    isPositive: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val deltaColor = if (isPositive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.bodyMedium)
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(delta, style = MaterialTheme.typography.bodySmall, color = deltaColor)
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ) {
                Box(
                    modifier = Modifier.size(44.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

private fun createCsvReportFile(
    context: Context,
    reportTitle: String,
    periodLabel: String,
    totalRevenue: Double,
    totalTransactions: Int,
    averageTransaction: Double,
    totalProfit: Double,
    productRows: List<Triple<String, Int, Double>>,
    categoryRows: List<Triple<String, Int, Double>>,
    paymentRows: List<Triple<String, Int, Double>>
): File {
    val timestamp = System.currentTimeMillis()
    val file = File(context.cacheDir, "report_$timestamp.csv")
    val header = "section,name,qty,total"
    val lines = buildList {
        add("meta,$reportTitle,,")
        if (periodLabel.isNotBlank()) add("meta,periode,,$periodLabel")
        add("summary,total_penjualan,,${totalRevenue}")
        add("summary,total_transaksi,${totalTransactions},")
        add("summary,rata_rata_transaksi,,${averageTransaction}")
        add("summary,total_keuntungan,,${totalProfit}")

        productRows.forEach { (name, qty, total) -> add("produk,$name,$qty,$total") }
        categoryRows.forEach { (name, qty, total) -> add("kategori,$name,$qty,$total") }
        paymentRows.forEach { (name, qty, total) -> add("pembayaran,$name,$qty,$total") }
    }
    file.writeText(header + "\n" + lines.joinToString("\n"))
    return file
}

private fun createPdfReportFile(
    context: Context,
    reportTitle: String,
    periodLabel: String,
    totalRevenue: Double,
    totalTransactions: Int,
    averageTransaction: Double,
    totalProfit: Double,
    productRows: List<Triple<String, Int, Double>>,
    categoryRows: List<Triple<String, Int, Double>>,
    paymentRows: List<Triple<String, Int, Double>>
): File {
    val timestamp = System.currentTimeMillis()
    val file = File(context.cacheDir, "report_$timestamp.pdf")

    val doc = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = doc.startPage(pageInfo)
    val canvas = page.canvas

    val titlePaint = Paint().apply {
        isAntiAlias = true
        textSize = 18f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val labelPaint = Paint().apply {
        isAntiAlias = true
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    val boldPaint = Paint().apply {
        isAntiAlias = true
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    var y = 48f
    val x = 40f
    canvas.drawText(reportTitle, x, y, titlePaint)
    y += 18f
    if (periodLabel.isNotBlank()) {
        canvas.drawText("Periode: $periodLabel", x, y, labelPaint)
        y += 18f
    }
    y += 8f

    fun line(label: String, value: String) {
        canvas.drawText(label, x, y, labelPaint)
        canvas.drawText(value, x + 240f, y, boldPaint)
        y += 16f
    }

    line("Total Penjualan", formatCurrency(totalRevenue))
    line("Total Transaksi", totalTransactions.toString())
    line("Rata-rata Transaksi", formatCurrency(averageTransaction))
    line("Total Keuntungan", formatCurrency(totalProfit))
    y += 12f

    fun section(title: String, rows: List<Triple<String, Int, Double>>) {
        canvas.drawText(title, x, y, boldPaint)
        y += 16f
        rows.take(10).forEach { (name, qty, total) ->
            if (y > 800f) return
            val safeName = if (name.length > 24) name.take(24) + "…" else name
            canvas.drawText(safeName, x, y, labelPaint)
            canvas.drawText(qty.toString(), x + 260f, y, labelPaint)
            canvas.drawText(formatCurrency(total), x + 320f, y, labelPaint)
            y += 14f
        }
        y += 10f
    }

    section("Penjualan per Produk", productRows)
    section("Metode Pembayaran", paymentRows)
    section("Penjualan per Kategori", categoryRows)

    doc.finishPage(page)
    FileOutputStream(file).use { out -> doc.writeTo(out) }
    doc.close()
    return file
}

private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, chooserTitle))
}

