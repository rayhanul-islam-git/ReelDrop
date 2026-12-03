package com.reeldrop.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun DynamicReelDropLogo(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    isActive: Boolean = false
) {
    val transition = rememberInfiniteTransition(label = "reeldrop_logo")

    val pulseScale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = if (isActive) 1.12f else 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isActive) 900 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val shimmerOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f

        // Outer dynamic energy ring
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4F46E5).copy(alpha = 0.25f),
                    Color(0xFF0EA5E9).copy(alpha = 0.15f)
                )
            ),
            radius = (w * 0.46f) * pulseScale,
            center = Offset(cx, cy),
            style = Stroke(width = w * 0.045f)
        )

        // Rounded gradient badge
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF4F46E5),
                    Color(0xFF2563EB),
                    Color(0xFF0EA5E9)
                ),
                start = Offset(w * shimmerOffset * 0.3f, 0f),
                end = Offset(w, h)
            ),
            radius = w * 0.41f,
            center = Offset(cx, cy)
        )

        // Inner white droplet silhouette
        val dropPath = Path().apply {
            moveTo(cx, h * 0.22f)
            cubicTo(cx, h * 0.22f, w * 0.29f, h * 0.45f, w * 0.29f, h * 0.58f)
            cubicTo(w * 0.29f, h * 0.70f, w * 0.385f, h * 0.78f, cx, h * 0.78f)
            cubicTo(w * 0.615f, h * 0.78f, w * 0.71f, h * 0.70f, w * 0.71f, h * 0.58f)
            cubicTo(w * 0.71f, h * 0.45f, cx, h * 0.22f, cx, h * 0.22f)
            close()
        }
        drawPath(path = dropPath, color = Color.White)

        // Inner Electric Indigo play triangle
        val playPath = Path().apply {
            moveTo(w * 0.44f, h * 0.48f)
            lineTo(w * 0.61f, h * 0.575f)
            lineTo(w * 0.44f, h * 0.67f)
            close()
        }
        drawPath(path = playPath, color = Color(0xFF4F46E5))
    }
}
