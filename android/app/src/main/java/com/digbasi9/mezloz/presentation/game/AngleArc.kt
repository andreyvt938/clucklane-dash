package com.digbasi9.mezloz.presentation.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.digbasi9.mezloz.core.config.GameConfig
import com.digbasi9.mezloz.core.theme.AccentTerracotta
import com.digbasi9.mezloz.core.theme.AccentTerracottaDark
import com.digbasi9.mezloz.core.theme.SurfaceWheat
import com.digbasi9.mezloz.core.theme.TextMuted
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AngleArc(
    value: Float,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val alpha = if (active) 1f else 0.45f
    val fraction = value.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        val pivot = Offset(size.width * 0.5f, size.height * 0.96f)
        val radius = size.height * 0.84f
        drawArc(
            color = SurfaceWheat.copy(alpha = alpha),
            startAngle = -155f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(pivot.x - radius, pivot.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = 7f, cap = StrokeCap.Round)
        )
        drawArc(
            color = TextMuted.copy(alpha = alpha * 0.5f),
            startAngle = -(GameConfig.MIN_ANGLE.toFloat() + GameConfig.ANGLE_RANGE.toFloat()),
            sweepAngle = GameConfig.ANGLE_RANGE.toFloat(),
            useCenter = false,
            topLeft = Offset(pivot.x - radius * 0.72f, pivot.y - radius * 0.72f),
            size = Size(radius * 1.44f, radius * 1.44f),
            style = Stroke(width = 3f, cap = StrokeCap.Round)
        )
        val degrees = GameConfig.MIN_ANGLE.toFloat() + fraction * GameConfig.ANGLE_RANGE.toFloat()
        val radians = -degrees * PI.toFloat() / 180f
        val tip = Offset(
            pivot.x + cos(radians) * radius,
            pivot.y + sin(radians) * radius
        )
        drawLine(
            color = AccentTerracotta.copy(alpha = alpha),
            start = pivot,
            end = tip,
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = AccentTerracottaDark.copy(alpha = alpha),
            radius = 7f,
            center = pivot
        )
    }
}
