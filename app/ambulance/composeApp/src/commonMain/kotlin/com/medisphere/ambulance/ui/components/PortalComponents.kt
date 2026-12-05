package com.medisphere.ambulance.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.foundation.Canvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.BoxWithConstraints
import com.medisphere.ambulance.data.PortalSection
import com.medisphere.ambulance.ui.theme.AmbulanceColors
import com.medisphere.ambulance.ui.theme.clinicalCanvasBackground

@Composable
fun PortalCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = AmbulanceColors.Card,
        border = BorderStroke(1.dp, AmbulanceColors.Border),
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}

@Composable
fun SectionHeading(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        subtitle?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = AmbulanceColors.Muted)
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    positive: Boolean = false,
    urgent: Boolean = false,
    neutral: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val background = when {
        positive -> AmbulanceColors.EmeraldBg
        urgent -> AmbulanceColors.Rose
        neutral -> AmbulanceColors.Subtle
        else -> AmbulanceColors.AmberBg
    }
    val foreground = when {
        positive -> AmbulanceColors.Emerald
        urgent -> AmbulanceColors.CrimsonPressed
        neutral -> AmbulanceColors.Muted
        else -> AmbulanceColors.Amber
    }
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = background) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = foreground,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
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
            containerColor = AmbulanceColors.Crimson,
            contentColor = Color.White,
            disabledContainerColor = AmbulanceColors.Subtle,
            disabledContentColor = AmbulanceColors.Muted,
        ),
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DarkActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AmbulanceColors.Text,
            contentColor = Color.White,
        ),
    ) {
        Text(text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AmbulancePortalScaffold(
    section: PortalSection,
    onSectionSelected: (PortalSection) -> Unit,
    isOnDuty: Boolean,
    onDutyChange: (Boolean) -> Unit,
    verificationActive: Boolean,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().clinicalCanvasBackground()) {
        if (maxWidth >= 840.dp) {
            Row(Modifier.fillMaxSize()) {
                PortalSidebar(section, onSectionSelected, verificationActive)
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    DesktopHeader(section, isOnDuty, onDutyChange)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 26.dp, vertical = 22.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        content()
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                MobileHeader(section, isOnDuty, onDutyChange)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 15.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    content()
                }
                NavigationBar(containerColor = AmbulanceColors.Card, tonalElevation = 0.dp) {
                    PortalSection.entries.forEach { item ->
                        NavigationBarItem(
                            selected = item == section,
                            onClick = { onSectionSelected(item) },
                            icon = { NavigationGlyph(item, item == section) },
                            label = { Text(item.compactLabel, maxLines = 1, fontSize = 9.sp) },
                            alwaysShowLabel = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalSidebar(
    section: PortalSection,
    onSectionSelected: (PortalSection) -> Unit,
    verificationActive: Boolean,
) {
    Column(
        modifier = Modifier
            .width(230.dp)
            .fillMaxHeight()
            .background(AmbulanceColors.Card)
            .border(1.dp, AmbulanceColors.Border),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            MediSphereLogo(Modifier.size(62.dp), variant = "ambulance")
            Text("MediSphere", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("MediSphere Ambulance · Dispatch", color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
            Surface(shape = RoundedCornerShape(8.dp), color = AmbulanceColors.Subtle) {
                Text(
                    "PROVIDER WORKSPACE",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = AmbulanceColors.Muted,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "WORKSPACE",
                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 5.dp),
                color = AmbulanceColors.Muted,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
            )
            PortalSection.entries.forEach { item ->
                SidebarItem(item, item == section) { onSectionSelected(item) }
            }
        }
        PortalCard(Modifier.fillMaxWidth().padding(12.dp)) {
            Text("Provider verification", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            StatusPill(if (verificationActive) "Verified active" else "Pending approval", positive = verificationActive)
            Text(
                if (verificationActive) "Demo credentials are marked active." else "Demo provider profile awaiting review.",
                color = AmbulanceColors.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun SidebarItem(section: PortalSection, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) AmbulanceColors.Rose else Color.Transparent)
            .then(if (selected) Modifier.border(1.dp, AmbulanceColors.RoseBorder, RoundedCornerShape(9.dp)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        NavigationGlyph(section, selected)
        Text(
            section.label,
            modifier = Modifier.weight(1f),
            color = if (selected) AmbulanceColors.CrimsonPressed else AmbulanceColors.Muted,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DesktopHeader(section: PortalSection, isOnDuty: Boolean, onDutyChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(AmbulanceColors.Card)
            .border(1.dp, AmbulanceColors.Border)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Workspace  /  ${section.label}", modifier = Modifier.weight(1f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.bodySmall)
        DutyPill(isOnDuty, onDutyChange)
        Box {
            Surface(shape = CircleShape, color = AmbulanceColors.Subtle) {
                Text("!", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = AmbulanceColors.Text, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.align(Alignment.TopEnd).size(8.dp).clip(CircleShape).background(AmbulanceColors.Crimson))
        }
        OperatorAvatar()
    }
}

@Composable
private fun MobileHeader(section: PortalSection, isOnDuty: Boolean, onDutyChange: (Boolean) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(AmbulanceColors.Card).border(1.dp, AmbulanceColors.Border)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MediSphereLogo(Modifier.size(34.dp), variant = "ambulance")
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("MediSphere Ambulance", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                Text(section.label, color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
            }
            OperatorAvatar()
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Provider dispatch workspace", modifier = Modifier.weight(1f), color = AmbulanceColors.Muted, style = MaterialTheme.typography.labelSmall)
            DutyPill(isOnDuty, onDutyChange)
        }
    }
}

@Composable
private fun DutyPill(isOnDuty: Boolean, onDutyChange: (Boolean) -> Unit) {
    val bg = if (isOnDuty) AmbulanceColors.EmeraldBg else AmbulanceColors.Subtle
    val fg = if (isOnDuty) AmbulanceColors.Emerald else AmbulanceColors.Muted
    Surface(
        modifier = Modifier.clickable { onDutyChange(!isOnDuty) },
        shape = RoundedCornerShape(50),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(fg))
            Text(if (isOnDuty) "On Duty" else "Off Duty", color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun OperatorAvatar() {
    Surface(shape = CircleShape, color = AmbulanceColors.Rose) {
        Text(
            "AR",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            color = AmbulanceColors.CrimsonPressed,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun NavigationGlyph(section: PortalSection, selected: Boolean) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = if (selected) Color.White else AmbulanceColors.Subtle,
    ) {
        Text(
            section.glyph,
            modifier = Modifier.widthIn(min = 26.dp).padding(horizontal = 6.dp, vertical = 4.dp),
            color = if (selected) AmbulanceColors.CrimsonPressed else AmbulanceColors.Muted,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
fun MediSphereLogo(modifier: Modifier = Modifier, variant: String = "default") {
    Canvas(modifier = modifier) {
        val scale = size.minDimension / 64f
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        val radius = size.minDimension * 0.38f
        drawCircle(
            Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF64748B))),
            radius,
            center,
            style = Stroke(width = 2.2f * scale),
        )
        drawOval(
            color = Color(0xFF94A3B8),
            topLeft = Offset(center.x - radius * 0.35f, center.y - radius),
            size = Size(radius * 0.7f, radius * 2f),
            style = Stroke(width = 1.3f * scale),
        )
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(center.x - radius * 0.9f, center.y),
            end = Offset(center.x + radius * 0.9f, center.y),
            strokeWidth = 1f * scale,
        )
        if (variant == "ambulance") {
            val vehicle = Path().apply {
                moveTo(center.x - 12f * scale, center.y + 3f * scale)
                lineTo(center.x - 8f * scale, center.y - 5f * scale)
                lineTo(center.x + 5f * scale, center.y - 5f * scale)
                lineTo(center.x + 11f * scale, center.y + 1f * scale)
                lineTo(center.x + 13f * scale, center.y + 3f * scale)
                close()
            }
            drawPath(vehicle, AmbulanceColors.Crimson)
            drawLine(
                color = Color.White,
                start = Offset(center.x - 1f * scale, center.y - 4f * scale),
                end = Offset(center.x - 1f * scale, center.y + 2f * scale),
                strokeWidth = 2f * scale,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x - 4f * scale, center.y - 1f * scale),
                end = Offset(center.x + 2f * scale, center.y - 1f * scale),
                strokeWidth = 2f * scale,
                cap = StrokeCap.Round,
            )
            drawCircle(AmbulanceColors.Text, 2f * scale, Offset(center.x - 7f * scale, center.y + 5f * scale))
            drawCircle(AmbulanceColors.Text, 2f * scale, Offset(center.x + 8f * scale, center.y + 5f * scale))
        } else {
            drawRoundRect(
                color = AmbulanceColors.Crimson,
                topLeft = Offset(center.x - 3f * scale, center.y - 12f * scale),
                size = Size(6f * scale, 24f * scale),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * scale),
            )
            drawRoundRect(
                color = AmbulanceColors.Crimson,
                topLeft = Offset(center.x - 12f * scale, center.y - 3f * scale),
                size = Size(24f * scale, 6f * scale),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f * scale),
            )
        }
    }
}
