package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale

class TamilCalendarRepository(private val appContext: Context) {

    private data class CalendarIndex(
        val bundle: CalendarYearBundle,
        val daysByIso: Map<String, TamilCalendarDay>,
        val daysByMonth: Map<Int, List<TamilCalendarDay>>,
        val indexByIso: Map<String, Int>,
        val allFestivals: List<TamilCalendarDay>
    )

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(CalendarYearBundle::class.java)
    private val loadMutex = Mutex()

    @Volatile
    private var index: CalendarIndex? = null

    suspend fun loadCalendar(): Result<CalendarYearBundle> = withContext(Dispatchers.IO) {
        index?.let { return@withContext Result.success(it.bundle) }
        loadMutex.withLock {
            index?.let { return@withLock Result.success(it.bundle) }
            try {
                val jsonText = appContext.assets.open(ASSET_FILE_NAME)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val parsed = adapter.fromJson(jsonText)
                    ?: return@withLock Result.failure(IllegalStateException("Empty calendar data"))
                val snapshot = CalendarIndex(
                    bundle = parsed,
                    daysByIso = parsed.days.associateBy { it.isoDate },
                    daysByMonth = parsed.days.groupBy { it.month },
                    indexByIso = parsed.days.mapIndexed { idx, day -> day.isoDate to idx }.toMap(),
                    allFestivals = parsed.days.filter { !it.festival.isNullOrBlank() }
                )
                index = snapshot
                Result.success(parsed)
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }
    }

    fun getDay(isoDate: String): TamilCalendarDay? = index?.daysByIso?.get(isoDate)

    fun getMonthDays(month: Int): List<TamilCalendarDay> = index?.daysByMonth?.get(month).orEmpty()

    fun getAdjacentDay(isoDate: String, offset: Int): TamilCalendarDay? {
        val snapshot = index ?: return null
        val currentIdx = snapshot.indexByIso[isoDate] ?: return null
        val targetIdx = currentIdx + offset
        return snapshot.bundle.days.getOrNull(targetIdx)
    }

    fun canMove(isoDate: String, offset: Int): Boolean {
        val snapshot = index ?: return false
        val currentIdx = snapshot.indexByIso[isoDate] ?: return false
        val targetIdx = currentIdx + offset
        return targetIdx in snapshot.bundle.days.indices
    }

    fun getFestivals(filter: FestivalFilter): List<TamilCalendarDay> {
        val snapshot = index ?: return emptyList()
        val targetKey = filter.rawKey ?: return snapshot.allFestivals
        return snapshot.allFestivals.filter { it.festivalCategory == targetKey }
    }

    fun search(query: String): List<TamilCalendarDay> {
        val trimmed = query.trim().take(MAX_SEARCH_QUERY_LENGTH)
        if (trimmed.isEmpty()) return emptyList()
        val snapshot = index ?: return emptyList()
        val normalized = trimmed.lowercase(Locale.ROOT)

        return snapshot.bundle.days.filter { day ->
            day.festival?.lowercase(Locale.ROOT)?.contains(normalized) == true ||
                day.tamilMonth.lowercase(Locale.ROOT).contains(normalized) ||
                day.gregorianMonthTamil.lowercase(Locale.ROOT).contains(normalized) ||
                day.tithi.lowercase(Locale.ROOT).contains(normalized) ||
                day.nakshatram.lowercase(Locale.ROOT).contains(normalized) ||
                day.weekdayTamil.lowercase(Locale.ROOT).contains(normalized) ||
                day.tamilYear.lowercase(Locale.ROOT).contains(normalized) ||
                day.isoDate.contains(normalized) ||
                "${day.day} ${day.gregorianMonthTamil}".lowercase(Locale.ROOT).contains(normalized) ||
                "${day.gregorianMonthTamil} ${day.day}".lowercase(Locale.ROOT).contains(normalized) ||
                "${day.tamilMonth} ${day.tamilDay}".lowercase(Locale.ROOT).contains(normalized)
        }
    }

    companion object {
        private const val ASSET_FILE_NAME = "tamil_calendar_2027.json"
        const val MAX_SEARCH_QUERY_LENGTH = 100
    }
}
