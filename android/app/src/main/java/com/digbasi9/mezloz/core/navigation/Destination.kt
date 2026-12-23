package com.digbasi9.mezloz.core.navigation

import com.digbasi9.mezloz.domain.model.RunResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object Game : Screen
    data class GameOver(val result: RunResult) : Screen
    data object Rules : Screen
    data object Collection : Screen
    data object Settings : Screen
}
