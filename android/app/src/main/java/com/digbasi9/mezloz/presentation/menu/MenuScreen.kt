package com.digbasi9.mezloz.presentation.menu

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.shadow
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
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.core.theme.TextMuted
import com.digbasi9.mezloz.core.theme.TextPrimary
import com.digbasi9.mezloz.core.theme.TextSecondary
import com.digbasi9.mezloz.core.ui.PrimaryButton
import com.digbasi9.mezloz.core.ui.ScreenScaffold
import com.digbasi9.mezloz.core.ui.SecondaryButton
import com.digbasi9.mezloz.core.ui.StatCard

private val menuOverlay = Brush.verticalGradient(
    0.0f to Color(0x1AFAF5EC),
    0.46f to Color(0x66F2EAD8),
    0.58f to Color(0xF2FAF5EC),
    1.0f to Color(0xFFFAF5EC)
)

private val heroWash = Brush.linearGradient(
    listOf(Color(0x33D97B4D), Color(0x11C9A227), Color(0x00FFFFFF))
)

@Composable
fun MenuRoute(
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onCollection: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        menuViewModel.refresh()
        onDispose { }
    }

    MenuScreen(
        state = state,
        onPlay = onPlay,
        onRules = onRules,
        onCollection = onCollection,
        onSettings = onSettings
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onCollection: () -> Unit,
    onSettings: () -> Unit
) {
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enter.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }

    ScreenScaffold(overlay = menuOverlay) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(heroWash)
            )
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = stringResource(R.string.cd_badge),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 18.dp)
                    .size(72.dp)
            )
            Image(
                painter = painterResource(R.drawable.icon_home),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 18.dp, top = 14.dp)
                    .size(34.dp)
            )
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_runner),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 26.dp, bottom = 10.dp)
                    .size(132.dp)
            )
            Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = stringResource(R.string.cd_plank),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 22.dp, bottom = 6.dp)
                    .size(86.dp)
            )
        }

        MenuSheet(
            state = state,
            progress = enter.value,
            onPlay = onPlay,
            onRules = onRules,
            onCollection = onCollection,
            onSettings = onSettings
        )
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    progress: Float,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onCollection: () -> Unit,
    onSettings: () -> Unit
) {
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val visibleStats = listOf(state.bestLane, state.stamps, state.totalRuns).count { it > 0 }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = progress
                translationY = (1f - progress) * 70f
            }
            .shadow(14.dp, sheetShape, clip = false)
            .clip(sheetShape)
            .background(Color(0xF5F2EAD8))
            .border(1.dp, SurfaceWheat, sheetShape)
            .padding(horizontal = 24.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_title),
            style = MaterialTheme.typography.displayLarge,
            fontSize = 40.sp,
            color = TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        Text(
            text = stringResource(R.string.menu_tagline),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        if (visibleStats >= 2) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.bestLane > 0) {
                    StatCard(
                        caption = stringResource(R.string.stat_best_lane),
                        value = state.bestLane.toString(),
                        accent = AccentTerracotta,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (state.stamps > 0) {
                    StatCard(
                        caption = stringResource(R.string.stat_stamps),
                        value = state.stamps.toString(),
                        accent = StampGold,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (state.totalRuns > 0) {
                    StatCard(
                        caption = stringResource(R.string.stat_runs),
                        value = state.totalRuns.toString(),
                        accent = AccentSage,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.menu_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 20.dp, bottom = 10.dp)
        )

        PrimaryButton(
            text = stringResource(R.string.play),
            onClick = onPlay,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.rules),
                onClick = onRules,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = stringResource(R.string.collection),
                onClick = onCollection,
                modifier = Modifier.weight(1f)
            )
        }

        TextButton(
            onClick = onSettings,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                letterSpacing = 1.4.sp
            )
        }

        Text(
            text = stringResource(R.string.menu_disclaimer),
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
