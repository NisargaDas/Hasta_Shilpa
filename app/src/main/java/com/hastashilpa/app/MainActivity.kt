package com.hastashilpa.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hasta_shilpa.navigation.Screen
import com.example.hasta_shilpa.ui.AuthViewModel
import com.example.hasta_shilpa.ui.DesignViewModel
import com.example.hasta_shilpa.ui.MarketplaceViewModel
import com.example.hasta_shilpa.ui.screens.*
import com.example.hasta_shilpa.model.UiState
import com.hastashilpa.app.ui.theme.Hasta_ShilpaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Hasta_ShilpaTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val context = LocalContext.current
    
    val authViewModel: AuthViewModel = viewModel()
    val marketplaceViewModel: MarketplaceViewModel = viewModel()
    val designViewModel: DesignViewModel = viewModel()
    
    val isUserLoggedIn by authViewModel.isUserLoggedIn.collectAsState()
    val operationStatus by marketplaceViewModel.operationStatus.collectAsState()

    LaunchedEffect(operationStatus) {
        if (operationStatus is UiState.Error) {
            Toast.makeText(context, (operationStatus as UiState.Error).message, Toast.LENGTH_SHORT).show()
            marketplaceViewModel.resetOperationStatus()
        } else if (operationStatus is UiState.Success) {
            Toast.makeText(context, "Operation successful!", Toast.LENGTH_SHORT).show()
            marketplaceViewModel.resetOperationStatus()
        }
    }

    val bottomBarScreens = listOf(
        Screen.Home,
        Screen.AIDesignGenerator,
        Screen.Marketplace,
        Screen.Materials,
        Screen.Profile
    )

    val showBottomBar = currentDestination?.route?.let { route ->
        bottomBarScreens.any { it.route == route }
    } ?: false

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color(0xFFF5F5DC),
                    tonalElevation = 0.dp
                ) {
                    bottomBarScreens.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = when (screen) {
                                        Screen.Home -> Icons.Default.Home
                                        Screen.AIDesignGenerator -> Icons.Default.AutoAwesome
                                        Screen.Marketplace -> Icons.Default.Storefront
                                        Screen.Materials -> Icons.Default.Inventory
                                        Screen.Profile -> Icons.Default.Person
                                        else -> Icons.Default.Home
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = { 
                                val label = when(screen) {
                                    Screen.Home -> "Home"
                                    Screen.AIDesignGenerator -> "Design"
                                    Screen.Marketplace -> "Market"
                                    Screen.Materials -> "Inventory"
                                    Screen.Profile -> "Profile"
                                    else -> "Menu"
                                }
                                Text(label) 
                            },
                            selected = selected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF3E2723),
                                selectedTextColor = Color(0xFF3E2723),
                                unselectedIconColor = Color(0xFF7D6B68),
                                unselectedTextColor = Color(0xFF7D6B68),
                                indicatorColor = Color(0xFFC9A227)
                            ),
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(onNext = {
                    val nextRoute = if (isUserLoggedIn) Screen.Home.route else Screen.Login.route
                    navController.navigate(nextRoute) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }
            
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        marketplaceViewModel.fetchProducts()
                        marketplaceViewModel.fetchMaterials()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
            
            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        marketplaceViewModel.fetchProducts()
                        marketplaceViewModel.fetchMaterials()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route)
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    authViewModel = authViewModel,
                    marketplaceViewModel = marketplaceViewModel,
                    onNavigateToMaterials = { navController.navigate(Screen.Materials.route) },
                    onNavigateToAI = { navController.navigate(Screen.AIDesignGenerator.route) },
                    onNavigateToMarketplace = { navController.navigate(Screen.Marketplace.route) },
                    onNavigateToAddProduct = { navController.navigate(Screen.AddProduct.route) }
                )
            }
            
            composable(Screen.Marketplace.route) { 
                MarketplaceScreen(
                    viewModel = marketplaceViewModel,
                    onNavigateToAddProduct = {
                        navController.navigate(Screen.AddProduct.route)
                    },
                    onNavigateToEditProduct = { productId ->
                        navController.navigate(Screen.EditProduct.createRoute(productId))
                    }
                ) 
            }
            
            composable(Screen.AddProduct.route) {
                AddProductScreen(
                    viewModel = marketplaceViewModel,
                    onProductAdded = { navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditProduct.route,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId") ?: ""
                EditProductScreen(
                    productId = productId,
                    viewModel = marketplaceViewModel,
                    onProductUpdated = { navController.popBackStack() },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.AIDesignGenerator.route) { 
                DesignScreen(viewModel = designViewModel) 
            }
            
            composable(Screen.Materials.route) {
                MaterialScreen(
                    viewModel = marketplaceViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.Profile.route) { 
                ProfileScreen(
                    viewModel = authViewModel,
                    marketplaceViewModel = marketplaceViewModel,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                ) 
            }
        }
    }
}
