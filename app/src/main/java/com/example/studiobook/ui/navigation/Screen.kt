package com.example.studiobook.ui.navigation

sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object Studios : Screen("studios")
    data object Bookings : Screen("bookings")
    data object Bands : Screen("bands")
    data object Receipts : Screen("receipts")
    data object Profile : Screen("profile")
}
