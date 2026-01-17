package com.example.aplikasipos.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Dashboard : Screen("dashboard")
    object Sales : Screen("sales")
    object Products : Screen("products")
    object ProductForm : Screen("product_form/{productId}") {
        fun createRoute(productId: String = "") = if (productId.isEmpty()) "product_form/new" else "product_form/$productId"
    }
    object Customers : Screen("customers")
    object BarcodeScanner : Screen("barcode_scanner")
    object Reports : Screen("reports")
    object Settings : Screen("settings")
    object UserProfile : Screen("user_profile")
    object StoreProfile : Screen("store_profile")
    object TransactionHistory : Screen("transaction_history")
    object BackupRestore : Screen("backup_restore")
    object HelpFaq : Screen("help_faq")
    object PrivacyPolicy : Screen("privacy_policy")
}

