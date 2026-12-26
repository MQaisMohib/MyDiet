package com.example.mydiet.data.local

import com.example.mydiet.data.model.FoodLogEntry
import com.example.mydiet.data.model.LogSource
import com.example.mydiet.data.model.MealType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FoodLogRepository {

    private val todayStr: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val _logs = MutableStateFlow<List<FoodLogEntry>>(
        listOf(
            FoodLogEntry(
                logDate = todayStr,
                mealType = MealType.BREAKFAST,
                name = "Omelette with Roti & Chai",
                portionText = "1 egg + 1 roti",
                kcal = 320,
                proteinGrams = 14,
                carbsGrams = 32,
                fatGrams = 12,
                source = LogSource.MANUAL
            ),
            FoodLogEntry(
                logDate = todayStr,
                mealType = MealType.LUNCH,
                name = "Chicken Karahi & Naan",
                portionText = "1 bowl + 1 naan",
                kcal = 640,
                proteinGrams = 37,
                carbsGrams = 65,
                fatGrams = 23,
                source = LogSource.PHOTO_AI,
                originalAiKcal = 650,
                originalAiProtein = 35,
                originalAiCarbs = 68,
                originalAiFat = 22
            )
        )
    )

    val logs: StateFlow<List<FoodLogEntry>> = _logs.asStateFlow()

    private val supabaseClient = com.example.mydiet.data.remote.SupabaseApiClient()

    fun getLogsForDate(dateStr: String): List<FoodLogEntry> {
        return _logs.value.filter { it.logDate == dateStr && !it.isDeleted }
    }

    fun addLog(entry: FoodLogEntry) {
        _logs.value = _logs.value + entry
        CoroutineScope(Dispatchers.IO).launch {
            runCatching { supabaseClient.insertRow("food_logs", entry) }
        }
    }

    fun updateLog(updatedEntry: FoodLogEntry) {
        _logs.value = _logs.value.map { log ->
            if (log.id == updatedEntry.id) {
                // version update: create soft replacement
                updatedEntry.copy(replacesId = log.id)
            } else {
                log
            }
        }
    }

    fun deleteLog(id: String) {
        _logs.value = _logs.value.map { log ->
            if (log.id == id) log.copy(isDeleted = true) else log
        }
    }

    fun clearAll() {
        _logs.value = emptyList()
    }
}
