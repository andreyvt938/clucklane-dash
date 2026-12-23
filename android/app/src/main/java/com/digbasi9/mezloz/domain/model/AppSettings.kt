package com.digbasi9.mezloz.domain.model

enum class SweepSpeed(val stepMs: Int) {
    SLOW(420),
    NORMAL(300),
    FAST(210)
}

data class AppSettings(
    val sweepSpeed: SweepSpeed,
    val aimGuide: Boolean
)
