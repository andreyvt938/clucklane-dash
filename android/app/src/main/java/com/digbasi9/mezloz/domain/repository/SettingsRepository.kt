package com.digbasi9.mezloz.domain.repository

import com.digbasi9.mezloz.domain.model.AppSettings
import com.digbasi9.mezloz.domain.model.SweepSpeed

interface SettingsRepository {
    fun settings(): AppSettings
    fun setSweepSpeed(speed: SweepSpeed)
    fun setAimGuide(enabled: Boolean)
}
