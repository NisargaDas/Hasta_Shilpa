package com.example.hasta_shilpa.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Marketplace : Screen("marketplace")
    object AddProduct : Screen("add_product")
    object EditProduct : Screen("edit_product/{productId}") {
        fun createRoute(productId: String) = "edit_product/$productId"
    }
    object AIDesignGenerator : Screen("ai_design")
    object Materials : Screen("materials")
    object Profile : Screen("profile")
    object Blueprint : Screen("blueprint")
}
