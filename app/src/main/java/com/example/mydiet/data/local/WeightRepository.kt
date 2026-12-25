package com.example.mydiet.data.local

import com.example.mydiet.data.model.WeightLogEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WeightRepository {

    private val _entries = MutableStateFlow<List<WeightLogEntry>>(
        listOf(
            WeightLogEntry(loggedDate = "2026-12-10", weightKg = 72.0),
            WeightLogEntry(loggedDate = "2026-12-12", weightKg = 71.5),
            WeightLogEntry(loggedDate = "2026-12-14", weightKg = 71.0),
            WeightLogEntry(loggedDate = "2026-12-16", weightKg = 70.4),
            WeightLogEntry(loggedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()), weightKg = 70.0)
        )
    )

    val entries: StateFlow<List<WeightLogEntry>> = _entries.asStateFlow()

    fun addWeight(weightKg: Double): String? {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val latest = _entries.value.maxByOrNull { it.timestamp }

        var warningMessage: String? = null
        if (latest != null && Math.abs(weightKg - latest.weightKg) > 3.0) {
            warningMessage = "Notice: Your weight changed by more than 3.0 kg since last entry (${latest.weightKg} kg -> $weightKg kg). Please confirm your entry."
        }

        val newEntries = _entries.value.filterNot { it.loggedDate == todayStr } + WeightLogEntry(
            loggedDate = todayStr,
            weightKg = weightKg
        )
        _entries.value = newEntries.sortedBy { it.loggedDate }
        return warningMessage
    }

    fun clearAll() {
        _entries.value = emptyList()
    }
}
