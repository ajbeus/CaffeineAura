package com.caffeineaura.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.json.JSONObject

enum class Sex { MALE, FEMALE }

data class Profile(
    val heightCm: Double,
    val weightKg: Double,
    val sex: Sex,
    /** Typical daily caffeine before using the app; seeds tolerance for days with no logs. */
    val habitualMg: Double,
    val imperial: Boolean,
)

data class Entry(val id: Long, val time: Long, val label: String, val mg: Double)

/** Tiny persistence layer: SharedPreferences + JSON, exposed as Compose state. */
class AppStore(context: Context) {
    private val prefs = context.getSharedPreferences("caffeine_aura", Context.MODE_PRIVATE)

    var profile by mutableStateOf(loadProfile())
        private set

    val entries = mutableStateListOf<Entry>()

    init {
        entries.addAll(loadEntries())
    }

    fun saveProfile(p: Profile) {
        profile = p
        val o = JSONObject()
            .put("heightCm", p.heightCm)
            .put("weightKg", p.weightKg)
            .put("sex", p.sex.name)
            .put("habitualMg", p.habitualMg)
            .put("imperial", p.imperial)
        prefs.edit().putString("profile", o.toString()).apply()
    }

    fun add(e: Entry) {
        entries.add(e)
        persistEntries()
    }

    fun delete(id: Long) {
        entries.removeAll { it.id == id }
        persistEntries()
    }

    private fun persistEntries() {
        val arr = JSONArray()
        entries.forEach {
            arr.put(
                JSONObject().put("id", it.id).put("time", it.time).put("label", it.label).put("mg", it.mg)
            )
        }
        prefs.edit().putString("entries", arr.toString()).apply()
    }

    private fun loadProfile(): Profile? = try {
        prefs.getString("profile", null)?.let {
            val o = JSONObject(it)
            Profile(
                heightCm = o.getDouble("heightCm"),
                weightKg = o.getDouble("weightKg"),
                sex = Sex.valueOf(o.getString("sex")),
                habitualMg = o.optDouble("habitualMg", 0.0),
                imperial = o.optBoolean("imperial", true),
            )
        }
    } catch (_: Exception) {
        null
    }

    private fun loadEntries(): List<Entry> {
        val raw = prefs.getString("entries", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull {
                val o = arr.optJSONObject(it) ?: return@mapNotNull null
                val mg = o.optDouble("mg", Double.NaN)
                // Skip anything malformed or nonsensical instead of failing the whole load.
                if (!mg.isFinite() || mg <= 0 || mg > 10_000) return@mapNotNull null
                Entry(o.getLong("id"), o.getLong("time"), o.optString("label", "Caffeine").take(80), mg)
            }
        } catch (_: Exception) {
            // Keep the unreadable data instead of letting the next save overwrite it.
            prefs.edit().putString("entries_unreadable_${System.currentTimeMillis()}", raw).apply()
            emptyList()
        }
    }
}
