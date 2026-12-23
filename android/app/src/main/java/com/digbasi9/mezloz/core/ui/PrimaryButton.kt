package com.digbasi9.mezloz.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.AccentTerracottaDark
import com.digbasi9.mezloz.core.theme.AccentTerracottaLight
import com.digbasi9.mezloz.core.theme.BackgroundBase
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.core.theme.TextMuted

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    stage: String? = null,
    height: Int = 64
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = tween(90),
        label = "primaryScale"
    )
    val shape = RoundedCornerShape(18.dp)
    val described = if (stage == null) {
        modifier
    } else {
        modifier.semantics { stateDescription = stage }
    }
    val fill = if (enabled) {
        Brush.horizontalGradient(
            listOf(AccentTerracottaLight, AccentTerracotta, AccentTerracottaDark)
        )
    } else {
        Brush.horizontalGradient(listOf(SurfaceWheat, SurfaceWheat))
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        elevation = null,
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = 16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = BackgroundBase,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = TextMuted
        ),
        modifier = described
            .fillMaxWidth()
            .height(height.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 12.dp else 0.dp,
                shape = shape,
                ambientColor = AccentTerracottaDark,
                spotColor = AccentTerracottaDark
            )
            .clip(shape)
            .background(fill)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            letterSpacing = 2.4.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
