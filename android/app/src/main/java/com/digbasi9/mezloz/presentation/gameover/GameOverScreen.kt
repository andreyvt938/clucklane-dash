package com.digbasi9.mezloz.presentation.gameover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digbasi9.mezloz.R
import com.digbasi9.mezloz.core.di.ServiceLocator
import com.digbasi9.mezloz.core.theme.AccentSage
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.StampGold
import com.digbasi9.mezloz.core.theme.TextPrimary
import com.digbasi9.mezloz.core.theme.TextSecondary
import com.digbasi9.mezloz.core.ui.EmptyState
import com.digbasi9.mezloz.core.ui.GlassCard
import com.digbasi9.mezloz.core.ui.PrimaryButton
import com.digbasi9.mezloz.core.ui.ScreenScaffold
import com.digbasi9.mezloz.core.ui.SecondaryButton
import com.digbasi9.mezloz.core.ui.StatCard
import com.digbasi9.mezloz.domain.model.RunOutcome
import com.digbasi9.mezloz.domain.model.RunResult

private val fallOverlay = Brush.verticalGradient(
    listOf(Color(0xD9C2543A), Color(0xE6D97B4D), Color(0xF2FAF5EC))
)

private val bankedOverlay = Brush.verticalGradient(
    listOf(Color(0xD97FA46B), Color(0xE6A8C494), Color(0xF2FAF5EC))
)

@Composable
fun GameOverRoute(
    result: RunResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(result) {
        gameOverViewModel.refresh()
        onDispose { }
    }

    GameOverScreen(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu,
        onCollection = onCollection
    )
}

@Composable
fun GameOverScreen(
    result: RunResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit,
    onCollection: () -> Unit
) {
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(result) {
        if (result.newBest) {
            pulse.animateTo(
                targetValue = 1.12f,
                animationSpec = repeatable(
                    iterations = 2,
                    animation = tween(180),
                    repeatMode = RepeatMode.Reverse
                )
            )
            pulse.snapTo(1f)
        }
    }

    val overlay = if (result.outcome == RunOutcome.BANKED) bankedOverlay else fallOverlay
    val cards = listOf(
        StatEntry(stringResource(R.string.stat_score), result.score, AccentTerracotta),
        StatEntry(stringResource(R.string.stat_hops), result.hops, TextSecondary),
        StatEntry(stringResource(R.string.stat_stamps), result.stamps, StampGold),
        StatEntry(stringResource(R.string.stat_best_lane), state.bestLane, AccentSage)
    ).filter { entry -> entry.value > 0 }

    ScreenScaffold(overlay = overlay) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                shape = RoundedCornerShape(26.dp),
                containerColor = Color(0xFAFAF5EC),
                elevation = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = headline(result.outcome),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 14.dp)
                    )

                    if (result.newBest && result.score > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .graphicsLayer {
                                    scaleX = pulse.value
                                    scaleY = pulse.value
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .background(AccentSage)
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.result_new_best),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFAF5EC)
                            )
                        }
                    }

                    if (cards.size >= 2) {
                        StatGrid(
                            cards = cards,
                            modifier = Modifier.padding(top = 18.dp)
                        )
                    } else {
                        EmptyState(message = stringResource(R.string.result_empty))
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            )
            TextButton(
                onClick = onCollection,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.collection),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    letterSpacing = 1.4.sp
                )
            }
        }
    }
}

private data class StatEntry(
    val caption: String,
    val value: Int,
    val accent: Color
)

@Composable
private fun StatGrid(
    cards: List<StatEntry>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        cards.chunked(2).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { entry ->
                    StatCard(
                        caption = entry.caption,
                        value = entry.value.toString(),
                        accent = entry.accent,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun headline(outcome: RunOutcome): String = when (outcome) {
    RunOutcome.OFF_LANE -> stringResource(R.string.result_off_lane)
    RunOutcome.BANKED -> stringResource(R.string.result_banked)
    RunOutcome.FADED -> stringResource(R.string.result_faded)
}
