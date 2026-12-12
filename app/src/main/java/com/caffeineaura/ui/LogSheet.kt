package com.caffeineaura.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.caffeineaura.data.DrinkDb
import com.caffeineaura.data.Entry
import com.caffeineaura.ui.theme.Aura
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private val PORTIONS = listOf(
    0.25 to "¼", 1.0 / 3 to "⅓", 0.5 to "½", 0.75 to "¾", 1.0 to "Whole", 1.5 to "1½", 2.0 to "2×",
)
private val WHEN = listOf(0 to "Now", 30 to "30 min ago", 60 to "1 h ago", 120 to "2 h ago", 240 to "4 h ago")
private const val MAX_CUSTOM_MG = 2000.0
private const val MAX_NAME_LEN = 60
private val DAY_OPTIONS = listOf(0 to "Today", 1 to "Yesterday", 2 to "2 days ago")

private fun describePicked(millis: Long): String {
    val zone = ZoneId.systemDefault()
    val date = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = LocalDate.now(zone)
    val day = when (date) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> date.format(DateTimeFormatter.ofPattern("EEE"))
    }
    return "$day ${formatTime(millis)}"
}

/** Lets the user log a drink at any exact time today or up to two days back. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PickTimeDialog(initial: Long, onDismiss: () -> Unit, onPicked: (Long) -> Unit) {
    val zone = ZoneId.systemDefault()
    val start = Instant.ofEpochMilli(initial).atZone(zone)
    val today = LocalDate.now(zone)
    var daysBack by remember {
        mutableIntStateOf(ChronoUnit.DAYS.between(start.toLocalDate(), today).toInt().coerceIn(0, 2))
    }
    val state = rememberTimePickerState(initialHour = start.hour, initialMinute = start.minute, is24Hour = false)
    val picked = today.minusDays(daysBack.toLong())
        .atTime(state.hour, state.minute)
        .atZone(zone).toInstant().toEpochMilli()
    val inFuture = picked > System.currentTimeMillis()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Aura.Surface,
        title = { GradientText("When did you drink it?", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DAY_OPTIONS.forEach { (d, l) -> AuraChip(l, daysBack == d) { daysBack = d } }
                }
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = Aura.Surface2,
                        selectorColor = Aura.Violet,
                        containerColor = Aura.Surface,
                        periodSelectorBorderColor = Aura.Outline,
                        periodSelectorSelectedContainerColor = Aura.Violet.copy(alpha = 0.4f),
                        timeSelectorSelectedContainerColor = Aura.Violet.copy(alpha = 0.4f),
                        timeSelectorUnselectedContainerColor = Aura.Surface2,
                    ),
                )
                if (inFuture) Text("That time hasn't happened yet.", color = Aura.Danger)
            }
        },
        confirmButton = {
            TextButton(onClick = { onPicked(picked) }, enabled = !inFuture) { Text("Set time") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Aura.Muted) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSheet(onDismiss: () -> Unit, onLog: (Entry) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Aura.Surface,
        contentColor = Aura.Text,
    ) {
        var customMode by remember { mutableStateOf(false) }
        var category by remember { mutableStateOf(DrinkDb.categories.first()) }
        var drinkIdx by remember { mutableIntStateOf(0) }
        var sizeIdx by remember { mutableIntStateOf(0) }
        var portion by remember { mutableDoubleStateOf(1.0) }
        var agoMin by remember { mutableIntStateOf(0) }
        var customMg by remember { mutableStateOf("") }
        var customName by remember { mutableStateOf("") }
        var pickedTime by remember { mutableStateOf<Long?>(null) }
        var showPicker by remember { mutableStateOf(false) }

        val drinks = DrinkDb.byCategory(category)
        val drink = drinks[drinkIdx.coerceIn(0, drinks.lastIndex)]
        val size = drink.sizes[sizeIdx.coerceIn(0, drink.sizes.lastIndex)]

        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GradientText("Log caffeine", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuraChip("Pick a drink", !customMode) { customMode = false }
                AuraChip("Enter mg", customMode) { customMode = true }
            }

            if (!customMode) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DrinkDb.categories.forEach { c ->
                        AuraChip(c, c == category) { category = c; drinkIdx = 0; sizeIdx = 0 }
                    }
                }
                AuraDropdown("Brand / type", drink.name, drinks.map { it.name }) { drinkIdx = it; sizeIdx = 0 }
                AuraDropdown(
                    "Size",
                    "${size.label} · ${size.mg} mg",
                    drink.sizes.map { "${it.label} · ${it.mg} mg" },
                ) { sizeIdx = it }
            } else {
                OutlinedTextField(
                    value = customMg,
                    onValueChange = { s -> customMg = s.filter { it.isDigit() || it == '.' }.take(7) },
                    label = { Text("Caffeine") },
                    suffix = { Text("mg") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if ((customMg.toDoubleOrNull() ?: 0.0) > MAX_CUSTOM_MG) {
                    Text("Capped at ${MAX_CUSTOM_MG.toInt()} mg per entry", color = Aura.Danger, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it.take(MAX_NAME_LEN) },
                    label = { Text("Name (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SectionTitle("How much of it?", Modifier.padding(top = 4.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PORTIONS.forEach { (v, l) -> AuraChip(l, abs(portion - v) < 1e-6) { portion = v } }
            }

            SectionTitle("When?", Modifier.padding(top = 4.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WHEN.forEach { (m, l) -> AuraChip(l, pickedTime == null && agoMin == m) { agoMin = m; pickedTime = null } }
                AuraChip(pickedTime?.let(::describePicked) ?: "Pick time…", pickedTime != null) { showPicker = true }
            }

            if (showPicker) {
                PickTimeDialog(
                    initial = pickedTime ?: (System.currentTimeMillis() - agoMin * 60_000L),
                    onDismiss = { showPicker = false },
                    onPicked = { pickedTime = it; showPicker = false },
                )
            }

            val baseMg = if (customMode) {
                (customMg.toDoubleOrNull() ?: 0.0).coerceAtMost(MAX_CUSTOM_MG)
            } else size.mg.toDouble()
            val total = baseMg * portion

            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Total", color = Aura.Muted, style = MaterialTheme.typography.labelMedium)
                    GradientText(
                        "${total.roundToInt()} mg",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    )
                }
                AuraButton("Log it", enabled = total > 0) {
                    val name = if (customMode) {
                        customName.ifBlank { "Custom" }
                    } else {
                        "${drink.name} · ${size.label.substringBefore(" (")}"
                    }
                    val portionLabel = PORTIONS.firstOrNull { abs(it.first - portion) < 1e-6 }?.second
                    val label = if (portion != 1.0 && portionLabel != null) "$portionLabel × $name" else name
                    val now = System.currentTimeMillis()
                    onLog(
                        Entry(
                            id = now * 1000 + Random.nextInt(1000),
                            time = (pickedTime ?: (now - agoMin * 60_000L)).coerceAtMost(now),
                            label = label,
                            mg = total,
                        )
                    )
                }
            }
        }
    }
}
