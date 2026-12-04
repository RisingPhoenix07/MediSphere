package com.medisphere.pharmacy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.medisphere.pharmacy.data.InventoryStatus
import com.medisphere.pharmacy.ui.theme.PharmacyColors

private val CardShape = RoundedCornerShape(14.dp)

@Composable
fun PortalCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = PharmacyColors.Card,
        border = BorderStroke(1.dp, PharmacyColors.Border),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
fun PharmacyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = placeholder.takeIf(String::isNotEmpty)?.let { hint -> { Text(hint) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
    )
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PharmacyColors.Interactive,
            contentColor = Color.White,
        ),
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 40.dp),
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, PharmacyColors.Border),
    ) {
        Text(text, color = PharmacyColors.Primary)
    }
}

@Composable
fun StatusPill(
    text: String,
    status: InventoryStatus? = null,
    positive: Boolean = false,
) {
    val background: Color
    val foreground: Color
    when {
        positive || status == InventoryStatus.IN_STOCK -> {
            background = PharmacyColors.EmeraldBackground
            foreground = PharmacyColors.Emerald
        }
        status == InventoryStatus.LOW_STOCK -> {
            background = PharmacyColors.AmberBackground
            foreground = PharmacyColors.Amber
        }
        status == InventoryStatus.OUT_OF_STOCK -> {
            background = PharmacyColors.CrimsonBackground
            foreground = PharmacyColors.Crimson
        }
        else -> {
            background = PharmacyColors.AmberBackground
            foreground = PharmacyColors.Amber
        }
    }
    Surface(shape = RoundedCornerShape(50), color = background) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = foreground,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun SectionHeading(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = PharmacyColors.MutedText)
        }
    }
}

@Composable
fun DataLabelValue(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), color = PharmacyColors.MutedText)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = PharmacyColors.MutedText)
    }
}

@Composable
fun MediSphereLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(124.dp)) {
        val scale = size.minDimension / 124f
        val royal = Color(0xFF1E40AF)
        val cyan = Color(0xFF06B6D4)
        val red = Color(0xFFDC2626)
        val stroke = 2.8f * scale
        val globeCenter = Offset(size.width * 0.5f, size.height * 0.48f)
        val globeRadius = size.minDimension * 0.29f

        drawCircle(
            brush = Brush.linearGradient(listOf(royal, cyan)),
            radius = globeRadius,
            center = globeCenter,
            style = Stroke(width = stroke),
        )
        drawOval(
            color = cyan,
            topLeft = Offset(globeCenter.x - globeRadius * 0.42f, globeCenter.y - globeRadius),
            size = Size(globeRadius * 0.84f, globeRadius * 2f),
            style = Stroke(width = stroke * 0.7f),
        )
        drawArc(
            color = royal,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(globeCenter.x - globeRadius, globeCenter.y - globeRadius * 0.42f),
            size = Size(globeRadius * 2f, globeRadius * 0.84f),
            style = Stroke(width = stroke * 0.7f),
        )
        drawArc(
            color = cyan,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(globeCenter.x - globeRadius, globeCenter.y - globeRadius * 0.42f),
            size = Size(globeRadius * 2f, globeRadius * 0.84f),
            style = Stroke(width = stroke * 0.7f),
        )

        val crossCenter = Offset(globeCenter.x, globeCenter.y)
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(crossCenter.x - 6f * scale, crossCenter.y - 17f * scale),
            size = Size(12f * scale, 34f * scale),
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(crossCenter.x - 17f * scale, crossCenter.y - 6f * scale),
            size = Size(34f * scale, 12f * scale),
        )
        drawRoundRect(
            color = red,
            topLeft = Offset(crossCenter.x - 3.5f * scale, crossCenter.y - 14f * scale),
            size = Size(7f * scale, 28f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * scale),
        )
        drawRoundRect(
            color = red,
            topLeft = Offset(crossCenter.x - 14f * scale, crossCenter.y - 3.5f * scale),
            size = Size(28f * scale, 7f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * scale),
        )

        drawRoundRect(
            color = royal,
            topLeft = Offset(8f * scale, 17f * scale),
            size = Size(20f * scale, 22f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * scale),
            style = Stroke(width = stroke * 0.8f),
        )
        drawRoundRect(
            color = cyan,
            topLeft = Offset(12f * scale, 11f * scale),
            size = Size(12f * scale, 7f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * scale),
        )
        drawLine(
            color = red,
            start = Offset(12f * scale, 28f * scale),
            end = Offset(24f * scale, 28f * scale),
            strokeWidth = stroke * 0.7f,
            cap = StrokeCap.Round,
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(royal, cyan)),
            topLeft = Offset(6f * scale, 44f * scale),
            size = Size(19f * scale, 8f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f * scale),
        )
        drawLine(
            color = Color.White,
            start = Offset(15.5f * scale, 44f * scale),
            end = Offset(15.5f * scale, 52f * scale),
            strokeWidth = stroke * 0.55f,
        )

        drawRoundRect(
            color = royal,
            topLeft = Offset(96f * scale, 18f * scale),
            size = Size(20f * scale, 13f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * scale),
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(100f * scale, 21f * scale),
            size = Size(7f * scale, 6f * scale),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1f * scale),
        )
        drawCircle(royal, 3f * scale, Offset(101f * scale, 33f * scale))
        drawCircle(royal, 3f * scale, Offset(112f * scale, 33f * scale))
        val pulse = Path().apply {
            moveTo(91f * scale, 41f * scale)
            lineTo(99f * scale, 41f * scale)
            lineTo(103f * scale, 36f * scale)
            lineTo(107f * scale, 46f * scale)
            lineTo(111f * scale, 39f * scale)
            lineTo(118f * scale, 39f * scale)
        }
        drawPath(pulse, cyan, style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round))

        val leftLeaf = Path().apply {
            moveTo(35f * scale, 92f * scale)
            cubicTo(22f * scale, 89f * scale, 22f * scale, 106f * scale, 39f * scale, 111f * scale)
            cubicTo(42f * scale, 102f * scale, 40f * scale, 96f * scale, 35f * scale, 92f * scale)
            close()
        }
        val rightLeaf = Path().apply {
            moveTo(89f * scale, 92f * scale)
            cubicTo(102f * scale, 89f * scale, 102f * scale, 106f * scale, 85f * scale, 111f * scale)
            cubicTo(82f * scale, 102f * scale, 84f * scale, 96f * scale, 89f * scale, 92f * scale)
            close()
        }
        drawPath(leftLeaf, royal)
        drawPath(rightLeaf, cyan)
        drawLine(
            color = Color.White,
            start = Offset(31f * scale, 96f * scale),
            end = Offset(38f * scale, 106f * scale),
            strokeWidth = stroke * 0.55f,
        )
        drawLine(
            color = Color.White,
            start = Offset(93f * scale, 96f * scale),
            end = Offset(86f * scale, 106f * scale),
            strokeWidth = stroke * 0.55f,
        )
        val drop = Path().apply {
            moveTo(62f * scale, 87f * scale)
            cubicTo(57f * scale, 95f * scale, 53f * scale, 99f * scale, 53f * scale, 104f * scale)
            cubicTo(53f * scale, 116f * scale, 71f * scale, 116f * scale, 71f * scale, 104f * scale)
            cubicTo(71f * scale, 99f * scale, 67f * scale, 95f * scale, 62f * scale, 87f * scale)
            close()
        }
        drawPath(drop, red)
    }
}
