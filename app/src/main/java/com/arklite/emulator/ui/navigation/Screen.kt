package com.arklite.emulator.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Library : Screen("library")
    object GameDetail : Screen("game/{gameId}") {
        fun createRoute(gameId: String) = "game/$gameId"
    }
    object Emulator : Screen("emulator/{gameId}") {
        fun createRoute(gameId: String) = "emulator/$gameId"
    }
    object Settings : Screen("settings")
    object About : Screen("about")
}
