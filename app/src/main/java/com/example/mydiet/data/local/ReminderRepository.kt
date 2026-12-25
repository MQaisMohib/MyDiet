package com.example.mydiet.data.local

import com.example.mydiet.data.model.ReminderSetting
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ReminderRepository {

    private val _reminders = MutableStateFlow<List<ReminderSetting>>(
        listOf(
            ReminderSetting("r1", "Breakfast Reminder", "Around 8:00 AM", "08:00 AM", isEnabled = true),
            ReminderSetting("r2", "Lunch Reminder", "Around 1:00 PM", "01:00 PM", isEnabled = true),
            ReminderSetting("r3", "Dinner Reminder", "Around 8:00 PM", "08:00 PM", isEnabled = true),
            ReminderSetting("r4", "Water Intake Reminder", "Every 2 hours", "Hourly", isEnabled = true)
        )
    )

    val reminders: StateFlow<List<ReminderSetting>> = _reminders.asStateFlow()

    fun toggleReminder(id: String) {
        _reminders.value = _reminders.value.map {
            if (it.id == id) it.copy(isEnabled = !it.isEnabled) else it
        }
    }
}
