package com.ahmed.arabity.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Speedometer-style circular gauge.
 * A 270° arc (like a rev counter): the amber arc fills with the fuel
 * fraction, ticks ring the dial, and the big number in the middle is the
 * estimated remaining range in km. Animates smoothly when values change.
 */
@Composable
fun FuelGauge(
    fraction: Float?, // 0..1 of the tank, null = unknown
    rangeKm: Double?,
    fuelLeftLiters: Double?,
    tankLiters: Double,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val target = (fraction ?: 0f).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 900),
        label = "gauge",
    )
    val animatedRange by animateFloatAsState(
        targetValue = (rangeKm ?: 0.0).toFloat(),
        animationSpec = tween(durationMillis = 900),
        label = "range",
    )

    Box(
        modifier = modifier.size(272.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(272.dp)) {
            val stroke = 20.dp.toPx()
            val radius = size.minDimension / 2f - stroke
            val center = Offset(size.width / 2f, size.height / 2f)
            val startAngle = 135f
            val sweep = 270f

            // Dial background arc.
            drawArc(
                color = palette.border.copy(alpha = 0.55f),
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            // Amber progress arc.
            if (animatedFraction > 0.005f) {
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.orange, palette.amber, palette.amberLight),
                        start = Offset(center.x - radius, center.y + radius),
                        end = Offset(center.x + radius, center.y - radius),
                    ),
                    startAngle = startAngle,
                    sweepAngle = sweep * animatedFraction,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            // Tick marks around the dial.
            val tickRadiusOuter = radius + stroke / 2f + 10.dp.toPx()
            val tickRadiusInner = radius + stroke / 2f + 2.dp.toPx()
            for (i in 0..27) {
                val angleDeg = startAngle + sweep * i / 27f
                val angle = Math.toRadians(angleDeg.toDouble())
                val isMajor = i % 9 == 0
                val inner = if (isMajor) tickRadiusInner - 4.dp.toPx() else tickRadiusInner
                val tickColor = if (i / 27f <= animatedFraction) palette.amber else palette.muted.copy(alpha = 0.5f)
                drawLine(
                    color = tickColor,
                    start = Offset(
                        center.x + (cos(angle) * inner).toFloat(),
                        center.y + (sin(angle) * inner).toFloat(),
                    ),
                    end = Offset(
                        center.x + (cos(angle) * tickRadiusOuter).toFloat(),
                        center.y + (sin(angle) * tickRadiusOuter).toFloat(),
                    ),
                    strokeWidth = if (isMajor) 3.dp.toPx() else 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            // Low-fuel warning glow at the dial start when nearly empty.
            if (fraction != null && fraction <= 0.15f) {
                drawCircle(
                    color = Color(0xFFFF5C5C).copy(alpha = 0.18f),
                    radius = radius * 0.62f,
                    center = center,
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (rangeKm == null) {
                Text(
                    text = "—",
                    color = palette.text,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "المدى غير معروف",
                    color = palette.muted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            } else {
                Text(
                    text = formatNumber(animatedRange.toDouble(), decimals = 0),
                    color = palette.text,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "كم متبقي",
                    color = palette.muted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
            }
            if (fuelLeftLiters != null) {
                Text(
                    text = "${formatNumber(fuelLeftLiters, decimals = 1)} لتر من ${formatNumber(tankLiters, decimals = 0)}",
                    color = palette.amber,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Western digits with thousands separators, e.g. 1,250 — 12.5 — 8.3 */
fun formatNumber(value: Double, decimals: Int): String {
    return if (decimals == 0) {
        "%,.0f".format(java.util.Locale.US, value)
    } else {
        "%,.${decimals}f".format(java.util.Locale.US, value)
    }
}

fun formatMoney(value: Double): String = "%,.0f".format(java.util.Locale.US, value)
