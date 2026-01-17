package com.example.aplikasipos.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.aplikasipos.ui.screens.auth.LoginScreen
import com.example.aplikasipos.ui.screens.auth.SignUpScreen
import com.example.aplikasipos.ui.screens.customers.CustomersScreen
import com.example.aplikasipos.ui.screens.settings.SettingsScreen
import com.example.aplikasipos.ui.screens.settings.HelpFaqScreen
import com.example.aplikasipos.ui.screens.settings.PrivacyPolicyScreen
import com.example.aplikasipos.ui.screens.settings.StoreProfileScreen
import com.example.aplikasipos.ui.screens.settings.TransactionHistoryScreen
import com.example.aplikasipos.ui.screens.settings.BackupRestoreScreen
import com.example.aplikasipos.ui.screens.settings.UserProfileScreen
import com.example.aplikasipos.ui.screens.dashboard.DashboardScreen
import com.example.aplikasipos.ui.screens.dashboard.ReportsScreen
import com.example.aplikasipos.ui.screens.products.ProductsScreen
import com.example.aplikasipos.ui.screens.products.ProductFormScreen
import com.example.aplikasipos.ui.screens.sales.SalesScreen
import com.example.aplikasipos.ui.viewmodel.AuthState
import com.example.aplikasipos.ui.viewmodel.AuthViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    isDarkMode: Boolean = false,
    onThemeChanged: (Boolean) -> Unit = {},
    authViewModel: AuthViewModel = viewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    val startDestination = when (authState) {
        is AuthState.Success -> Screen.Dashboard.route
        else -> Screen.Login.route
    }

    val bottomNavItems = listOf(
        Triple(Screen.Dashboard, "Beranda", Icons.Default.Home),
        Triple(Screen.Sales, "Penjualan", Icons.Default.PointOfSale),
        Triple(Screen.Products, "Produk", Icons.Default.Inventory2),
        Triple(Screen.Reports, "Laporan", Icons.Default.Assessment),
        Triple(Screen.Settings, "Akun", Icons.Default.Person)
    )

    val showBottomBar = authState is AuthState.Success && bottomNavItems.any { (screen, _, _) ->
        screen.route == currentRoute
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { (screen, label, icon) ->
                        val selected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = androidx.compose.ui.Modifier.padding(paddingValues)) {
            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
        // Auth screens
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },
                authViewModel = authViewModel
            )
        }
        
        composable(Screen.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigateUp()
                },
                authViewModel = authViewModel
            )
        }
        
        // Main screens
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToSales = {
                    navController.navigate(Screen.Sales.route)
                },
                onLogout = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Sales.route) {
            SalesScreen(
                onBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Products.route) {
            ProductsScreen(
                onBack = { navController.navigateUp() },
                onAddProduct = {
                    navController.navigate(Screen.ProductForm.createRoute())
                },
                onEditProduct = { productId ->
                    navController.navigate(Screen.ProductForm.createRoute(productId))
                }
            )
        }
        
        composable(
            route = Screen.ProductForm.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.StringType }
            ),
            enterTransition = {
                if (initialState.destination.route == Screen.Products.route) {
                    slideInHorizontally(
                        animationSpec = tween(260),
                        initialOffsetX = { it }
                    ) + fadeIn(animationSpec = tween(260))
                } else {
                    null
                }
            },
            exitTransition = {
                if (targetState.destination.route == Screen.Products.route) {
                    slideOutHorizontally(
                        animationSpec = tween(220),
                        targetOffsetX = { it }
                    ) + fadeOut(animationSpec = tween(220))
                } else {
                    null
                }
            },
            popEnterTransition = {
                slideInHorizontally(
                    animationSpec = tween(220),
                    initialOffsetX = { -it / 3 }
                ) + fadeIn(animationSpec = tween(220))
            },
            popExitTransition = {
                slideOutHorizontally(
                    animationSpec = tween(260),
                    targetOffsetX = { it }
                ) + fadeOut(animationSpec = tween(260))
            }
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            ProductFormScreen(
                productId = if (productId == "new") null else productId,
                onBack = { navController.navigateUp() },
                onSuccess = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Reports.route) {
            ReportsScreen(
                onBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Customers.route) {
            CustomersScreen(
                onBack = { navController.navigateUp() }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.navigateUp() },
                isDarkMode = isDarkMode,
                onThemeChanged = onThemeChanged,
                onOpenUserProfile = { navController.navigate(Screen.UserProfile.route) },
                onOpenStoreProfile = { navController.navigate(Screen.StoreProfile.route) },
                onOpenTransactionHistory = { navController.navigate(Screen.TransactionHistory.route) },
                onOpenBackupRestore = { navController.navigate(Screen.BackupRestore.route) },
                onOpenHelpFaq = { navController.navigate(Screen.HelpFaq.route) },
                onOpenPrivacyPolicy = { navController.navigate(Screen.PrivacyPolicy.route) },
                onLogout = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.UserProfile.route) {
            UserProfileScreen(onBack = { navController.navigateUp() })
        }

        composable(Screen.StoreProfile.route) {
            StoreProfileScreen(onBack = { navController.navigateUp() })
        }

        composable(Screen.TransactionHistory.route) {
            TransactionHistoryScreen(onBack = { navController.navigateUp() })
        }

        composable(Screen.BackupRestore.route) {
            BackupRestoreScreen(onBack = { navController.navigateUp() })
        }

        composable(Screen.HelpFaq.route) {
            HelpFaqScreen(onBack = { navController.navigateUp() })
        }

        composable(Screen.PrivacyPolicy.route) {
            PrivacyPolicyScreen(onBack = { navController.navigateUp() })
        }
    }
        }
    }
}

