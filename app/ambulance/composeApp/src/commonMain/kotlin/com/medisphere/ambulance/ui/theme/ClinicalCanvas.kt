package com.medisphere.ambulance.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

fun Modifier.clinicalCanvasBackground(): Modifier = drawBehind {
    drawRect(AmbulanceColors.Canvas)

    val radius = maxOf(size.width, size.height) * 0.72f
    val center = Offset(size.width * 0.1f, size.height * 0.03f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFEE2E2).copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = radius,
        ),
        center = center,
        radius = radius,
    )

    val step = 24.dp.toPx()
    val dot = 1.dp.toPx()
    val dotColor = Color(0xFF94A3B8).copy(alpha = 0.12f)
    var y = step / 2f
    while (y < size.height) {
        var x = step / 2f
        while (x < size.width) {
            drawCircle(dotColor, dot, Offset(x, y))
            x += step
        }
        y += step
    }

    val watermark = AmbulanceColors.Crimson.copy(alpha = 0.03f)
    val ringRadius = size.minDimension * 0.32f
    val ringCenter = Offset(size.width + ringRadius * 0.16f, size.height + ringRadius * 0.12f)
    drawCircle(watermark, ringRadius, ringCenter, style = Stroke(width = 3.dp.toPx()))
    drawOval(
        color = watermark,
        topLeft = Offset(ringCenter.x - ringRadius * 1.35f, ringCenter.y - ringRadius * 0.34f),
        size = Size(ringRadius * 2.7f, ringRadius * 0.68f),
        style = Stroke(width = 2.dp.toPx()),
    )
    val cross = Offset(size.width - ringRadius * 0.72f, size.height - ringRadius * 0.7f)
    val arm = ringRadius * 0.16f
    drawLine(watermark, Offset(cross.x - arm, cross.y), Offset(cross.x + arm, cross.y), 7.dp.toPx())
    drawLine(watermark, Offset(cross.x, cross.y - arm), Offset(cross.x, cross.y + arm), 7.dp.toPx())
}
