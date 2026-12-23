package com.digbasi9.mezloz.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digbasi9.mezloz.core.di.ServiceLocator
import com.digbasi9.mezloz.core.navigation.Screen
import com.digbasi9.mezloz.presentation.collection.CollectionPanel
import com.digbasi9.mezloz.presentation.game.GameRoute
import com.digbasi9.mezloz.presentation.gameover.GameOverRoute
import com.digbasi9.mezloz.presentation.menu.MenuRoute
import com.digbasi9.mezloz.presentation.rules.RulesPanel
import com.digbasi9.mezloz.presentation.settings.SettingsPanel
import com.digbasi9.mezloz.presentation.splash.SplashRoute

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            val host = context as? Activity
            host?.finish()
        }
    }

    AnimatedContent(
        targetState = screen,
        label = "appRoot",
        transitionSpec = {
            val enter = fadeIn(animationSpec = tween(320)) +
                slideInVertically(animationSpec = tween(360)) { full -> full / 12 }
            enter togetherWith fadeOut(animationSpec = tween(260))
        }
    ) { current ->
        when (current) {
            is Screen.Splash -> SplashRoute(
                onFinished = { appViewModel.openMenu() }
            )

            is Screen.Menu -> MenuRoute(
                onPlay = { appViewModel.openGame() },
                onRules = { appViewModel.navigate(Screen.Rules) },
                onCollection = { appViewModel.navigate(Screen.Collection) },
                onSettings = { appViewModel.navigate(Screen.Settings) }
            )

            is Screen.Game -> GameRoute(
                onResult = { result -> appViewModel.showResult(Screen.GameOver(result)) },
                onMenu = { appViewModel.openMenu() }
            )

            is Screen.GameOver -> GameOverRoute(
                result = current.result,
                onPlayAgain = { appViewModel.openGame() },
                onMenu = { appViewModel.openMenu() },
                onCollection = { appViewModel.navigate(Screen.Collection) }
            )

            is Screen.Rules -> RulesPanel(
                onMenu = { appViewModel.openMenu() }
            )

            is Screen.Collection -> CollectionPanel(
                onMenu = { appViewModel.openMenu() }
            )

            is Screen.Settings -> SettingsPanel(
                onMenu = { appViewModel.openMenu() }
            )
        }
    }
}
