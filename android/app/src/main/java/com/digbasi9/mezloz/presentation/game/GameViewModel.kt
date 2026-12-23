package com.digbasi9.mezloz.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.digbasi9.mezloz.core.config.GameConfig
import com.digbasi9.mezloz.domain.model.HopOutcome
import com.digbasi9.mezloz.domain.model.HopResult
import com.digbasi9.mezloz.domain.model.LanePlatform
import com.digbasi9.mezloz.domain.model.PlatformKind
import com.digbasi9.mezloz.domain.model.RunOutcome
import com.digbasi9.mezloz.domain.model.RunResult
import com.digbasi9.mezloz.domain.model.StampType
import com.digbasi9.mezloz.domain.repository.SettingsRepository
import com.digbasi9.mezloz.domain.usecase.AwardStampUseCase
import com.digbasi9.mezloz.domain.usecase.GenerateLaneUseCase
import com.digbasi9.mezloz.domain.usecase.ResolveHopUseCase
import com.digbasi9.mezloz.domain.usecase.SaveRunResultUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface GameEvent {
    data class RunFinished(val result: RunResult) : GameEvent
}

class GameViewModel(
    private val generateLane: GenerateLaneUseCase,
    private val resolveHop: ResolveHopUseCase,
    private val awardStamp: AwardStampUseCase,
    private val saveRunResult: SaveRunResultUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)
    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private var collectedStamps: Map<StampType, Int> = emptyMap()
    private var runIndex = 0
    private var cycleIndex = 0
    private var springBonus = false
    private var runActive = false
    private var idleJob: Job? = null
    private var stageJob: Job? = null

    fun onScreenShown() {
        if (runActive) {
            armIdleBackstop()
        } else {
            beginRun()
        }
    }

    fun onScreenHidden() {
        idleJob?.cancel()
        stageJob?.cancel()
        if (runActive) {
            _state.update { current ->
                current.copy(
                    stage = HopStage.READY,
                    powerLocked = false,
                    angleLocked = false,
                    paused = false,
                    hopToken = current.hopToken + 1
                )
            }
        }
    }

    fun press(powerValue: Float, angleValue: Float) {
        val current = _state.value
        if (!runActive || current.paused) {
            return
        }
        armIdleBackstop()
        when (current.stage) {
            HopStage.READY -> _state.update { latest ->
                latest.copy(
                    stage = HopStage.POWER_SWEEP,
                    powerLocked = false,
                    angleLocked = false,
                    power = 0,
                    angle = 0,
                    hopToken = latest.hopToken + 1
                )
            }

            HopStage.POWER_SWEEP -> lockPower(powerValue)
            HopStage.ANGLE_SWEEP -> lockAngle(angleValue)
            HopStage.AIMED -> launchHop()
            else -> Unit
        }
    }

    fun sweepFinished(stage: HopStage, value: Float) {
        if (!runActive || _state.value.stage != stage) {
            return
        }
        when (stage) {
            HopStage.POWER_SWEEP -> lockPower(value)
            HopStage.ANGLE_SWEEP -> lockAngle(value)
            else -> Unit
        }
    }

    fun pauseRun() {
        idleJob?.cancel()
        _state.update { current -> current.copy(paused = true) }
    }

    fun resumeRun() {
        _state.update { current -> current.copy(paused = false) }
        armIdleBackstop()
    }

    fun abandonRun() {
        runActive = false
        idleJob?.cancel()
        stageJob?.cancel()
        _state.update { current -> current.copy(paused = false, stage = HopStage.FINISHED) }
    }

    private fun beginRun() {
        runIndex += 1
        cycleIndex = 0
        collectedStamps = emptyMap()
        springBonus = false
        runActive = true
        val settings = settingsRepository.settings()
        val lane = generateLane(runIndex, cycleIndex, 0.0, 0.0)
        _state.value = GameUiState(
            stage = HopStage.READY,
            platforms = lane.platforms,
            targetIndex = 0,
            originCentre = 0.0,
            originHeight = 0.0,
            aimGuide = settings.aimGuide,
            sweepStepMs = settings.sweepSpeed.stepMs,
            laneRevision = 1,
            hopToken = 1
        )
        armIdleBackstop()
    }

    private fun lockPower(value: Float) {
        val fraction = value.coerceIn(0f, 1f)
        _state.update { current ->
            current.copy(
                stage = HopStage.ANGLE_SWEEP,
                powerFraction = fraction.toDouble(),
                power = (fraction * 100f).roundToInt(),
                powerLocked = true,
                hopToken = current.hopToken + 1
            )
        }
    }

    private fun lockAngle(value: Float) {
        val fraction = value.coerceIn(0f, 1f).toDouble()
        val current = _state.value
        val target = current.platforms.getOrNull(current.targetIndex)
        val predicted = resolveHop.landing(
            power = current.powerFraction,
            angleFraction = fraction,
            springBonus = springBonus,
            originCentre = current.originCentre,
            originHeight = current.originHeight,
            targetHeight = target?.height ?: current.originHeight
        )
        _state.update { latest ->
            latest.copy(
                stage = HopStage.AIMED,
                angleFraction = fraction,
                angle = (GameConfig.MIN_ANGLE + fraction * GameConfig.ANGLE_RANGE).roundToInt(),
                angleLocked = true,
                aimLandX = predicted,
                hopToken = latest.hopToken + 1
            )
        }
    }

    private fun launchHop() {
        val current = _state.value
        val target = current.platforms.getOrNull(current.targetIndex) ?: return
        val result = resolveHop(
            power = current.powerFraction,
            angleFraction = current.angleFraction,
            springBonus = springBonus,
            originCentre = current.originCentre,
            originHeight = current.originHeight,
            target = target
        )
        springBonus = false
        _state.update { latest ->
            latest.copy(
                stage = HopStage.FLYING,
                landX = result.landX,
                landHeight = target.height,
                hopToken = latest.hopToken + 1
            )
        }
        stageJob?.cancel()
        stageJob = viewModelScope.launch {
            delay(GameConfig.HOP_FLIGHT_MS)
            applyHop(result, target)
        }
    }

    private fun applyHop(result: HopResult, target: LanePlatform) {
        when (result.outcome) {
            HopOutcome.PERFECT, HopOutcome.LANDED -> settleLanding(result, target)
            HopOutcome.MISSED -> if (_state.value.feather) {
                rescueHop(target)
            } else {
                dropOffLane()
            }
        }
    }

    private fun settleLanding(result: HopResult, target: LanePlatform) {
        val current = _state.value
        var stamps = current.stamps
        var feather = current.feather
        var banked = current.banked
        var cycleUsed = current.cycleUsed + 1
        var safeLanding = false
        val score = current.score + result.points

        if (target.kind == PlatformKind.STAMP) {
            val type = target.stamp
            if (type != null) {
                collectedStamps = awardStamp(collectedStamps, type)
                stamps += 1
                if (stamps % GameConfig.STAMPS_PER_FEATHER == 0) {
                    feather = true
                }
            }
        }
        if (target.kind == PlatformKind.SAFE) {
            banked = score
            cycleUsed = 0
            safeLanding = true
        }
        springBonus = result.outcome == HopOutcome.PERFECT

        _state.update { latest ->
            latest.copy(
                stage = HopStage.LANDED,
                score = score,
                banked = banked,
                stamps = stamps,
                feather = feather,
                hops = latest.hops + 1,
                cycleUsed = cycleUsed,
                safeCycle = safeLanding,
                lastPoints = result.points,
                lastPerfect = result.outcome == HopOutcome.PERFECT,
                landedIndex = target.index,
                originCentre = target.centre,
                originHeight = target.height,
                powerLocked = false,
                angleLocked = false,
                hopToken = latest.hopToken + 1
            )
        }

        stageJob?.cancel()
        stageJob = viewModelScope.launch {
            delay(GameConfig.LANDED_MS)
            advance(safeLanding, cycleUsed)
        }
    }

    private fun rescueHop(target: LanePlatform) {
        val cycleUsed = _state.value.cycleUsed + 1
        _state.update { latest ->
            latest.copy(
                stage = HopStage.RESCUED,
                feather = false,
                hops = latest.hops + 1,
                cycleUsed = cycleUsed,
                lastPoints = 0,
                lastPerfect = false,
                landedIndex = target.index,
                originCentre = target.centre,
                originHeight = target.height,
                powerLocked = false,
                angleLocked = false,
                hopToken = latest.hopToken + 1
            )
        }
        stageJob?.cancel()
        stageJob = viewModelScope.launch {
            delay(GameConfig.RESCUE_MS)
            advance(false, cycleUsed)
        }
    }

    private fun dropOffLane() {
        _state.update { latest ->
            latest.copy(
                stage = HopStage.FALLING,
                hops = latest.hops + 1,
                hopToken = latest.hopToken + 1
            )
        }
        stageJob?.cancel()
        stageJob = viewModelScope.launch {
            delay(GameConfig.FALL_MS)
            finishRun(RunOutcome.OFF_LANE)
        }
    }

    private fun advance(safeLanding: Boolean, cycleUsed: Int) {
        val current = _state.value
        val exhausted = current.targetIndex >= current.platforms.lastIndex
        if (safeLanding || cycleUsed >= GameConfig.CYCLE_HOPS || exhausted) {
            reshuffle(!safeLanding && cycleUsed >= GameConfig.CYCLE_HOPS)
        } else {
            _state.update { latest ->
                latest.copy(
                    stage = HopStage.READY,
                    targetIndex = latest.targetIndex + 1,
                    hopToken = latest.hopToken + 1
                )
            }
        }
    }

    private fun reshuffle(loseUnbanked: Boolean) {
        cycleIndex += 1
        val current = _state.value
        val lane = generateLane(runIndex, cycleIndex, current.originCentre, current.originHeight)
        val score = if (loseUnbanked) current.banked else current.score
        _state.update { latest ->
            latest.copy(
                stage = HopStage.CYCLE_RESET,
                platforms = lane.platforms,
                targetIndex = 0,
                score = score,
                cycleUsed = 0,
                safeCycle = false,
                landedIndex = -1,
                powerLocked = false,
                angleLocked = false,
                laneRevision = latest.laneRevision + 1,
                hopToken = latest.hopToken + 1
            )
        }
        stageJob?.cancel()
        stageJob = viewModelScope.launch {
            delay(GameConfig.CYCLE_RESET_MS)
            _state.update { latest ->
                latest.copy(stage = HopStage.READY, hopToken = latest.hopToken + 1)
            }
        }
    }

    private fun armIdleBackstop() {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(GameConfig.IDLE_BACKSTOP_MS)
            finishRun(RunOutcome.FADED)
        }
    }

    private fun finishRun(outcome: RunOutcome) {
        if (!runActive) {
            return
        }
        runActive = false
        idleJob?.cancel()
        val current = _state.value
        val headline = if (
            outcome == RunOutcome.OFF_LANE &&
            current.banked > 0 &&
            current.banked >= current.score
        ) {
            RunOutcome.BANKED
        } else {
            outcome
        }
        val newBest = saveRunResult(current.score, collectedStamps)
        _state.update { latest ->
            latest.copy(stage = HopStage.FINISHED, hopToken = latest.hopToken + 1)
        }
        viewModelScope.launch {
            eventChannel.send(
                GameEvent.RunFinished(
                    RunResult(
                        outcome = headline,
                        score = current.score,
                        hops = current.hops,
                        stamps = current.stamps,
                        banked = current.banked,
                        newBest = newBest
                    )
                )
            )
        }
    }
}
