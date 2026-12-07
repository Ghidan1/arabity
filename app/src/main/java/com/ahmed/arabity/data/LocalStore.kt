package com.ahmed.arabity.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * On-device persistence (SharedPreferences + JSON). No server, no network.
 * - Car profile (single, editable).
 * - Fill-ups as a JSON array.
 * - Maintenance items as a JSON array.
 */
class LocalStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("arabity", Context.MODE_PRIVATE)

    fun loadProfile(): CarProfile? {
        val raw = prefs.getString("profile", null) ?: return null
        return try {
            CarProfile.fromJson(org.json.JSONObject(raw))
        } catch (e: Exception) {
            null
        }
    }

    fun saveProfile(profile: CarProfile) {
        prefs.edit().putString("profile", profile.toJson().toString()).apply()
    }

    fun loadFillUps(): List<FillUp> {
        val raw = prefs.getString("fill_ups", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i -> FillUp.fromJson(arr.getJSONObject(i)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveFillUps(list: List<FillUp>) {
        val arr = JSONArray()
        for (f in list) arr.put(f.toJson())
        prefs.edit().putString("fill_ups", arr.toString()).apply()
    }

    fun loadMaintenance(): List<MaintenanceItem> {
        val raw = prefs.getString("maintenance", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i -> MaintenanceItem.fromJson(arr.getJSONObject(i)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveMaintenance(list: List<MaintenanceItem>) {
        val arr = JSONArray()
        for (m in list) arr.put(m.toJson())
        prefs.edit().putString("maintenance", arr.toString()).apply()
    }
}
