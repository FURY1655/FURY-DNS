package com.fury.stream.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.fury.stream.ui.theme.*

val HudShape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp)
val HudShapeSmall = CutCornerShape(topStart = 9.dp, bottomEnd = 9.dp)

@Composable
fun HudPanel(
    modifier: Modifier = Modifier,
    accent: Color = Line,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(HudShape)
            .background(Panel)
            .border(1.dp, accent, HudShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(width = 4.dp, height = 16.dp).background(Fury))
        Text(text, style = MaterialTheme.typography.titleMedium, color = TextHi)
    }
}

@Composable
fun OptionChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val bg = if (selected) Fury.copy(alpha = 0.16f) else PanelHi
    val border = when {
        selected -> Fury
        enabled -> Line
        else -> Line.copy(alpha = 0.5f)
    }
    val color = when {
        !enabled -> TextLo.copy(alpha = 0.5f)
        selected -> Fury
        else -> TextHi
    }
    Box(
        modifier
            .clip(HudShapeSmall)
            .background(bg)
            .border(1.dp, border, HudShapeSmall)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = color,
            style = MaterialTheme.typography.labelLarge,
            textDecoration = if (enabled) null else TextDecoration.LineThrough,
        )
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = TextHi)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextLo)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ink, checkedTrackColor = Zone,
                uncheckedThumbColor = TextLo, uncheckedTrackColor = PanelHi, uncheckedBorderColor = Line,
            ),
        )
    }
}

/** Radar-style record button. The ring closes in like a shrinking safe zone. */
@Composable
fun RecordButton(recording: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "zone")
    val t by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
    val core = if (recording) Rec else Fury

    Box(
        modifier
            .size(210.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val c = center
            val r = size.minDimension / 2
            val hair = 1.dp.toPx()
            listOf(1f, 0.78f, 0.56f).forEach { drawCircle(Line, r * it, c, style = Stroke(hair)) }
            drawLine(Line, Offset(c.x - r, c.y), Offset(c.x + r, c.y), hair)
            drawLine(Line, Offset(c.x, c.y - r), Offset(c.x, c.y + r), hair)
            // closing zone
            drawCircle(
                core.copy(alpha = 0.15f + t * 0.5f),
                radius = r * (1f - t * 0.5f),
                center = c,
                style = Stroke(2.dp.toPx()),
            )
        }
        Box(Modifier.size(100.dp).clip(CircleShape).background(core), contentAlignment = Alignment.Center) {
            if (recording) Box(Modifier.size(32.dp).background(Ink, RoundedCornerShape(5.dp)))
            else Box(Modifier.size(32.dp).background(Ink, CircleShape))
        }
    }
}
