package com.ahmed.arabity.data

import org.json.JSONObject
import java.util.UUID

/** The user's car — generic, not tied to any model. Single profile for v1. */
data class CarProfile(
    val nickname: String,
    val tankLiters: Double,
    val odometerKm: Double,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("nickname", nickname)
        put("tankLiters", tankLiters)
        put("odometerKm", odometerKm)
    }

    companion object {
        fun fromJson(o: JSONObject): CarProfile = CarProfile(
            nickname = o.optString("nickname", "عربيتي"),
            tankLiters = o.optDouble("tankLiters", 45.0),
            odometerKm = o.optDouble("odometerKm", 0.0),
        )
    }
}

/** One fuel fill-up, logged by the user. */
data class FillUp(
    val id: String,
    val dateMillis: Long,
    val odometerKm: Double,
    val liters: Double,
    val totalPrice: Double,
    val isFull: Boolean,
    val station: String,
) {
    val pricePerLiter: Double get() = if (liters > 0) totalPrice / liters else 0.0

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("dateMillis", dateMillis)
        put("odometerKm", odometerKm)
        put("liters", liters)
        put("totalPrice", totalPrice)
        put("isFull", isFull)
        put("station", station)
    }

    companion object {
        fun newId(): String = UUID.randomUUID().toString()

        fun fromJson(o: JSONObject): FillUp = FillUp(
            id = o.optString("id", newId()),
            dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
            odometerKm = o.optDouble("odometerKm", 0.0),
            liters = o.optDouble("liters", 0.0),
            totalPrice = o.optDouble("totalPrice", 0.0),
            isFull = o.optBoolean("isFull", true),
            station = o.optString("station", ""),
        )
    }
}

/** One maintenance item with its service interval. */
data class MaintenanceItem(
    val id: String,
    val name: String,
    val intervalKm: Int,
    val intervalDays: Int,
    val lastDoneOdo: Double,
    val lastDoneDateMillis: Long,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("intervalKm", intervalKm)
        put("intervalDays", intervalDays)
        put("lastDoneOdo", lastDoneOdo)
        put("lastDoneDateMillis", lastDoneDateMillis)
    }

    companion object {
        fun newId(): String = UUID.randomUUID().toString()

        fun fromJson(o: JSONObject): MaintenanceItem = MaintenanceItem(
            id = o.optString("id", newId()),
            name = o.optString("name", ""),
            intervalKm = o.optInt("intervalKm", 0),
            intervalDays = o.optInt("intervalDays", 0),
            lastDoneOdo = o.optDouble("lastDoneOdo", -1.0),
            lastDoneDateMillis = o.optLong("lastDoneDateMillis", 0L),
        )
    }
}
