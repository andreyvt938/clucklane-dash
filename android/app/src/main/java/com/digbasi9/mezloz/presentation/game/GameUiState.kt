package com.digbasi9.mezloz.presentation.game

import com.digbasi9.mezloz.domain.model.LanePlatform

enum class HopStage {
    READY,
    POWER_SWEEP,
    ANGLE_SWEEP,
    AIMED,
    FLYING,
    LANDED,
    RESCUED,
    FALLING,
    CYCLE_RESET,
    FINISHED
}

data class GameUiState(
    val stage: HopStage = HopStage.READY,
    val platforms: List<LanePlatform> = emptyList(),
    val targetIndex: Int = 0,
    val originCentre: Double = 0.0,
    val originHeight: Double = 0.0,
    val landX: Double = 0.0,
    val landHeight: Double = 0.0,
    val aimLandX: Double = 0.0,
    val powerFraction: Double = 0.0,
    val angleFraction: Double = 0.0,
    val power: Int = 0,
    val angle: Int = 0,
    val powerLocked: Boolean = false,
    val angleLocked: Boolean = false,
    val score: Int = 0,
    val banked: Int = 0,
    val stamps: Int = 0,
    val hops: Int = 0,
    val cycleUsed: Int = 0,
    val safeCycle: Boolean = false,
    val feather: Boolean = false,
    val lastPoints: Int = 0,
    val lastPerfect: Boolean = false,
    val landedIndex: Int = -1,
    val aimGuide: Boolean = true,
    val sweepStepMs: Int = 300,
    val paused: Boolean = false,
    val laneRevision: Int = 0,
    val hopToken: Int = 0
) {
    val controlsEnabled: Boolean
        get() = !paused && (
            stage == HopStage.READY ||
                stage == HopStage.POWER_SWEEP ||
                stage == HopStage.ANGLE_SWEEP ||
                stage == HopStage.AIMED
            )
}
