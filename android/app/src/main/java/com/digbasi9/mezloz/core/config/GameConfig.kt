package com.digbasi9.mezloz.core.config

object GameConfig {
    const val LOADER_DURATION_MS = 8000L
    const val IDLE_BACKSTOP_MS = 90000L
    const val HOP_FLIGHT_MS = 900L
    const val FALL_MS = 700L
    const val LANDED_MS = 520L
    const val RESCUE_MS = 420L
    const val CYCLE_RESET_MS = 420L

    const val CYCLE_HOPS = 4
    const val SWEEP_STEPS = 8
    const val AUTO_LOCK_FRACTION = 0.55f

    const val VISIBLE_SPAN = 40.0
    const val CAMERA_ANCHOR = 0.22
    const val PLATFORM_HALF = 2.2
    const val CENTRE_BAND = 0.5
    const val PERFECT_MULTIPLIER = 1.25
    const val PERFECT_SPRING_BONUS = 1.15
    const val STAMPS_PER_FEATHER = 3

    const val MIN_SPEED = 9.0
    const val SPEED_RANGE = 9.0
    const val MIN_ANGLE = 25.0
    const val ANGLE_RANGE = 45.0
    const val GRAVITY = 9.8
    const val HEIGHT_COST = 9.0

    const val MIN_GAP = 7.8
    const val MAX_GAP = 31.6
    const val MIN_RAW_GAP = 9
    const val RAW_GAP_SPREAD = 21
    const val HEIGHT_SPREAD = 30
    const val GENERATION_ATTEMPTS = 20
    const val FALLBACK_GAP = 14.0
    const val FALLBACK_SAFE_INDEX = 2
}
