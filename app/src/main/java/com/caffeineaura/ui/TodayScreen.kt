package com.caffeineaura.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.caffeineaura.data.AppStore
import com.caffeineaura.data.CaffeineModel
import com.caffeineaura.data.Profile
import com.caffeineaura.ui.theme.Aura
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun TodayScreen(store: AppStore, profile: Profile, now: Long) {
    val snap = CaffeineModel.snapshot(profile, store.entries, now)
    val todays = store.entries
        .filter { CaffeineModel.dateOf(it.time) == snap.today }
        .sortedByDescending { it.time }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                snap.today.format(DateTimeFormatter.ofPattern("EEEE, MMM d")).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = Aura.Muted,
                letterSpacing = 2.sp,
            )
            GradientText("Today's aura", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
        }

        Spacer(Modifier.height(8.dp))
        AuraRing(snap.todayMg, snap.limitMg)

        val remaining = snap.limitMg - snap.todayMg
        Text(
            if (remaining >= 0) "${remaining.roundToInt()} mg left in your comfort zone"
            else "${(-remaining).roundToInt()} mg over your comfort zone",
            color = if (remaining >= 0) Aura.Muted else Aura.Danger,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(16.dp))

        if (snap.todayMg > snap.ceilingMg) {
            WarningCard(
                "You're past the ${mg(snap.ceilingMg)} daily ceiling. Going beyond it doesn't build useful " +
                    "tolerance. It mostly means jitters, a racing heart and worse sleep."
            )
        } else if (snap.todayMg > snap.limitMg) {
            WarningCard("Above today's comfort limit. Your tolerance hasn't caught up to this much yet.")
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("In system", mg(snap.inSystemMg), "~5 h half-life", Aura.Cyan, Modifier.weight(1f))
            StatCard(
                "Sleep-ready",
                snap.sleepReadyAt?.let(::formatTime) ?: "Now",
                "under 50 mg left",
                Aura.Magenta,
                Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))
        ToleranceCard(snap)
        Spacer(Modifier.height(20.dp))

        Column(Modifier.fillMaxWidth()) {
            SectionTitle("Logged today")
            if (todays.isEmpty()) {
                Text("Nothing yet. Tap Log drink to add one.", color = Aura.Muted)
            } else {
                todays.forEach { e -> EntryRow(e, onDelete = { store.delete(e.id) }) }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, sub: String, glow: Color, modifier: Modifier) {
    GlassCard(modifier, glow = glow) {
        Text(title.uppercase(), color = Aura.Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
        Text(value, color = glow, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(sub, color = Aura.Muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ToleranceCard(snap: CaffeineModel.Snapshot) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("TOLERANCE", color = Aura.Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                GradientText(
                    CaffeineModel.toleranceLabel(snap.tolerance),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                )
            }
            Text("${(snap.tolerance * 100).roundToInt()}%", color = Aura.Text, style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.07f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(snap.tolerance.toFloat().coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(Aura.gradient)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Recent average: ${mg(snap.avgDailyMg)}/day. Your limit grows from ${mg(snap.baseMg)} " +
                "toward ${mg(snap.ceilingMg)} as that average rises, and fades if you cut back.",
            color = Aura.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun WarningCard(text: String) {
    GlassCard(Modifier.fillMaxWidth().padding(bottom = 12.dp), glow = Aura.Danger) {
        Text(text, color = Aura.Text, style = MaterialTheme.typography.bodyMedium)
    }
}
