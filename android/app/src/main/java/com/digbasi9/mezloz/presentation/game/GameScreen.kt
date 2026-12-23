package com.digbasi9.mezloz.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digbasi9.mezloz.R
import com.digbasi9.mezloz.core.config.GameConfig
import com.digbasi9.mezloz.core.di.ServiceLocator
import com.digbasi9.mezloz.core.theme.AccentSage
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.StampGold
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.core.theme.TextPrimary
import com.digbasi9.mezloz.core.theme.TextSecondary
import com.digbasi9.mezloz.core.ui.PrimaryButton
import com.digbasi9.mezloz.core.ui.ScreenScaffold
import com.digbasi9.mezloz.core.ui.StatCard
import com.digbasi9.mezloz.domain.model.RunResult
import com.digbasi9.mezloz.presentation.dialog.PauseDialog

private val gameOverlay = Brush.verticalGradient(
    listOf(Color(0xCCFAF5EC), Color(0x99F2EAD8), Color(0xE6E8DDC4))
)

@Composable
fun GameRoute(
    onResult: (RunResult) -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        gameViewModel.onScreenShown()
        onDispose { gameViewModel.onScreenHidden() }
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.RunFinished -> onResult(event.result)
            }
        }
    }

    GameScreen(
        state = state,
        onPress = { power, angle -> gameViewModel.press(power, angle) },
        onSweepFinished = { stage, value -> gameViewModel.sweepFinished(stage, value) },
        onPause = { gameViewModel.pauseRun() },
        onResume = { gameViewModel.resumeRun() },
        onMenu = {
            gameViewModel.abandonRun()
            onMenu()
        }
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onPress: (Float, Float) -> Unit,
    onSweepFinished: (HopStage, Float) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    val powerAnim = remember { Animatable(0f) }
    val angleAnim = remember { Animatable(0f) }
    val flightAnim = remember { Animatable(0f) }
    val fallAnim = remember { Animatable(0f) }

    LaunchedEffect(state.stage, state.hopToken) {
        when (state.stage) {
            HopStage.POWER_SWEEP -> {
                powerAnim.snapTo(0f)
                powerAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = repeatable(
                        iterations = GameConfig.SWEEP_STEPS - 1,
                        animation = tween(state.sweepStepMs, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
                powerAnim.animateTo(
                    targetValue = GameConfig.AUTO_LOCK_FRACTION,
                    animationSpec = tween(state.sweepStepMs / 2, easing = LinearEasing)
                )
                onSweepFinished(HopStage.POWER_SWEEP, powerAnim.value)
            }

            HopStage.ANGLE_SWEEP -> {
                angleAnim.snapTo(0f)
                angleAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = repeatable(
                        iterations = GameConfig.SWEEP_STEPS - 1,
                        animation = tween(state.sweepStepMs, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
                angleAnim.animateTo(
                    targetValue = GameConfig.AUTO_LOCK_FRACTION,
                    animationSpec = tween(state.sweepStepMs / 2, easing = LinearEasing)
                )
                onSweepFinished(HopStage.ANGLE_SWEEP, angleAnim.value)
            }

            HopStage.FLYING -> {
                fallAnim.snapTo(0f)
                flightAnim.snapTo(0f)
                flightAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        GameConfig.HOP_FLIGHT_MS.toInt(),
                        easing = FastOutSlowInEasing
                    )
                )
            }

            HopStage.FALLING -> {
                fallAnim.snapTo(0f)
                fallAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(GameConfig.FALL_MS.toInt())
                )
            }

            HopStage.READY -> {
                flightAnim.snapTo(0f)
                fallAnim.snapTo(0f)
            }

            else -> Unit
        }
    }

    val powerDisplay = if (state.stage == HopStage.POWER_SWEEP) {
        powerAnim.value
    } else {
        state.powerFraction.toFloat()
    }
    val angleDisplay = if (state.stage == HopStage.ANGLE_SWEEP) {
        angleAnim.value
    } else {
        state.angleFraction.toFloat()
    }

    ScreenScaffold(overlay = gameOverlay) {
        GameHeader(state = state, onPause = onPause)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            LaneBoard(
                state = state,
                flight = flightAnim.value,
                fall = fallAnim.value,
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
            )
        }

        StatStrip(state = state)

        ControlsBlock(
            state = state,
            powerValue = powerDisplay,
            angleValue = angleDisplay,
            onPress = { onPress(powerAnim.value, angleAnim.value) }
        )
    }

    if (state.paused) {
        PauseDialog(onResume = onResume, onMenu = onMenu)
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Color(0x14000000))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPause,
            modifier = Modifier.size(48.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(
                    R.string.game_cycle,
                    state.cycleUsed,
                    GameConfig.CYCLE_HOPS
                ),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            CyclePips(
                used = state.cycleUsed,
                total = GameConfig.CYCLE_HOPS,
                safe = state.safeCycle,
                modifier = Modifier.padding(top = 5.dp)
            )
        }

        Text(
            text = state.score.toString(),
            style = MaterialTheme.typography.displaySmall,
            color = AccentTerracotta,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier
                .widthIn(min = 56.dp)
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0x22D8C9A8))
    )
}

@Composable
private fun StatStrip(state: GameUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            caption = stringResource(R.string.stat_power),
            value = pillValue(state.power, state.powerLocked),
            accent = AccentTerracotta,
            compact = true,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            caption = stringResource(R.string.stat_angle),
            value = pillValue(state.angle, state.angleLocked),
            accent = StampGold,
            compact = true,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            caption = stringResource(R.string.stat_stamps),
            value = pillValue(state.stamps, state.stamps > 0),
            accent = AccentSage,
            compact = true,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            caption = stringResource(R.string.stat_banked),
            value = pillValue(state.banked, state.banked > 0),
            accent = TextSecondary,
            compact = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun pillValue(value: Int, shown: Boolean): String =
    if (shown) value.toString() else stringResource(R.string.value_pending)

@Composable
private fun ControlsBlock(
    state: GameUiState,
    powerValue: Float,
    angleValue: Float,
    onPress: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .shadow(12.dp, shape, clip = false)
            .clip(shape)
            .background(Color(0xF0F2EAD8))
            .border(1.dp, SurfaceWheat, shape)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        PowerBar(
            value = powerValue,
            active = state.stage == HopStage.POWER_SWEEP || state.powerLocked
        )
        AngleArc(
            value = angleValue,
            active = state.stage == HopStage.ANGLE_SWEEP || state.angleLocked,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text = stringResource(R.string.game_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 8.dp)
        )
        PrimaryButton(
            text = stringResource(R.string.game_go),
            onClick = onPress,
            enabled = state.controlsEnabled,
            stage = stageDescription(state.stage),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun stageDescription(stage: HopStage): String = when (stage) {
    HopStage.READY, HopStage.POWER_SWEEP -> stringResource(R.string.state_power)
    HopStage.ANGLE_SWEEP -> stringResource(R.string.state_angle)
    HopStage.AIMED -> stringResource(R.string.state_launch)
    else -> stringResource(R.string.state_busy)
}
