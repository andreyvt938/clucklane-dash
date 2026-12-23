package com.digbasi9.mezloz.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.digbasi9.mezloz.R
import com.digbasi9.mezloz.core.di.ServiceLocator
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.BackgroundBase
import com.digbasi9.mezloz.core.ui.ScreenScaffold
import kotlin.math.PI
import kotlin.math.sin

private val splashOverlay = Brush.verticalGradient(
    0.0f to Color(0xE63B2A1C),
    0.52f to Color(0xF28A4E2E),
    1.0f to Color(0xF52E2318)
)

@Composable
fun SplashRoute(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    SplashScreen(finished = finished, onFinished = onFinished)
}

@Composable
fun SplashScreen(
    finished: Boolean,
    onFinished: () -> Unit
) {
    LaunchedEffect(finished) {
        if (finished) {
            onFinished()
        }
    }

    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(620))
    }

    val transition = rememberInfiniteTransition(label = "splashDecor")
    val driftOne by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "driftOne"
    )
    val driftTwo by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
        label = "driftTwo"
    )
    val driftThree by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(13000, easing = LinearEasing), RepeatMode.Restart),
        label = "driftThree"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "breathe"
    )

    ScreenScaffold(overlay = splashOverlay) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            val stageWidth = maxWidth
            val stageHeight = maxHeight

            Canvas(modifier = Modifier.fillMaxSize()) {
                val columns = 4
                val rows = 2
                for (row in 0 until rows) {
                    for (column in 0 until columns) {
                        val x = size.width * (column + 0.5f) / columns
                        val y = size.height * (row + 0.3f) / rows
                        val wobble = sin((row * columns + column).toFloat()) * 10f
                        drawCircle(
                            color = BackgroundBase.copy(alpha = breathe * 0.7f),
                            radius = 3.5f + (column % 3) * 1.6f,
                            center = Offset(x + wobble, y)
                        )
                    }
                }
            }

            DriftingFeather(
                progress = driftOne,
                startX = stageWidth * 0.08f,
                stageHeight = stageHeight,
                featherSize = 26.dp,
                modifier = Modifier.align(Alignment.TopStart)
            )
            DriftingFeather(
                progress = driftTwo,
                startX = stageWidth * 0.54f,
                stageHeight = stageHeight,
                featherSize = 20.dp,
                modifier = Modifier.align(Alignment.TopStart)
            )
            DriftingFeather(
                progress = driftThree,
                startX = stageWidth * 0.80f,
                stageHeight = stageHeight,
                featherSize = 32.dp,
                modifier = Modifier.align(Alignment.TopStart)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = reveal.value
                        scaleX = 0.88f + 0.12f * reveal.value
                        scaleY = 0.88f + 0.12f * reveal.value
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .shadow(18.dp, RoundedCornerShape(26.dp), clip = false)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0x1FFAF5EC))
                        .border(1.dp, Color(0x33E8DDC4), RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .align(Alignment.TopCenter)
                            .background(Color(0x44FFFFFF))
                    )
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = stringResource(R.string.cd_badge),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(148.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(Color(0x8A1A120C), Offset(0f, 3f), 8f)
                    ),
                    color = BackgroundBase,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 26.dp)
                )

                Text(
                    text = stringResource(R.string.splash_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD8C9A8),
                    letterSpacing = 2.2.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 10.dp)
                )

                LinearProgressIndicator(
                    color = AccentTerracotta,
                    trackColor = Color(0xFF4A3626),
                    modifier = Modifier
                        .padding(top = 30.dp)
                        .width(180.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                )

                Text(
                    text = stringResource(R.string.splash_loading),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9A876B),
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun DriftingFeather(
    progress: Float,
    startX: Dp,
    stageHeight: Dp,
    featherSize: Dp,
    modifier: Modifier = Modifier
) {
    val sway = sin(progress * 2f * PI.toFloat()) * 8f
    Image(
        painter = painterResource(R.drawable.sprite_5),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(featherSize)
            .offset(
                x = startX + 22.dp * progress,
                y = (stageHeight + featherSize) * progress - featherSize
            )
            .graphicsLayer {
                rotationZ = sway
                alpha = 0.55f
            }
    )
}
