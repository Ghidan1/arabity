package com.ahmed.arabity.data

import java.util.Calendar
import kotlin.math.max

/**
 * Pure fuel / cost / range math, computed from the fill-up log.
 *
 * Consumption uses the classic full-to-full method: between two consecutive
 * FULL fill-ups, the litres poured at the second one are exactly what the
 * car burned over the kilometres driven since the first one.
 */
data class ConsumptionSegment(
    val fillUp: FillUp,
    val km: Double,
    val kmPerLiter: Double,
)

data class FuelStats(
    val avgKmPerLiter: Double?,
    val bestKmPerLiter: Double?,
    val lastKmPerLiter: Double?,
    val costPerKm: Double?,
    val spentThisMonth: Double,
    val spentTotal: Double,
    val totalKm: Double,
    val fuelLeftLiters: Double?,
    val rangeKm: Double?,
    val fuelFraction: Double?,
    val segmentsByFillUpId: Map<String, ConsumptionSegment>,
)

fun computeStats(
    profile: CarProfile,
    fillUps: List<FillUp>,
    nowMillis: Long = System.currentTimeMillis(),
): FuelStats {
    val sorted = fillUps.sortedWith(
        compareBy<FillUp> { it.odometerKm }.thenBy { it.dateMillis },
    )
    val segments = mutableListOf<ConsumptionSegment>()
    val byId = mutableMapOf<String, ConsumptionSegment>()
    for (i in 1 until sorted.size) {
        val prev = sorted[i - 1]
        val cur = sorted[i]
        if (cur.isFull && prev.isFull) {
            val km = cur.odometerKm - prev.odometerKm
            if (km > 0 && cur.liters > 0) {
                val seg = ConsumptionSegment(cur, km, km / cur.liters)
                segments.add(seg)
                byId[cur.id] = seg
            }
        }
    }
    val avg = segments.map { it.kmPerLiter }.average().takeIf { segments.isNotEmpty() }
    val best = segments.maxOfOrNull { it.kmPerLiter }
    val last = segments.lastOrNull()?.kmPerLiter

    val spentTotal = fillUps.sumOf { it.totalPrice }
    val totalKm = if (sorted.size >= 2) {
        max(0.0, sorted.last().odometerKm - sorted.first().odometerKm)
    } else {
        0.0
    }
    val costPerKm = if (totalKm > 0) spentTotal / totalKm else null

    val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val spentThisMonth = fillUps.sumOf { f ->
        val c = Calendar.getInstance().apply { timeInMillis = f.dateMillis }
        if (c.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
            c.get(Calendar.MONTH) == nowCal.get(Calendar.MONTH)
        ) {
            f.totalPrice
        } else {
            0.0
        }
    }

    // Remaining fuel: from the last FULL fill-up, add any partial fill-ups
    // after it, subtract what was burned since (km driven / average).
    var fuelLeft: Double? = null
    var range: Double? = null
    var fraction: Double? = null
    val lastFullIndex = sorted.indexOfLast { it.isFull }
    if (lastFullIndex >= 0 && avg != null && avg > 0 && profile.tankLiters > 0) {
        val lastFull = sorted[lastFullIndex]
        val litersAfter = sorted.subList(lastFullIndex + 1, sorted.size).sumOf { it.liters }
        val kmSince = max(0.0, profile.odometerKm - lastFull.odometerKm)
        val burned = kmSince / avg
        val left = (lastFull.liters + litersAfter - burned)
            .coerceIn(0.0, profile.tankLiters)
        fuelLeft = left
        range = left * avg
        fraction = left / profile.tankLiters
    }

    return FuelStats(
        avgKmPerLiter = avg,
        bestKmPerLiter = best,
        lastKmPerLiter = last,
        costPerKm = costPerKm,
        spentThisMonth = spentThisMonth,
        spentTotal = spentTotal,
        totalKm = totalKm,
        fuelLeftLiters = fuelLeft,
        rangeKm = range,
        fuelFraction = fraction,
        segmentsByFillUpId = byId,
    )
}

/** How soon a maintenance item is due, in km and/or days. */
data class MaintenanceDue(
    val item: MaintenanceItem,
    val kmLeft: Int?,
    val daysLeft: Int?,
    val isOverdue: Boolean,
    /** 0..1 progress toward the km due date (1 = due now). Null when no km interval. */
    val kmProgress: Float?,
)

fun computeMaintenanceDue(
    item: MaintenanceItem,
    currentOdo: Double,
    nowMillis: Long = System.currentTimeMillis(),
): MaintenanceDue {
    val kmLeft = if (item.intervalKm > 0 && item.lastDoneOdo >= 0) {
        ((item.lastDoneOdo + item.intervalKm) - currentOdo).toInt()
    } else {
        null
    }
    val daysLeft = if (item.intervalDays > 0 && item.lastDoneDateMillis > 0) {
        val due = item.lastDoneDateMillis +
            item.intervalDays.toLong() * 24L * 60L * 60L * 1000L
        ((due - nowMillis) / (24L * 60L * 60L * 1000L)).toInt()
    } else {
        null
    }
    val overdue = (kmLeft != null && kmLeft <= 0) || (daysLeft != null && daysLeft <= 0)
    val kmProgress = if (item.intervalKm > 0 && kmLeft != null) {
        (1f - kmLeft.toFloat() / item.intervalKm.toFloat()).coerceIn(0f, 1f)
    } else {
        null
    }
    return MaintenanceDue(item, kmLeft, daysLeft, overdue, kmProgress)
}

/** Default maintenance presets, counted from the current odometer / today. */
fun defaultMaintenance(currentOdo: Double, nowMillis: Long): List<MaintenanceItem> {
    fun item(name: String, km: Int, days: Int) = MaintenanceItem(
        id = MaintenanceItem.newId(),
        name = name,
        intervalKm = km,
        intervalDays = days,
        lastDoneOdo = currentOdo,
        lastDoneDateMillis = nowMillis,
    )
    return listOf(
        item("زيت المحرك", 5000, 180),
        item("فلتر الهواء", 10000, 365),
        item("فلتر البنزين", 20000, 365),
        item("البوجيهات", 20000, 365),
        item("تيل الفرامل", 30000, 0),
        item("سير الكاتينة", 60000, 0),
        item("فلتر التكييف", 15000, 365),
        item("مياه الردياتير", 40000, 730),
    )
}
