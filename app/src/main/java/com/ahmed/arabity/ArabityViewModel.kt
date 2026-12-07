package com.ahmed.arabity

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.ahmed.arabity.data.CarProfile
import com.ahmed.arabity.data.FillUp
import com.ahmed.arabity.data.LocalStore
import com.ahmed.arabity.data.MaintenanceItem
import com.ahmed.arabity.data.defaultMaintenance

enum class Screen { HOME, HISTORY, MAINTENANCE, PROFILE }

class ArabityViewModel(app: Application) : AndroidViewModel(app) {
    private val store = LocalStore(app)

    var profile by mutableStateOf(store.loadProfile())
        private set
    var fillUps by mutableStateOf(store.loadFillUps())
        private set
    var maintenance by mutableStateOf(store.loadMaintenance())
        private set

    var screen by mutableStateOf(Screen.HOME)
    var showAddFillUp by mutableStateOf(false)
    var editingFillUp by mutableStateOf<FillUp?>(null)
    var showAddMaintenance by mutableStateOf(false)
    var editingMaintenance by mutableStateOf<MaintenanceItem?>(null)
    var fillUpToDelete by mutableStateOf<FillUp?>(null)
    var maintenanceToDelete by mutableStateOf<MaintenanceItem?>(null)

    init {
        if (maintenance.isEmpty()) {
            maintenance = defaultMaintenance(profile?.odometerKm ?: 0.0, System.currentTimeMillis())
            store.saveMaintenance(maintenance)
        }
    }

    fun saveProfile(p: CarProfile) {
        val first = profile == null
        profile = p
        store.saveProfile(p)
        if (first && maintenance.all { it.lastDoneOdo == 0.0 }) {
            // Presets were seeded before the odometer was known — rebase them.
            maintenance = maintenance.map { it.copy(lastDoneOdo = p.odometerKm) }
            store.saveMaintenance(maintenance)
        }
        screen = Screen.HOME
    }

    fun addFillUp(f: FillUp) {
        fillUps = (fillUps + f).sortedByDescending { it.dateMillis }
        store.saveFillUps(fillUps)
        profile?.let { p ->
            if (f.odometerKm > p.odometerKm) {
                profile = p.copy(odometerKm = f.odometerKm)
                store.saveProfile(profile!!)
            }
        }
    }

    fun updateFillUp(f: FillUp) {
        fillUps = fillUps.map { if (it.id == f.id) f else it }
        store.saveFillUps(fillUps)
    }

    fun deleteFillUp(f: FillUp) {
        fillUps = fillUps.filter { it.id != f.id }
        store.saveFillUps(fillUps)
    }

    fun markMaintenanceDone(item: MaintenanceItem) {
        val odo = profile?.odometerKm ?: item.lastDoneOdo
        maintenance = maintenance.map {
            if (it.id == item.id) {
                it.copy(lastDoneOdo = odo, lastDoneDateMillis = System.currentTimeMillis())
            } else {
                it
            }
        }
        store.saveMaintenance(maintenance)
    }

    fun addMaintenance(m: MaintenanceItem) {
        maintenance = maintenance + m
        store.saveMaintenance(maintenance)
    }

    fun updateMaintenance(m: MaintenanceItem) {
        maintenance = maintenance.map { if (it.id == m.id) m else it }
        store.saveMaintenance(maintenance)
    }

    fun deleteMaintenance(m: MaintenanceItem) {
        maintenance = maintenance.filter { it.id != m.id }
        store.saveMaintenance(maintenance)
    }
}
