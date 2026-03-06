package com.example.islamicapp.ui.calendar

import android.app.Application
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

data class ReligiousDay(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val name: String,
    val description: String,
    val type: String
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {

    private val _religiousDays = MutableStateFlow<List<ReligiousDay>>(emptyList())
    
    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth

    val upcomingDays: StateFlow<List<ReligiousDayUiModel>> = _religiousDays
        .combine(_currentMonth) { days, _ -> 
            val today = LocalDate.now()
            days.filter { !it.endDate.isBefore(today) }
                .sortedBy { it.startDate }
                .map { day -> 
                    mapToUiModel(day, today)
                }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentMonthReligiousDays: StateFlow<List<ReligiousDay>> = _religiousDays
        .combine(_currentMonth) { days, month ->
            days.filter { 
                (it.startDate.year == month.year && it.startDate.monthValue == month.monthValue) ||
                (it.endDate.year == month.year && it.endDate.monthValue == month.monthValue)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadReligiousDays()
    }

    private fun loadReligiousDays() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>().applicationContext
                val jsonString = context.assets.open("religious_days.json").bufferedReader().use { it.readText() }
                val jsonArray = JSONArray(jsonString)
                val list = mutableListOf<ReligiousDay>()
                
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(
                        ReligiousDay(
                            startDate = LocalDate.parse(obj.getString("startDate")),
                            endDate = LocalDate.parse(obj.getString("endDate")),
                            name = obj.getString("name"),
                            description = obj.getString("description"),
                            type = obj.getString("type")
                        )
                    )
                }
                _religiousDays.value = list
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setMonth(yearMonth: YearMonth) {
        _currentMonth.value = yearMonth
    }

    private fun mapToUiModel(day: ReligiousDay, today: LocalDate): ReligiousDayUiModel {
        val formatter = DateTimeFormatter.ofPattern("d MMMM", Locale("tr", "TR"))
        val dateText = if (day.startDate == day.endDate) {
            day.startDate.format(formatter)
        } else {
            "${day.startDate.dayOfMonth} - ${day.endDate.format(formatter)}"
        }
        
        val dayName = day.startDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("tr", "TR")).uppercase(Locale("tr", "TR"))
        
        val icon = when (day.type) {
            "KANDIL" -> Icons.Default.StarHalf
            "BAYRAM" -> Icons.Default.Celebration
            "ARIFE" -> Icons.Default.WbSunny
            "RAMAZAN" -> Icons.Default.Bedtime
            "YILBASI" -> Icons.Default.Event
            else -> Icons.Default.Info
        }

        val isActive = day.startDate.isEqual(today) || (day.startDate.isBefore(today) && !day.endDate.isBefore(today))

        return ReligiousDayUiModel(
            title = day.name,
            subtitle = day.description,
            date = dateText,
            dayName = dayName,
            icon = icon,
            isActive = isActive
        )
    }
}
