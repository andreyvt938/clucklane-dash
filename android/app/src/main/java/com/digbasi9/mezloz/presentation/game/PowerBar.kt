package com.digbasi9.mezloz.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.digbasi9.mezloz.core.theme.AccentSage
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.StampGold
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.core.theme.TextPrimary

@Composable
fun PowerBar(
    value: Float,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(7.dp)
    val fraction = value.coerceIn(0f, 1f)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .graphicsLayer { alpha = if (active) 1f else 0.45f }
            .clip(shape)
            .background(SurfaceWheat)
            .border(1.dp, SurfaceWheat, shape)
    ) {
        val trackWidth = maxWidth
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(trackWidth * fraction)
                .background(
                    Brush.horizontalGradient(
                        listOf(AccentSage, StampGold, AccentTerracotta)
                    )
                )
        )
        Box(
            modifier = Modifier
                .offset(x = (trackWidth - 3.dp) * fraction)
                .width(3.dp)
                .fillMaxHeight()
                .background(TextPrimary)
        )
    }
}
