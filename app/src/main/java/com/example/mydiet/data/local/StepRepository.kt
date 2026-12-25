package com.example.mydiet.data.local

import com.example.mydiet.data.model.StepLogEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StepRepository {

    private val todayStr: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val _stepEntries = MutableStateFlow<List<StepLogEntry>>(
        listOf(
            StepLogEntry(dateText = "2026-12-10", steps = 6420, source = "Health Connect"),
            StepLogEntry(dateText = "2026-12-11", steps = 7100, source = "Health Connect"),
            StepLogEntry(dateText = "2026-12-12", steps = 5890, source = "Recording API"),
            StepLogEntry(dateText = "2026-12-13", steps = 8400, source = "Health Connect"),
            StepLogEntry(dateText = "2026-12-14", steps = 4900, source = "Phone Sensor"),
            StepLogEntry(dateText = "2026-12-15", steps = 7650, source = "Health Connect"),
            StepLogEntry(dateText = todayStr, steps = 6840, source = "Health Connect")
        )
    )

    val stepEntries: StateFlow<List<StepLogEntry>> = _stepEntries.asStateFlow()

    fun updateTodaySteps(steps: Int, source: String = "Health Connect") {
        val filtered = _stepEntries.value.filterNot { it.dateText == todayStr }
        _stepEntries.value = (filtered + StepLogEntry(dateText = todayStr, steps = steps, source = source)).sortedBy { it.dateText }
    }

    fun getTodaySteps(): StepLogEntry {
        return _stepEntries.value.firstOrNull { it.dateText == todayStr }
            ?: StepLogEntry(dateText = todayStr, steps = 6840, source = "Health Connect")
    }
}
