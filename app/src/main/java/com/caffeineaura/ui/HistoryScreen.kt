package com.caffeineaura.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.caffeineaura.data.AppStore
import com.caffeineaura.data.CaffeineModel
import com.caffeineaura.data.Profile
import com.caffeineaura.ui.theme.Aura
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JTextStyle
import java.util.Locale

@Composable
fun HistoryScreen(store: AppStore, profile: Profile, now: Long) {
    val snap = CaffeineModel.snapshot(profile, store.entries, now)
    val days = CaffeineModel.dailyTotals(store.entries, 14, now)
    val grouped = store.entries
        .sortedByDescending { it.time }
        .groupBy { CaffeineModel.dateOf(it.time) }
    val dayFmt = DateTimeFormatter.ofPattern("EEE, MMM d")

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 100.dp),
    ) {
        item {
            GradientText("History", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(12.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                SectionTitle("Last 14 days")
                BarChart(days, snap.limitMg, snap.ceilingMg)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Legend(Aura.Violet, "Limit ${mg(snap.limitMg)}")
                    Legend(Aura.Danger, "Ceiling ${mg(snap.ceilingMg)}")
                }
                Spacer(Modifier.height(6.dp))
                val logged = days.filter { it.second > 0 }
                val avg14 = if (logged.isEmpty()) 0.0 else logged.sumOf { it.second } / logged.size
                Text(
                    "Average on days you drank caffeine: ${mg(avg14)}",
                    color = Aura.Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(20.dp))
            if (grouped.isEmpty()) Text("No drinks logged yet.", color = Aura.Muted)
        }
        grouped.forEach { (date, list) ->
            item(key = date.toString()) {
                Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp)) {
                    SectionTitle(if (date == snap.today) "Today" else date.format(dayFmt), Modifier.weight(1f))
                    Text(mg(list.sumOf { it.mg }), color = Aura.Text, style = MaterialTheme.typography.labelLarge)
                }
            }
            items(list, key = { it.id }) { e -> EntryRow(e, onDelete = { store.delete(e.id) }) }
        }
    }
}

@Composable
private fun Legend(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(width = 18.dp, height = 2.dp)) {
            drawLine(color, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
        }
        Spacer(Modifier.width(6.dp))
        Text(text, color = Aura.Muted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun BarChart(days: List<Pair<LocalDate, Double>>, limit: Double, ceiling: Double) {
    val maxV = maxOf(ceiling, days.maxOfOrNull { it.second } ?: 0.0) * 1.1
    Box(Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(170.dp)) {
            val n = days.size
            val slot = size.width / n
            val barW = slot * 0.56f
            days.forEachIndexed { i, (_, v) ->
                val left = i * slot + (slot - barW) / 2f
                if (v > 0) {
                    val h = (v / maxV * size.height).toFloat()
                    val top = size.height - h
                    val brush = if (v > limit) {
                        Brush.verticalGradient(listOf(Aura.Danger, Aura.Magenta), startY = top, endY = size.height)
                    } else {
                        Brush.verticalGradient(listOf(Aura.Cyan, Aura.Violet, Aura.Magenta.copy(alpha = 0.8f)), startY = top, endY = size.height)
                    }
                    drawRoundRect(brush, Offset(left, top), Size(barW, h), CornerRadius(barW / 2.5f))
                } else {
                    val h = 4.dp.toPx()
                    drawRoundRect(Color.White.copy(alpha = 0.07f), Offset(left, size.height - h), Size(barW, h), CornerRadius(h / 2))
                }
            }
            fun dashed(value: Double, color: Color) {
                val y = size.height - (value / maxV * size.height).toFloat()
                drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
            }
            dashed(ceiling, Aura.Danger.copy(alpha = 0.55f))
            dashed(limit, Aura.Violet.copy(alpha = 0.9f))
        }
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        days.forEach { (d, _) ->
            Text(
                d.dayOfWeek.getDisplayName(JTextStyle.NARROW, Locale.getDefault()),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                color = Aura.Muted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
