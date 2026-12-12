package com.caffeineaura.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caffeineaura.data.Entry
import com.caffeineaura.ui.theme.Aura
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val timeFmt = DateTimeFormatter.ofPattern("h:mm a")

fun formatTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(timeFmt)

fun mg(v: Double): String = "${v.roundToInt()} mg"

/** Slowly drifting nebula blobs behind everything. */
@Composable
fun AuraBackground(content: @Composable BoxScope.() -> Unit) {
    val t = rememberInfiniteTransition(label = "aura")
    val a by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift",
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Aura.Bg)
            .drawBehind {
                val w = size.width
                val h = size.height
                fun blob(color: Color, cx: Float, cy: Float, r: Float, alpha: Float) {
                    val c = Offset(cx, cy)
                    drawCircle(
                        Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), c, r),
                        radius = r, center = c,
                    )
                }
                blob(Aura.Violet, w * (0.1f + 0.3f * a), h * 0.1f, w * 0.95f, 0.30f)
                blob(Aura.Magenta, w * (0.95f - 0.25f * a), h * (0.55f + 0.1f * a), w * 0.8f, 0.18f)
                blob(Aura.Cyan, w * (0.05f + 0.15f * a), h * (0.9f - 0.1f * a), w * 0.75f, 0.14f)
            },
        content = content,
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glow: Color = Aura.Violet,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Aura.Surface2.copy(alpha = 0.78f), Aura.Surface.copy(alpha = 0.62f)))
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(glow.copy(alpha = 0.65f), Color.White.copy(alpha = 0.04f), Aura.Cyan.copy(alpha = 0.3f))),
                shape,
            )
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun GradientText(text: String, style: TextStyle, modifier: Modifier = Modifier, brush: Brush = Aura.gradient) {
    Text(text, modifier = modifier, style = style.merge(TextStyle(brush = brush)))
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier.padding(bottom = 8.dp),
        style = MaterialTheme.typography.labelMedium,
        color = Aura.Muted,
        letterSpacing = 2.sp,
    )
}

@Composable
fun AuraButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .shadow(if (enabled) 16.dp else 0.dp, shape, ambientColor = Aura.Magenta, spotColor = Aura.Magenta)
            .clip(shape)
            .background(Aura.gradient)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AuraChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val bg = if (selected) {
        Modifier.background(Brush.linearGradient(listOf(Aura.Violet.copy(alpha = 0.55f), Aura.Magenta.copy(alpha = 0.45f))))
    } else {
        Modifier.background(Color.White.copy(alpha = 0.05f))
    }
    Box(
        Modifier
            .clip(shape)
            .then(bg)
            .border(1.dp, if (selected) Aura.Magenta.copy(alpha = 0.75f) else Aura.Outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, color = if (selected) Aura.Text else Aura.Muted, style = MaterialTheme.typography.labelLarge)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraDropdown(label: String, selected: String, options: List<String>, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { i, o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { onSelect(i); expanded = false })
            }
        }
    }
}

@Composable
fun EntryRow(entry: Entry, onDelete: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .padding(start = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(Aura.gradient))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.label, color = Aura.Text, style = MaterialTheme.typography.bodyLarge)
            Text(formatTime(entry.time), color = Aura.Muted, style = MaterialTheme.typography.bodySmall)
        }
        Text(mg(entry.mg), color = Aura.Text, fontWeight = FontWeight.SemiBold)
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Aura.Muted)
        }
    }
}

/** The glowing progress ring on the Today screen. */
@Composable
fun AuraRing(todayMg: Double, limitMg: Double, modifier: Modifier = Modifier) {
    val progress = if (limitMg > 0) (todayMg / limitMg).toFloat() else 0f
    val animated by animateFloatAsState(progress.coerceIn(0f, 2f), tween(900), label = "progress")
    val t = rememberInfiniteTransition(label = "ring")
    val pulse by t.animateFloat(
        0.88f, 1.08f,
        infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val spin by t.animateFloat(0f, 360f, infiniteRepeatable(tween(18000, easing = LinearEasing)), label = "spin")
    val over = todayMg > limitMg

    Box(modifier.size(270.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 18.dp.toPx()
            val r = size.minDimension / 2f - stroke * 1.6f
            val c = center
            val glow = if (over) Aura.Danger else Aura.Violet
            val gr = r * 1.5f * pulse
            drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.5f), Aura.Magenta.copy(alpha = 0.12f), Color.Transparent), c, gr), gr, c)
            drawCircle(Color.White.copy(alpha = 0.06f), radius = r, center = c, style = Stroke(stroke))

            val topLeft = Offset(c.x - r, c.y - r)
            val arcSize = Size(r * 2, r * 2)
            val main = 360f * animated.coerceAtMost(1f)
            if (main > 0f) {
                rotate(spin) {
                    drawArc(
                        Brush.sweepGradient(listOf(Aura.Violet, Aura.Magenta, Aura.Cyan, Aura.Violet), c),
                        startAngle = -90f - spin, sweepAngle = main, useCenter = false,
                        topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
            }
            if (animated > 1f) {
                drawArc(
                    Brush.sweepGradient(listOf(Aura.Danger, Aura.Warm, Aura.Danger), c),
                    startAngle = -90f, sweepAngle = 360f * (animated - 1f).coerceAtMost(1f), useCenter = false,
                    topLeft = Offset(c.x - r + stroke * 0.9f, c.y - r + stroke * 0.9f),
                    size = Size((r - stroke * 0.9f) * 2, (r - stroke * 0.9f) * 2),
                    style = Stroke(stroke * 0.55f, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            GradientText(
                "${todayMg.roundToInt()}",
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Black),
                brush = if (over) Brush.linearGradient(listOf(Aura.Danger, Aura.Warm)) else Aura.gradient,
            )
            Text("mg today", color = Aura.Text, style = MaterialTheme.typography.titleMedium)
            Text("limit ${mg(limitMg)}", color = Aura.Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}
