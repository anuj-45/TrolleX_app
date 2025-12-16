package com.anuj.myapplication.ui.navigation

/**
 * Navigation destinations for the app
 */
sealed class Screen(val route: String) {
    object Shopping : Screen("shopping")
    object Payment : Screen("payment")
    object Security : Screen("security")
    object Scanner : Screen("scanner")
}
