package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TamilCalendarRepository(private val appContext: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(CalendarYearBundle::class.java)

    @Volatile
    private var cachedBundle: CalendarYearBundle? = null
    private var daysByIso: Map<String, TamilCalendarDay> = emptyMap()
    private var daysByMonth: Map<Int, List<TamilCalendarDay>> = emptyMap()
    private var indexByIso: Map<String, Int> = emptyMap()
    private var allFestivals: List<TamilCalendarDay> = emptyList()

    suspend fun loadCalendar(): Result<CalendarYearBundle> = withContext(Dispatchers.IO) {
        cachedBundle?.let { return@withContext Result.success(it) }
        runCatching {
            val jsonText = appContext.assets.open(ASSET_FILE_NAME)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = adapter.fromJson(jsonText)
                ?: error("நாட்காட்டித் தரவு காலியாக உள்ளது")
            cachedBundle = parsed
            daysByIso = parsed.days.associateBy { it.isoDate }
            daysByMonth = parsed.days.groupBy { it.month }
            indexByIso = parsed.days.mapIndexed { idx, day -> day.isoDate to idx }.toMap()
            allFestivals = parsed.days.filter { !it.festival.isNullOrBlank() }
            parsed
        }
    }

    fun getDay(isoDate: String): TamilCalendarDay? = daysByIso[isoDate]

    fun getMonthDays(month: Int): List<TamilCalendarDay> = daysByMonth[month].orEmpty()

    fun getAdjacentDay(isoDate: String, offset: Int): TamilCalendarDay? {
        val bundle = cachedBundle ?: return null
        val currentIdx = indexByIso[isoDate] ?: return null
        val targetIdx = currentIdx + offset
        return bundle.days.getOrNull(targetIdx)
    }

    fun canMove(isoDate: String, offset: Int): Boolean {
        val bundle = cachedBundle ?: return false
        val currentIdx = indexByIso[isoDate] ?: return false
        val targetIdx = currentIdx + offset
        return targetIdx in bundle.days.indices
    }

    fun getFestivals(filter: FestivalFilter): List<TamilCalendarDay> {
        val targetKey = filter.rawKey ?: return allFestivals
        return allFestivals.filter { it.festivalCategory == targetKey }
    }

    fun search(query: String): List<TamilCalendarDay> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val bundle = cachedBundle ?: return emptyList()
        val normalized = trimmed.lowercase()

        return bundle.days.filter { day ->
            day.festival?.lowercase()?.contains(normalized) == true ||
                day.tamilMonth.lowercase().contains(normalized) ||
                day.gregorianMonthTamil.lowercase().contains(normalized) ||
                day.tithi.lowercase().contains(normalized) ||
                day.nakshatram.lowercase().contains(normalized) ||
                day.weekdayTamil.lowercase().contains(normalized) ||
                day.tamilYear.lowercase().contains(normalized) ||
                day.isoDate.contains(normalized) ||
                "${day.day} ${day.gregorianMonthTamil}".lowercase().contains(normalized) ||
                "${day.gregorianMonthTamil} ${day.day}".lowercase().contains(normalized) ||
                "${day.tamilMonth} ${day.tamilDay}".lowercase().contains(normalized)
        }
    }

    companion object {
        private const val ASSET_FILE_NAME = "tamil_calendar_2027.json"
    }
}
