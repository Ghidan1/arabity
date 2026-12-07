@file:OptIn(ExperimentalMaterial3Api::class)

package com.ahmed.arabity.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.ahmed.arabity.ArabityViewModel
import com.ahmed.arabity.Screen
import com.ahmed.arabity.data.CarProfile
import com.ahmed.arabity.data.FillUp
import com.ahmed.arabity.data.MaintenanceDue
import com.ahmed.arabity.data.MaintenanceItem
import com.ahmed.arabity.data.computeMaintenanceDue
import com.ahmed.arabity.data.computeStats
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ---------- helpers ----------

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(millis))

fun startOfDay(millis: Long): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = millis
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

/** Parses decimals typed with Arabic-Indic digits or a comma as well. */
fun parseDecimal(text: String): Double? {
    val western = text.trim().map { c ->
        when (c) {
            '٠' -> '0'; '١' -> '1'; '٢' -> '2'; '٣' -> '3'; '٤' -> '4'
            '٥' -> '5'; '٦' -> '6'; '٧' -> '7'; '٨' -> '8'; '٩' -> '9'
            '٫' -> '.'; ',' -> '.'; else -> c
        }
    }.joinToString("")
    return western.toDoubleOrNull()
}

fun parseInt(text: String): Int? = parseDecimal(text)?.toInt()

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalPalette.current.amber,
    unfocusedBorderColor = LocalPalette.current.border,
    focusedLabelColor = LocalPalette.current.amber,
    unfocusedLabelColor = LocalPalette.current.muted,
    focusedTextColor = LocalPalette.current.text,
    unfocusedTextColor = LocalPalette.current.text,
    cursorColor = LocalPalette.current.amber,
)

@Composable
private fun SectionTitle(text: String) {
    val palette = LocalPalette.current
    Text(
        text = text,
        color = palette.text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 10.dp),
    )
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = label, color = palette.muted, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    color = palette.text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (unit.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        color = palette.amber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Chip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(text = text, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ---------- fill-up row ----------

@Composable
private fun FillUpRow(
    fillUp: FillUp,
    segmentKmPerLiter: Double?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalPalette.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable { onEdit() },
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.amber.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.LocalGasStation,
                        contentDescription = null,
                        tint = palette.amber,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatDate(fillUp.dateMillis),
                        color = palette.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (fillUp.station.isBlank()) "بدون اسم محطة" else fillUp.station,
                        color = palette.muted,
                        fontSize = 13.sp,
                    )
                }
                Text(
                    text = "${formatMoney(fillUp.totalPrice)} ج",
                    color = palette.amber,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Chip("${formatNumber(fillUp.liters, 1)} لتر", palette.text)
                Chip("${formatNumber(fillUp.pricePerLiter, 2)} ج/لتر", palette.muted)
                Chip("${formatNumber(fillUp.odometerKm, 0)} كم", palette.muted)
                if (fillUp.isFull) Chip("كاملة", palette.green) else Chip("جزئية", palette.blue)
                segmentKmPerLiter?.let {
                    Chip("${formatNumber(it, 1)} كم/لتر", palette.amber)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "تعديل", tint = palette.muted, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = palette.red, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// ---------- maintenance row ----------

private fun dueText(due: MaintenanceDue): String {
    val parts = mutableListOf<String>()
    due.kmLeft?.let {
        parts += if (it <= 0) "فات موعد الكيلومترات" else "متبقي ${formatNumber(it.toDouble(), 0)} كم"
    }
    due.daysLeft?.let {
        parts += if (it <= 0) "فات موعد التاريخ" else "متبقي $it يوم"
    }
    if (parts.isEmpty()) return "من غير موعد محدد"
    return parts.joinToString(" • ")
}

@Composable
private fun MaintenanceRow(
    due: MaintenanceDue,
    onDone: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalPalette.current
    val progress = due.kmProgress ?: run {
        val item = due.item
        if (item.intervalDays > 0 && due.daysLeft != null) {
            (1f - due.daysLeft.toFloat() / item.intervalDays.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (due.isOverdue) palette.red.copy(alpha = 0.16f)
                            else palette.amber.copy(alpha = 0.16f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (due.isOverdue) Icons.Filled.WarningAmber else Icons.Filled.Build,
                        contentDescription = null,
                        tint = if (due.isOverdue) palette.red else palette.amber,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = due.item.name,
                        color = palette.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = dueText(due),
                        color = if (due.isOverdue) palette.red else palette.muted,
                        fontSize = 13.sp,
                        fontWeight = if (due.isOverdue) FontWeight.Bold else FontWeight.Normal,
                    )
                }
                if (due.isOverdue) Chip("فات موعدها", palette.red)
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (due.isOverdue) palette.red else palette.amber,
                trackColor = palette.border,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDone,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.amber,
                        contentColor = Color(0xFF14161A),
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تمت الصيانة", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("تعديل", color = palette.text)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = palette.red)
                }
            }
        }
    }
}

// ---------- home ----------

@Composable
fun HomeScreen(vm: ArabityViewModel) {
    val palette = LocalPalette.current
    val profile = vm.profile ?: return
    val fillUps = vm.fillUps
    val stats = remember(profile, fillUps) { computeStats(profile, fillUps) }
    val dues = remember(vm.maintenance, profile) {
        vm.maintenance.map { computeMaintenanceDue(it, profile.odometerKm) }
    }
    val nearest = remember(dues) {
        dues.sortedWith(
            compareBy<MaintenanceDue>({ !it.isOverdue }, { it.kmLeft ?: Int.MAX_VALUE }, { it.daysLeft ?: Int.MAX_VALUE }),
        ).firstOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // Header: car identity.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.amber.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.DirectionsCar,
                    contentDescription = null,
                    tint = palette.amber,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.nickname,
                    color = palette.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "العداد: ${formatNumber(profile.odometerKm, 0)} كم",
                    color = palette.muted,
                    fontSize = 14.sp,
                )
            }
            IconButton(onClick = { vm.screen = Screen.PROFILE }) {
                Icon(Icons.Filled.Settings, contentDescription = "بيانات العربية", tint = palette.muted)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hero gauge card.
        Card(
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FuelGauge(
                    fraction = stats.fuelFraction?.toFloat(),
                    rangeKm = stats.rangeKm,
                    fuelLeftLiters = stats.fuelLeftLiters,
                    tankLiters = profile.tankLiters,
                )
                if (stats.avgKmPerLiter == null) {
                    Text(
                        text = "سجّل تفويلتين كاملتين عشان نحسب استهلاكك الحقيقي والمدى المتبقي",
                        color = palette.muted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    )
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Chip("المتوسط ${formatNumber(stats.avgKmPerLiter, 1)} كم/لتر", palette.amber)
                        stats.bestKmPerLiter?.let {
                            Chip("الأفضل ${formatNumber(it, 1)}", palette.green)
                        }
                        stats.lastKmPerLiter?.let {
                            Chip("آخر تفويلة ${formatNumber(it, 1)}", palette.text)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Stats grid.
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                label = "متوسط الاستهلاك",
                value = stats.avgKmPerLiter?.let { formatNumber(it, 1) } ?: "—",
                unit = "كم/لتر",
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "تكلفة الكيلو",
                value = stats.costPerKm?.let { formatNumber(it, 2) } ?: "—",
                unit = "جنيه/كم",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard(
                label = "مصروف البنزين الشهر ده",
                value = formatMoney(stats.spentThisMonth),
                unit = "جنيه",
                modifier = Modifier.weight(1f),
            )
            StatCard(
                label = "إجمالي المصروف",
                value = formatMoney(stats.spentTotal),
                unit = "جنيه",
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Big add fill-up button.
        Button(
            onClick = { vm.showAddFillUp = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.amber,
                contentColor = Color(0xFF14161A),
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("تفويلة جديدة", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }

        // Next maintenance.
        nearest?.let { due ->
            Spacer(modifier = Modifier.height(20.dp))
            SectionTitle("الصيانة الجاية")
            MaintenanceRow(
                due = due,
                onDone = { vm.markMaintenanceDone(due.item) },
                onEdit = { vm.editingMaintenance = due.item },
                onDelete = { vm.maintenanceToDelete = due.item },
            )
            TextButton(onClick = { vm.screen = Screen.MAINTENANCE }) {
                Text("عرض كل الصيانات", color = palette.amber, fontWeight = FontWeight.Bold)
            }
        }

        // Recent fill-ups.
        if (fillUps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            SectionTitle("آخر التفويلات")
            val recent = fillUps.sortedByDescending { it.dateMillis }.take(3)
            for (f in recent) {
                FillUpRow(
                    fillUp = f,
                    segmentKmPerLiter = stats.segmentsByFillUpId[f.id]?.kmPerLiter,
                    onEdit = { vm.editingFillUp = f },
                    onDelete = { vm.fillUpToDelete = f },
                )
            }
            TextButton(onClick = { vm.screen = Screen.HISTORY }) {
                Text("عرض كل السجل", color = palette.amber, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ---------- history ----------

@Composable
fun HistoryScreen(vm: ArabityViewModel) {
    val palette = LocalPalette.current
    val stats = remember(vm.profile, vm.fillUps) {
        vm.profile?.let { computeStats(it, vm.fillUps) }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "سجل التفويلات",
            color = palette.text,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "${vm.fillUps.size} تفويلة مسجلة",
            color = palette.muted,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        if (vm.fillUps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.LocalGasStation,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(56.dp),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "لسه مفيش تفويلات",
                        color = palette.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "سجّل أول تفويلة من الرئيسية",
                        color = palette.muted,
                        fontSize = 14.sp,
                    )
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(
                    items = vm.fillUps.sortedByDescending { it.dateMillis },
                    key = { it.id },
                ) { f ->
                    FillUpRow(
                        fillUp = f,
                        segmentKmPerLiter = stats?.segmentsByFillUpId?.get(f.id)?.kmPerLiter,
                        onEdit = { vm.editingFillUp = f },
                        onDelete = { vm.fillUpToDelete = f },
                    )
                }
            }
        }
    }
}

// ---------- maintenance ----------

@Composable
fun MaintenanceScreen(vm: ArabityViewModel) {
    val palette = LocalPalette.current
    val odo = vm.profile?.odometerKm ?: 0.0
    val dues = remember(vm.maintenance, odo) {
        vm.maintenance.map { computeMaintenanceDue(it, odo) }
            .sortedWith(
                compareBy<MaintenanceDue>({ !it.isOverdue }, { it.kmLeft ?: Int.MAX_VALUE }, { it.daysLeft ?: Int.MAX_VALUE }),
            )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "الصيانة",
                    color = palette.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "مواعيد الصيانة حسب الكيلومترات والتاريخ",
                    color = palette.muted,
                    fontSize = 14.sp,
                )
            }
            Button(
                onClick = { vm.showAddMaintenance = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.amber,
                    contentColor = Color(0xFF14161A),
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("إضافة", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        if (dues.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "مفيش بنود صيانة — ضيف أول بند",
                    color = palette.muted,
                    fontSize = 15.sp,
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = dues, key = { it.item.id }) { due ->
                    MaintenanceRow(
                        due = due,
                        onDone = { vm.markMaintenanceDone(due.item) },
                        onEdit = { vm.editingMaintenance = due.item },
                        onDelete = { vm.maintenanceToDelete = due.item },
                    )
                }
            }
        }
    }
}

// ---------- profile ----------

@Composable
fun ProfileScreen(vm: ArabityViewModel, isSetup: Boolean) {
    val palette = LocalPalette.current
    val existing = vm.profile
    var nickname by remember { mutableStateOf(existing?.nickname ?: "") }
    var tankText by remember {
        mutableStateOf(existing?.tankLiters?.let { if (it == it.toInt().toDouble()) it.toInt().toString() else it.toString() } ?: "")
    }
    var odoText by remember {
        mutableStateOf(existing?.odometerKm?.let { it.toInt().toString() } ?: "")
    }
    val tank = parseDecimal(tankText)
    val odo = parseDecimal(odoText)
    val valid = nickname.isNotBlank() && tank != null && tank > 0 && odo != null && odo >= 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        if (!isSetup) {
            IconButton(onClick = { vm.screen = Screen.HOME }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = palette.text)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(palette.amber.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = palette.amber,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isSetup) "عربيتي" else "بيانات العربية",
            color = palette.text,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = if (isSetup) {
                "عرّفنا على عربيتك الأول — اسمها وسعة التانك وقراءة العداد الحالية. تقدر تغيّرهم بعدين في أي وقت."
            } else {
                "عدّل بيانات عربيتك في أي وقت."
            },
            color = palette.muted,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text("اسم العربية (مثال: الجيتز)") },
            singleLine = true,
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = tankText,
            onValueChange = { tankText = it },
            label = { Text("سعة التانك (لتر)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
            value = odoText,
            onValueChange = { odoText = it },
            label = { Text("قراءة العداد الحالية (كم)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                vm.saveProfile(
                    CarProfile(
                        nickname = nickname.trim(),
                        tankLiters = tank ?: 45.0,
                        odometerKm = odo ?: 0.0,
                    ),
                )
            },
            enabled = valid,
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.amber,
                contentColor = Color(0xFF14161A),
                disabledContainerColor = palette.border,
                disabledContentColor = palette.muted,
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Text(
                if (isSetup) "حفظ وابدأ" else "حفظ",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "كل البيانات بتتحفظ على موبايلك بس — من غير إنترنت ولا حساب ولا إعلانات.",
            color = palette.muted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ---------- dialogs ----------

@Composable
fun AppDialogs(vm: ArabityViewModel) {
    if (vm.showAddFillUp) {
        AddFillUpDialog(vm = vm, existing = null, onClose = { vm.showAddFillUp = false })
    }
    vm.editingFillUp?.let { f ->
        AddFillUpDialog(vm = vm, existing = f, onClose = { vm.editingFillUp = null })
    }
    if (vm.showAddMaintenance) {
        MaintenanceDialog(vm = vm, existing = null, onClose = { vm.showAddMaintenance = false })
    }
    vm.editingMaintenance?.let { m ->
        MaintenanceDialog(vm = vm, existing = m, onClose = { vm.editingMaintenance = null })
    }
    vm.fillUpToDelete?.let { f ->
        AlertDialog(
            onDismissRequest = { vm.fillUpToDelete = null },
            title = { Text("حذف التفويلة؟", color = LocalPalette.current.text) },
            text = {
                Text(
                    "هتحذف تفويلة ${formatDate(f.dateMillis)} (${formatNumber(f.liters, 1)} لتر — ${formatMoney(f.totalPrice)} جنيه).",
                    color = LocalPalette.current.muted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { vm.deleteFillUp(f); vm.fillUpToDelete = null },
                ) { Text("حذف", color = LocalPalette.current.red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { vm.fillUpToDelete = null }) {
                    Text("إلغاء", color = LocalPalette.current.text)
                }
            },
            containerColor = LocalPalette.current.surface,
        )
    }
    vm.maintenanceToDelete?.let { m ->
        AlertDialog(
            onDismissRequest = { vm.maintenanceToDelete = null },
            title = { Text("حذف بند الصيانة؟", color = LocalPalette.current.text) },
            text = {
                Text(
                    "هتحذف بند «${m.name}» من قايمة الصيانة.",
                    color = LocalPalette.current.muted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { vm.deleteMaintenance(m); vm.maintenanceToDelete = null },
                ) { Text("حذف", color = LocalPalette.current.red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { vm.maintenanceToDelete = null }) {
                    Text("إلغاء", color = LocalPalette.current.text)
                }
            },
            containerColor = LocalPalette.current.surface,
        )
    }
}

@Composable
private fun DatePickerButton(dateMillis: Long, onPick: (Long) -> Unit) {
    val palette = LocalPalette.current
    var showPicker by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = { showPicker = true },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = palette.amber)
        Spacer(modifier = Modifier.width(8.dp))
        Text("التاريخ: ${formatDate(dateMillis)}", color = palette.text)
    }
    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { onPick(startOfDay(it)) }
                        showPicker = false
                    },
                ) { Text("تمام", color = palette.amber) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("إلغاء", color = palette.text)
                }
            },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun AddFillUpDialog(vm: ArabityViewModel, existing: FillUp?, onClose: () -> Unit) {
    val palette = LocalPalette.current
    key(existing?.id ?: "new") {
        var dateMillis by remember {
            mutableStateOf(existing?.dateMillis ?: startOfDay(System.currentTimeMillis()))
        }
        var odoText by remember {
            mutableStateOf(existing?.odometerKm?.toInt()?.toString() ?: "")
        }
        var litersText by remember {
            mutableStateOf(existing?.liters?.toString() ?: "")
        }
        var priceText by remember {
            mutableStateOf(existing?.totalPrice?.toInt()?.toString() ?: "")
        }
        var stationText by remember { mutableStateOf(existing?.station ?: "") }
        var isFull by remember { mutableStateOf(existing?.isFull ?: true) }

        val odo = parseDecimal(odoText)
        val liters = parseDecimal(litersText)
        val price = parseDecimal(priceText)
        val valid = odo != null && odo > 0 && liters != null && liters > 0 && price != null && price > 0
        val pricePerLiter = if (liters != null && liters > 0 && price != null) price / liters else null

        Dialog(onDismissRequest = onClose) {
            Card(
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                ) {
                    Text(
                        text = if (existing == null) "تفويلة جديدة" else "تعديل التفويلة",
                        color = palette.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    DatePickerButton(dateMillis = dateMillis, onPick = { dateMillis = it })
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = odoText,
                        onValueChange = { odoText = it },
                        label = { Text("قراءة العداد (كم)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = litersText,
                        onValueChange = { litersText = it },
                        label = { Text("عدد اللترات") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("السعر الإجمالي (جنيه)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    pricePerLiter?.let {
                        Text(
                            text = "سعر اللتر: ${formatNumber(it, 2)} جنيه",
                            color = palette.amber,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "تفويلة كاملة",
                            color = palette.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = isFull,
                            onCheckedChange = { isFull = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF14161A),
                                checkedTrackColor = palette.amber,
                                uncheckedThumbColor = palette.muted,
                                uncheckedTrackColor = palette.border,
                            ),
                        )
                    }
                    Text(
                        text = "التفويلة الكاملة هي اللي بنحسب منها الاستهلاك الحقيقي.",
                        color = palette.muted,
                        fontSize = 12.sp,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = stationText,
                        onValueChange = { stationText = it },
                        label = { Text("اسم المحطة (اختياري)") },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onClose,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("إلغاء", color = palette.text) }
                        Button(
                            onClick = {
                                val fillUp = FillUp(
                                    id = existing?.id ?: FillUp.newId(),
                                    dateMillis = dateMillis,
                                    odometerKm = odo ?: 0.0,
                                    liters = liters ?: 0.0,
                                    totalPrice = price ?: 0.0,
                                    isFull = isFull,
                                    station = stationText.trim(),
                                )
                                if (existing == null) vm.addFillUp(fillUp) else vm.updateFillUp(fillUp)
                                onClose()
                            },
                            enabled = valid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.amber,
                                contentColor = Color(0xFF14161A),
                                disabledContainerColor = palette.border,
                                disabledContentColor = palette.muted,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("حفظ", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaintenanceDialog(vm: ArabityViewModel, existing: MaintenanceItem?, onClose: () -> Unit) {
    val palette = LocalPalette.current
    key(existing?.id ?: "new") {
        var nameText by remember { mutableStateOf(existing?.name ?: "") }
        var intervalKmText by remember {
            mutableStateOf(existing?.intervalKm?.takeIf { it > 0 }?.toString() ?: "")
        }
        var intervalDaysText by remember {
            mutableStateOf(existing?.intervalDays?.takeIf { it > 0 }?.toString() ?: "")
        }
        var lastOdoText by remember {
            mutableStateOf(existing?.lastDoneOdo?.takeIf { it >= 0 }?.toInt()?.toString() ?: "")
        }
        var lastDateMillis by remember {
            mutableStateOf(existing?.lastDoneDateMillis?.takeIf { it > 0 } ?: startOfDay(System.currentTimeMillis()))
        }
        val intervalKm = parseInt(intervalKmText) ?: 0
        val intervalDays = parseInt(intervalDaysText) ?: 0
        val lastOdo = parseDecimal(lastOdoText)
        val valid = nameText.isNotBlank() && (intervalKm > 0 || intervalDays > 0) &&
            lastOdo != null && lastOdo >= 0

        Dialog(onDismissRequest = onClose) {
            Card(
                colors = CardDefaults.cardColors(containerColor = palette.surface),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                ) {
                    Text(
                        text = if (existing == null) "إضافة صيانة" else "تعديل الصيانة",
                        color = palette.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text("اسم الصيانة (مثال: زيت المحرك)") },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = intervalKmText,
                        onValueChange = { intervalKmText = it },
                        label = { Text("كل كام كيلو؟ (سيبها فاضية لو مفيش)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = intervalDaysText,
                        onValueChange = { intervalDaysText = it },
                        label = { Text("كل كام يوم؟ (سيبها فاضية لو مفيش)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = lastOdoText,
                        onValueChange = { lastOdoText = it },
                        label = { Text("عداد آخر مرة اتعملت (كم)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    DatePickerButton(dateMillis = lastDateMillis, onPick = { lastDateMillis = it })
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onClose,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("إلغاء", color = palette.text) }
                        Button(
                            onClick = {
                                val item = MaintenanceItem(
                                    id = existing?.id ?: MaintenanceItem.newId(),
                                    name = nameText.trim(),
                                    intervalKm = intervalKm,
                                    intervalDays = intervalDays,
                                    lastDoneOdo = lastOdo ?: 0.0,
                                    lastDoneDateMillis = lastDateMillis,
                                )
                                if (existing == null) vm.addMaintenance(item) else vm.updateMaintenance(item)
                                onClose()
                            },
                            enabled = valid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.amber,
                                contentColor = Color(0xFF14161A),
                                disabledContainerColor = palette.border,
                                disabledContentColor = palette.muted,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                        ) { Text("حفظ", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}
