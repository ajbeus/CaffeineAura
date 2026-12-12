package com.caffeineaura.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.pow

/**
 * How the "comfort limit" works:
 *
 *  - Base limit (no tolerance): 3 mg per kg of estimated lean body mass. Lean mass comes
 *    from height, weight and sex (Boer formula), so all three profile fields matter.
 *  - Ceiling: the lower of 400 mg/day (FDA / EFSA guidance for healthy adults) and
 *    5.7 mg per kg of body weight (the per-kg figure EFSA's 400 mg is based on).
 *    Tolerance never pushes the limit past this.
 *  - Tolerance: a weighted average of your daily intake over the past 4 weeks, with
 *    recent days counting most (weight halves every 5 days). Regular use builds it up;
 *    days off let it fade, like real caffeine tolerance.
 *  - Limit = base + (ceiling - base) * tolerance, where tolerance = avg / ceiling.
 *    Consistently drinking up to your limit moves it toward the ceiling over a couple of weeks.
 */
object CaffeineModel {
    const val HALF_LIFE_HOURS = 5.0
    const val HARD_CAP_MG = 1600.0
    const val SLEEP_THRESHOLD_MG = 50.0
    private const val LOOKBACK_DAYS = 28
    private const val TOLERANCE_HALF_LIFE_DAYS = 5.0

    data class Snapshot(
        val today: LocalDate,
        val todayMg: Double,
        val limitMg: Double,
        val baseMg: Double,
        val ceilingMg: Double,
        val tolerance: Double,
        val avgDailyMg: Double,
        val inSystemMg: Double,
        val sleepReadyAt: Long?,
    )

    private val zone: ZoneId get() = ZoneId.systemDefault()

    fun dateOf(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun leanMassKg(p: Profile): Double {
        val lbm = when (p.sex) {
            Sex.MALE -> 0.407 * p.weightKg + 0.267 * p.heightCm - 19.2
            Sex.FEMALE -> 0.252 * p.weightKg + 0.473 * p.heightCm - 48.3
        }
        return lbm.coerceIn(p.weightKg * 0.5, p.weightKg * 0.95)
    }

    fun ceilingMg(p: Profile): Double = min(HARD_CAP_MG, 5.7 * p.weightKg)

    fun baseMg(p: Profile): Double = min(3.0 * leanMassKg(p), ceilingMg(p))

    fun toleranceLabel(t: Double): String = when {
        t < 0.15 -> "Fresh"
        t < 0.40 -> "Casual"
        t < 0.65 -> "Regular"
        t < 0.85 -> "Seasoned"
        else -> "Maxed out"
    }

    /** Daily totals for the last [days] days, oldest first, today last. */
    fun dailyTotals(entries: List<Entry>, days: Int, now: Long): List<Pair<LocalDate, Double>> {
        val today = dateOf(now)
        val byDay = entries.groupBy { dateOf(it.time) }.mapValues { (_, l) -> l.sumOf { it.mg } }
        return (days - 1 downTo 0).map { i ->
            val d = today.minusDays(i.toLong())
            d to (byDay[d] ?: 0.0)
        }
    }

    fun snapshot(p: Profile, entries: List<Entry>, now: Long): Snapshot {
        val today = dateOf(now)
        val byDay = entries.groupBy { dateOf(it.time) }.mapValues { (_, l) -> l.sumOf { it.mg } }
        val firstDay = entries.minOfOrNull { it.time }?.let(::dateOf)

        var wSum = 0.0
        var vSum = 0.0
        for (d in 1..LOOKBACK_DAYS) {
            val date = today.minusDays(d.toLong())
            val v = if (firstDay == null || date.isBefore(firstDay)) p.habitualMg else byDay[date] ?: 0.0
            val w = 0.5.pow((d - 1) / TOLERANCE_HALF_LIFE_DAYS)
            wSum += w
            vSum += w * v
        }
        val avg = vSum / wSum

        val ceiling = ceilingMg(p)
        val base = baseMg(p)
        val tolerance = (avg / ceiling).coerceIn(0.0, 1.0)
        val limit = base + (ceiling - base) * tolerance

        val hourMs = 3_600_000.0
        val inSystem = entries
            .filter { it.time <= now && now - it.time < 48 * hourMs }
            .sumOf { it.mg * 0.5.pow((now - it.time) / hourMs / HALF_LIFE_HOURS) }
        val sleepReadyAt = if (inSystem > SLEEP_THRESHOLD_MG) {
            val hours = HALF_LIFE_HOURS * ln(inSystem / SLEEP_THRESHOLD_MG) / ln(2.0)
            now + (hours * hourMs).toLong()
        } else null

        return Snapshot(
            today = today,
            todayMg = byDay[today] ?: 0.0,
            limitMg = limit,
            baseMg = base,
            ceilingMg = ceiling,
            tolerance = tolerance,
            avgDailyMg = avg,
            inSystemMg = inSystem,
            sleepReadyAt = sleepReadyAt,
        )
    }
}
