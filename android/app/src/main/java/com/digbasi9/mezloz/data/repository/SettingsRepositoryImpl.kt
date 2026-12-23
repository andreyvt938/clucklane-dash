package com.digbasi9.mezloz.data.repository

import com.digbasi9.mezloz.data.local.ClucklanePreferences
import com.digbasi9.mezloz.domain.model.AppSettings
import com.digbasi9.mezloz.domain.model.SweepSpeed
import com.digbasi9.mezloz.domain.repository.SettingsRepository

class SettingsRepositoryImpl(private val preferences: ClucklanePreferences) : SettingsRepository {

    override fun settings(): AppSettings = AppSettings(
        sweepSpeed = readSpeed(),
        aimGuide = preferences.readBoolean(ClucklanePreferences.KEY_AIM_GUIDE, true)
    )

    override fun setSweepSpeed(speed: SweepSpeed) {
        preferences.writeString(ClucklanePreferences.KEY_SWEEP_SPEED, speed.name)
    }

    override fun setAimGuide(enabled: Boolean) {
        preferences.writeBoolean(ClucklanePreferences.KEY_AIM_GUIDE, enabled)
    }

    private fun readSpeed(): SweepSpeed {
        val stored = preferences.readString(
            ClucklanePreferences.KEY_SWEEP_SPEED,
            SweepSpeed.NORMAL.name
        )
        return SweepSpeed.values().firstOrNull { speed -> speed.name == stored }
            ?: SweepSpeed.NORMAL
    }
}
