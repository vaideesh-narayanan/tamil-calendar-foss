package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CalendarYearBundle
import com.example.data.FestivalFilter
import com.example.data.TamilCalendarDay
import com.example.data.TamilCalendarRepository
import com.example.data.ThemePreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

enum class MainTab {
    MONTH,
    FESTIVALS,
    SEARCH
}

sealed interface CalendarLoadState {
    data object Loading : CalendarLoadState
    data class Ready(val bundle: CalendarYearBundle) : CalendarLoadState
    data class Error(val message: String) : CalendarLoadState
}

data class CalendarUiState(
    val loadState: CalendarLoadState = CalendarLoadState.Loading,
    val activeTab: MainTab = MainTab.MONTH,
    val currentMonth: Int = 1,
    val todayIsoDate: String = "2027-01-01",
    val selectedIsoDate: String = "2027-01-01",
    val detailIsoDate: String? = null,
    val festivalFilter: FestivalFilter = FestivalFilter.ALL,
    val searchQuery: String = "",
    val monthDays: List<TamilCalendarDay> = emptyList(),
    val selectedDay: TamilCalendarDay? = null,
    val detailDay: TamilCalendarDay? = null,
    val canMovePrevDay: Boolean = false,
    val canMoveNextDay: Boolean = false,
    val filteredFestivals: List<TamilCalendarDay> = emptyList(),
    val searchResults: List<TamilCalendarDay> = emptyList(),
    val showSolarYearSheet: Boolean = false,
    val solarYearTransition: com.example.data.SolarYearTransition? = null,
    val tamilMonthStarts: List<com.example.data.TamilMonthStartInfo> = emptyList(),
    val locationLabel: String = "தர்மபுரி, தமிழ்நாடு",
    val calculationMethod: String = "திருக்கணித பஞ்சாங்கம்",
    val vaikuntaNote: String = "",
    val sources: List<String> = emptyList()
)

class CalendarViewModel(
    private val calendarRepository: TamilCalendarRepository,
    private val themePreferencesRepository: ThemePreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    val isDarkMode: StateFlow<Boolean> = themePreferencesRepository.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    init {
        loadCalendarData()
    }

    fun loadCalendarData() {
        _uiState.update { it.copy(loadState = CalendarLoadState.Loading) }
        viewModelScope.launch {
            val result = calendarRepository.loadCalendar()
            result.fold(
                onSuccess = { bundle ->
                    val todayIso = resolveInitialTodayIso()
                    val todayDay = calendarRepository.getDay(todayIso) ?: bundle.days.first()
                    _uiState.update { state ->
                        state.copy(
                            loadState = CalendarLoadState.Ready(bundle),
                            todayIsoDate = todayDay.isoDate,
                            currentMonth = todayDay.month,
                            selectedIsoDate = todayDay.isoDate,
                            monthDays = calendarRepository.getMonthDays(todayDay.month),
                            selectedDay = todayDay,
                            filteredFestivals = calendarRepository.getFestivals(state.festivalFilter),
                            solarYearTransition = bundle.solarYearTransition,
                            tamilMonthStarts = bundle.tamilMonthStarts,
                            locationLabel = bundle.locationLabel,
                            calculationMethod = bundle.calculationMethod,
                            vaikuntaNote = bundle.vaikuntaNote,
                            sources = bundle.sources
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            loadState = CalendarLoadState.Error(
                                "உள்ளூர் நாட்காட்டித் தரவை வாசிக்க முடியவில்லை"
                            )
                        )
                    }
                }
            )
        }
    }

    private fun resolveInitialTodayIso(): String {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        return if (year == 2027) {
            val month = cal.get(Calendar.MONTH) + 1
            val day = cal.get(Calendar.DAY_OF_MONTH)
            String.format(Locale.ROOT, "%04d-%02d-%02d", year, month, day)
        } else {
            "2027-01-01"
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab, detailIsoDate = null, detailDay = null) }
    }

    fun previousMonth() {
        val current = _uiState.value.currentMonth
        if (current > 1) {
            switchToMonth(current - 1)
        }
    }

    fun nextMonth() {
        val current = _uiState.value.currentMonth
        if (current < 12) {
            switchToMonth(current + 1)
        }
    }

    fun switchToMonth(month: Int, preferredIsoDate: String? = null) {
        val clamped = month.coerceIn(1, 12)
        val days = calendarRepository.getMonthDays(clamped)
        if (days.isEmpty()) return
        val selected = preferredIsoDate?.let { calendarRepository.getDay(it) }
            ?: days.firstOrNull { it.isoDate == _uiState.value.todayIsoDate }
            ?: days.first()
        _uiState.update {
            it.copy(
                activeTab = MainTab.MONTH,
                currentMonth = clamped,
                monthDays = days,
                selectedIsoDate = selected.isoDate,
                selectedDay = selected,
                detailIsoDate = null,
                detailDay = null
            )
        }
    }

    fun jumpToToday() {
        val today = calendarRepository.getDay(_uiState.value.todayIsoDate) ?: return
        switchToMonth(today.month, today.isoDate)
    }

    fun selectDate(isoDate: String) {
        val day = calendarRepository.getDay(isoDate) ?: return
        _uiState.update {
            it.copy(
                currentMonth = day.month,
                monthDays = calendarRepository.getMonthDays(day.month),
                selectedIsoDate = day.isoDate,
                selectedDay = day
            )
        }
    }

    fun openDailyDetail(isoDate: String) {
        val day = calendarRepository.getDay(isoDate) ?: return
        _uiState.update {
            it.copy(
                currentMonth = day.month,
                monthDays = calendarRepository.getMonthDays(day.month),
                selectedIsoDate = day.isoDate,
                selectedDay = day,
                detailIsoDate = day.isoDate,
                detailDay = day,
                canMovePrevDay = calendarRepository.canMove(day.isoDate, -1),
                canMoveNextDay = calendarRepository.canMove(day.isoDate, 1)
            )
        }
    }

    fun closeDailyDetail() {
        _uiState.update { it.copy(detailIsoDate = null, detailDay = null) }
    }

    fun moveDetailDay(offset: Int) {
        val currentIso = _uiState.value.detailIsoDate ?: return
        val target = calendarRepository.getAdjacentDay(currentIso, offset) ?: return
        openDailyDetail(target.isoDate)
    }

    fun setFestivalFilter(filter: FestivalFilter) {
        _uiState.update {
            it.copy(
                festivalFilter = filter,
                filteredFestivals = calendarRepository.getFestivals(filter)
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val bounded = query.take(TamilCalendarRepository.MAX_SEARCH_QUERY_LENGTH)
        _uiState.update {
            it.copy(
                searchQuery = bounded,
                searchResults = calendarRepository.search(bounded)
            )
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "", searchResults = emptyList()) }
    }

    fun toggleDarkMode() {
        val target = !isDarkMode.value
        viewModelScope.launch {
            themePreferencesRepository.setDarkMode(target)
        }
    }

    fun setSolarYearSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSolarYearSheet = visible) }
    }

    class Factory(
        private val calendarRepository: TamilCalendarRepository,
        private val themePreferencesRepository: ThemePreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass == CalendarViewModel::class.java) {
                "Unsupported ViewModel class: ${modelClass.name}"
            }
            return CalendarViewModel(calendarRepository, themePreferencesRepository) as T
        }
    }
}
