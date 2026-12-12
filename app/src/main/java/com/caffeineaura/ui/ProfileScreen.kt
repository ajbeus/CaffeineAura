package com.caffeineaura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.caffeineaura.data.AppStore
import com.caffeineaura.data.CaffeineModel
import com.caffeineaura.data.Profile
import com.caffeineaura.data.Sex
import com.caffeineaura.ui.theme.Aura
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val LB_PER_KG = 2.20462

private fun fmt(v: Double): String =
    if (v % 1.0 == 0.0) v.toInt().toString() else ((v * 10).roundToInt() / 10.0).toString()

@Composable
fun ProfileScreen(store: AppStore, onboarding: Boolean) {
    val existing = store.profile
    var imperial by remember { mutableStateOf(existing?.imperial ?: true) }
    var sex by remember { mutableStateOf(existing?.sex ?: Sex.MALE) }
    var cm by remember { mutableStateOf(existing?.heightCm?.let { fmt(it) } ?: "") }
    var kg by remember { mutableStateOf(existing?.weightKg?.let { fmt(it) } ?: "") }
    var ft by remember { mutableStateOf(existing?.heightCm?.let { (it / 2.54 / 12).toInt().toString() } ?: "") }
    var inch by remember { mutableStateOf(existing?.heightCm?.let { fmt((it / 2.54) % 12) } ?: "") }
    var lb by remember { mutableStateOf(existing?.weightKg?.let { fmt(it * LB_PER_KG) } ?: "") }
    var habitual by remember { mutableStateOf(existing?.habitualMg?.roundToInt()?.toString() ?: "") }
    var saved by remember { mutableStateOf(false) }

    LaunchedEffect(saved) {
        if (saved) {
            delay(1800)
            saved = false
        }
    }

    val heightCm: Double? = if (imperial) {
        ft.toDoubleOrNull()?.let { f -> (f * 12 + (inch.toDoubleOrNull() ?: 0.0)) * 2.54 }
    } else cm.toDoubleOrNull()
    val weightKg: Double? = if (imperial) lb.toDoubleOrNull()?.div(LB_PER_KG) else kg.toDoubleOrNull()
    val draft = if (heightCm != null && heightCm in 100.0..250.0 && weightKg != null && weightKg in 30.0..300.0) {
        Profile(heightCm, weightKg, sex, habitual.toDoubleOrNull()?.coerceIn(0.0, 1000.0) ?: 0.0, imperial)
    } else null

    fun switchUnits(toImperial: Boolean) {
        if (toImperial == imperial) return
        if (toImperial) {
            cm.toDoubleOrNull()?.let { ft = (it / 2.54 / 12).toInt().toString(); inch = fmt((it / 2.54) % 12) }
            kg.toDoubleOrNull()?.let { lb = fmt(it * LB_PER_KG) }
        } else {
            heightCm?.let { cm = fmt(it) }
            lb.toDoubleOrNull()?.let { kg = fmt(it / LB_PER_KG) }
        }
        imperial = toImperial
    }

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GradientText(
            if (onboarding) "Welcome. Set up your aura" else "Your profile",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        )
        if (onboarding) {
            Text(
                "Your height, weight and sex set your starting caffeine limit. Logging drinks over time builds your tolerance score.",
                color = Aura.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        SectionTitle("Units", Modifier.padding(top = 4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AuraChip("Imperial (ft, lb)", imperial) { switchUnits(true) }
            AuraChip("Metric (cm, kg)", !imperial) { switchUnits(false) }
        }

        SectionTitle("Sex", Modifier.padding(top = 4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AuraChip("Male", sex == Sex.MALE) { sex = Sex.MALE }
            AuraChip("Female", sex == Sex.FEMALE) { sex = Sex.FEMALE }
        }

        SectionTitle("Body", Modifier.padding(top = 4.dp))
        if (imperial) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                NumField(ft, { ft = it }, "Height", "ft", Modifier.weight(1f))
                NumField(inch, { inch = it }, "", "in", Modifier.weight(1f))
            }
            NumField(lb, { lb = it }, "Weight", "lb", Modifier.fillMaxWidth())
        } else {
            NumField(cm, { cm = it }, "Height", "cm", Modifier.fillMaxWidth())
            NumField(kg, { kg = it }, "Weight", "kg", Modifier.fillMaxWidth())
        }

        SectionTitle("Starting habit", Modifier.padding(top = 4.dp))
        NumField(habitual, { habitual = it }, "Typical caffeine per day before this app", "mg", Modifier.fillMaxWidth())
        Text(
            "Rough guess is fine. 0 if you rarely have caffeine, ~95 per cup of coffee, 150–300 per energy drink.",
            color = Aura.Muted,
            style = MaterialTheme.typography.bodySmall,
        )

        if (draft != null) {
            GlassCard(Modifier.fillMaxWidth(), glow = Aura.Cyan) {
                Text("YOUR NUMBERS", color = Aura.Muted, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(4.dp))
                val lean = CaffeineModel.leanMassKg(draft)
                Text(
                    "Est. lean mass: " + if (imperial) "${(lean * LB_PER_KG).roundToInt()} lb" else "${lean.roundToInt()} kg",
                    color = Aura.Text,
                )
                Text("Limit with zero tolerance: ${mg(CaffeineModel.baseMg(draft))}/day", color = Aura.Text)
                Text("Highest your limit can grow: ${mg(CaffeineModel.ceilingMg(draft))}/day", color = Aura.Text)
            }
        }

        AuraButton(
            if (saved) "Saved ✓" else if (onboarding) "Start tracking" else "Save profile",
            modifier = Modifier.fillMaxWidth(),
            enabled = draft != null,
        ) {
            draft?.let { store.saveProfile(it); saved = true }
        }

        Text(
            "Estimates only, not medical advice. The limit never goes above 400 mg/day, the FDA and EFSA " +
                "guidance for healthy adults. Aim lower if you're pregnant, under 18, on medication, or have " +
                "heart or anxiety issues. Tolerance blunts the buzz, but it doesn't fully protect your heart or sleep.",
            color = Aura.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun NumField(value: String, onChange: (String) -> Unit, label: String, suffix: String, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { s -> onChange(s.filter { it.isDigit() || it == '.' }) },
        label = { Text(label) },
        suffix = { Text(suffix) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier,
    )
}
