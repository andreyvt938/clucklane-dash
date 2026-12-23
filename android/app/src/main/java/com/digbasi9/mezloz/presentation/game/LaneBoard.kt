package com.digbasi9.mezloz.presentation.game

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.digbasi9.mezloz.R
import com.digbasi9.mezloz.core.config.GameConfig
import com.digbasi9.mezloz.core.theme.AccentSage
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.BackgroundBase
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.domain.model.PlatformKind
import kotlin.math.PI
import kotlin.math.sin

private const val LANE_BASE = 0.66f
private const val LANE_RISE = 0.42f

@Composable
fun LaneBoard(
    state: GameUiState,
    flight: Float,
    fall: Float,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .shadow(8.dp, shape, clip = false)
            .clip(shape)
            .background(Color(0xCCE8DDC4))
            .border(2.dp, SurfaceWheat, shape)
            .padding(10.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val innerW = maxWidth
            val innerH = maxHeight
            val unit = innerW / GameConfig.VISIBLE_SPAN.toFloat()

            val runnerCentre = when (state.stage) {
                HopStage.FLYING -> state.originCentre +
                    (state.landX - state.originCentre) * flight.toDouble()

                HopStage.FALLING -> state.landX
                else -> state.originCentre
            }
            val camera = runnerCentre - GameConfig.VISIBLE_SPAN * GameConfig.CAMERA_ANCHOR

            Canvas(modifier = Modifier.fillMaxSize()) {
                val rows = 4
                for (row in 0 until rows) {
                    val y = size.height * (row + 1f) / (rows + 1f)
                    drawLine(
                        color = Color(0x102E2318),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.6f
                    )
                }
            }

            if (state.aimGuide && state.stage == HopStage.AIMED) {
                AimGuide(
                    state = state,
                    camera = camera,
                    unit = unit,
                    innerH = innerH
                )
            }

            if (state.landedIndex < 0) {
                Image(
                    painter = painterResource(R.drawable.sprite_2),
                    contentDescription = stringResource(R.string.cd_plank),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .offset(
                            x = unit * (state.originCentre - camera).toFloat() - plankWidth(unit) / 2,
                            y = laneY(state.originHeight, innerH) - plankHeight(unit) / 2
                        )
                        .size(width = plankWidth(unit), height = plankHeight(unit))
                )
            }

            state.platforms.forEach { platform ->
                key(state.laneRevision, platform.index) {
                    val landed = state.stage == HopStage.LANDED &&
                        platform.index == state.landedIndex
                    val squash by animateFloatAsState(
                        targetValue = if (landed) 0.72f else 1f,
                        animationSpec = spring(
                            dampingRatio = 0.4f,
                            stiffness = 520f
                        ),
                        label = "plankSquash"
                    )
                    val x = unit * (platform.centre - camera).toFloat()
                    val y = laneY(platform.height, innerH)
                    val plankW = plankWidth(unit)
                    val plankH = plankHeight(unit)

                    if (x > -plankW && x < innerW + plankW) {
                        if (platform.kind == PlatformKind.SAFE) {
                            Box(
                                modifier = Modifier
                                    .offset(x = x - plankW / 2 - 4.dp, y = y - plankH / 2 - 4.dp)
                                    .size(width = plankW + 8.dp, height = plankH + 8.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(2.dp, AccentSage, RoundedCornerShape(10.dp))
                            )
                        }
                        Image(
                            painter = painterResource(R.drawable.sprite_2),
                            contentDescription = plankDescription(platform.kind),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .offset(x = x - plankW / 2, y = y - plankH / 2)
                                .size(width = plankW, height = plankH)
                                .graphicsLayer { scaleY = squash }
                        )
                        if (platform.kind == PlatformKind.STAMP) {
                            Image(
                                painter = painterResource(R.drawable.sprite_3),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .offset(x = x - 11.dp, y = y - plankH / 2 - 26.dp)
                                    .size(22.dp)
                            )
                        }
                        if (platform.kind == PlatformKind.SAFE) {
                            Image(
                                painter = painterResource(R.drawable.sprite_4),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .offset(x = x - 14.dp, y = y - plankH / 2 - 32.dp)
                                    .size(28.dp)
                            )
                        }
                    }
                }
            }

            val runnerX = unit * (runnerCentre - camera).toFloat()
            val baseY = laneY(state.originHeight, innerH)
            val targetY = laneY(state.landHeight, innerH)
            val arc = innerH * (0.12f + 0.26f * state.angleFraction.toFloat())
            val runnerY = when (state.stage) {
                HopStage.FLYING -> baseY + (targetY - baseY) * flight -
                    arc * sin(PI.toFloat() * flight)

                HopStage.FALLING -> targetY + innerH * 0.85f * fall
                else -> baseY
            }
            val runnerAlpha = if (state.stage == HopStage.FALLING) 1f - 0.8f * fall else 1f

            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_runner),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = runnerX - 22.dp, y = runnerY - 44.dp)
                    .size(44.dp)
                    .graphicsLayer { alpha = runnerAlpha }
            )

            if (state.feather) {
                Image(
                    painter = painterResource(R.drawable.sprite_5),
                    contentDescription = stringResource(R.string.cd_feather),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(26.dp)
                )
            }

            val chipVisible = state.stage == HopStage.LANDED && state.lastPoints > 0
            val chipProgress by animateFloatAsState(
                targetValue = if (chipVisible) 1f else 0f,
                animationSpec = tween(500),
                label = "scoreChip"
            )
            if (chipProgress > 0.02f) {
                Text(
                    text = stringResource(R.string.score_chip, state.lastPoints),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.lastPerfect) AccentSage else AccentTerracotta,
                    modifier = Modifier
                        .offset(
                            x = runnerX - 14.dp,
                            y = baseY - 56.dp - 26.dp * chipProgress
                        )
                        .graphicsLayer { alpha = 1f - chipProgress * 0.4f }
                )
            }

            val dustProgress by animateFloatAsState(
                targetValue = if (state.stage == HopStage.LANDED) 1f else 0f,
                animationSpec = tween(420),
                label = "dust"
            )
            if (dustProgress > 0.02f && dustProgress < 0.98f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val originX = runnerX.toPx()
                    val originY = baseY.toPx()
                    for (index in 0 until 8) {
                        val angle = (index / 8f) * 2f * PI.toFloat()
                        val spread = 10f + 34f * dustProgress
                        drawCircle(
                            color = BackgroundBase.copy(alpha = (1f - dustProgress) * 0.55f),
                            radius = 3.5f,
                            center = Offset(
                                originX + sin(angle) * spread,
                                originY - 4f - sin(angle + 1.1f) * spread * 0.4f
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AimGuide(
    state: GameUiState,
    camera: Double,
    unit: Dp,
    innerH: Dp
) {
    val startX = unit * (state.originCentre - camera).toFloat()
    val endX = unit * (state.aimLandX - camera).toFloat()
    val startY = laneY(state.originHeight, innerH)
    val endY = laneY(state.landHeightForAim(), innerH)
    val arc = innerH * (0.12f + 0.26f * state.angleFraction.toFloat())
    Canvas(modifier = Modifier.fillMaxSize()) {
        for (index in 1 until 12) {
            val t = index / 12f
            val x = startX + (endX - startX) * t
            val y = startY + (endY - startY) * t - arc * sin(PI.toFloat() * t)
            drawCircle(
                color = AccentTerracotta.copy(alpha = 0.45f),
                radius = 3.4f,
                center = Offset(x.toPx(), y.toPx())
            )
        }
    }
}

private fun GameUiState.landHeightForAim(): Double =
    platforms.getOrNull(targetIndex)?.height ?: originHeight

private fun laneY(height: Double, innerH: Dp): Dp =
    innerH * (LANE_BASE - LANE_RISE * height.toFloat())

private fun plankWidth(unit: Dp): Dp =
    (unit * 4.4f).coerceIn(32.dp, 84.dp)

private fun plankHeight(unit: Dp): Dp = plankWidth(unit) * 0.46f

@Composable
private fun plankDescription(kind: PlatformKind): String = when (kind) {
    PlatformKind.STAMP -> stringResource(R.string.cd_stamp_plank)
    PlatformKind.SAFE -> stringResource(R.string.cd_safe_plank)
    PlatformKind.PLAIN -> stringResource(R.string.cd_plank)
}
