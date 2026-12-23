package com.digbasi9.mezloz.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.digbasi9.mezloz.domain.repository.ProgressRepository
import com.digbasi9.mezloz.domain.repository.SettingsRepository
import com.digbasi9.mezloz.domain.usecase.AwardStampUseCase
import com.digbasi9.mezloz.domain.usecase.GenerateLaneUseCase
import com.digbasi9.mezloz.domain.usecase.ResolveHopUseCase
import com.digbasi9.mezloz.domain.usecase.SaveRunResultUseCase
import com.digbasi9.mezloz.presentation.app.AppViewModel
import com.digbasi9.mezloz.presentation.collection.CollectionViewModel
import com.digbasi9.mezloz.presentation.game.GameViewModel
import com.digbasi9.mezloz.presentation.gameover.GameOverViewModel
import com.digbasi9.mezloz.presentation.menu.MenuViewModel
import com.digbasi9.mezloz.presentation.settings.SettingsViewModel
import com.digbasi9.mezloz.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progressRepository)

            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                generateLane = GenerateLaneUseCase(),
                resolveHop = ResolveHopUseCase(),
                awardStamp = AwardStampUseCase(),
                saveRunResult = SaveRunResultUseCase(progressRepository),
                settingsRepository = settingsRepository
            )

            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progressRepository)

            modelClass.isAssignableFrom(CollectionViewModel::class.java) ->
                CollectionViewModel(progressRepository)

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(settingsRepository, progressRepository)

            else -> AppViewModel()
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
