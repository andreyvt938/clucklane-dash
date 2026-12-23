package com.digbasi9.mezloz.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.digbasi9.mezloz.data.local.ClucklanePreferences
import com.digbasi9.mezloz.data.repository.ProgressRepositoryImpl
import com.digbasi9.mezloz.data.repository.SettingsRepositoryImpl
import com.digbasi9.mezloz.domain.repository.ProgressRepository
import com.digbasi9.mezloz.domain.repository.SettingsRepository

object ServiceLocator {

    private var progress: ProgressRepository? = null
    private var settings: SettingsRepository? = null
    private var cachedFactory: ViewModelProvider.Factory? = null

    fun init(context: Context) {
        if (progress != null && settings != null) {
            return
        }
        val preferences = ClucklanePreferences(context.applicationContext)
        progress = ProgressRepositoryImpl(preferences)
        settings = SettingsRepositoryImpl(preferences)
        cachedFactory = null
    }

    val factory: ViewModelProvider.Factory
        get() {
            val existing = cachedFactory
            if (existing != null) {
                return existing
            }
            val created = AppViewModelFactory(
                progressRepository = checkNotNull(progress),
                settingsRepository = checkNotNull(settings)
            )
            cachedFactory = created
            return created
        }
}
