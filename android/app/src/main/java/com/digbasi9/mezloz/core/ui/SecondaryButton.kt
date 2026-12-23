package com.digbasi9.mezloz.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.AccentTerracottaDark
import com.digbasi9.mezloz.core.theme.SurfaceOat
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.core.theme.TextMuted
import com.digbasi9.mezloz.core.theme.TextPrimary

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = tween(90),
        label = "secondaryScale"
    )

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        interactionSource = interactionSource,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) AccentTerracotta else SurfaceWheat
        ),
        contentPadding = PaddingValues(horizontal = 12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) AccentTerracotta.copy(alpha = 0.16f) else SurfaceOat,
            contentColor = if (selected) AccentTerracottaDark else TextPrimary,
            disabledContainerColor = SurfaceOat,
            disabledContentColor = TextMuted
        ),
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.6.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
