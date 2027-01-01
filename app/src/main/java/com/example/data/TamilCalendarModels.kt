package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CalendarYearBundle(
    val year: Int,
    val title: String,
    val locationLabel: String = "தர்மபுரி, தமிழ்நாடு",
    val calculationMethod: String = "திருக்கணித பஞ்சாங்கம்",
    val vaikuntaNote: String = "",
    val sources: List<String> = emptyList(),
    val solarYearTransition: SolarYearTransition,
    val tamilMonthStarts: List<TamilMonthStartInfo>,
    val days: List<TamilCalendarDay>
)

@JsonClass(generateAdapter = true)
data class SolarYearTransition(
    val previousYear: String,
    val previousYearRange: String,
    val newYear: String,
    val newYearRange: String,
    val puthanduDate: String,
    val summary: String
)

@JsonClass(generateAdapter = true)
data class TamilMonthStartInfo(
    val monthName: String,
    val startDate: String,
    val displayDate: String,
    val yearName: String
)

@JsonClass(generateAdapter = true)
data class TamilCalendarDay(
    val isoDate: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val gregorianMonthTamil: String,
    val dayOfWeekIndex: Int, // 0 = Sunday .. 6 = Saturday
    val weekdayTamil: String,
    val tamilMonth: String,
    val tamilDay: Int,
    val tamilYear: String,
    val solarYearNote: String,
    val tithi: String,
    val tithiDetail: String = "",
    val nakshatram: String,
    val nakshatramDetail: String = "",
    val nallaNeramMorning: String,
    val nallaNeramEvening: String,
    val sunrise: String,
    val sunset: String,
    val festival: String? = null,
    val festivalCategory: String? = null, // "festival", "fasting", "month_birth"
    val isAuspicious: Boolean = false
)

enum class FestivalFilter(val rawKey: String?) {
    ALL(null),
    FESTIVAL("festival"),
    FASTING("fasting"),
    MONTH_BIRTH("month_birth")
}
