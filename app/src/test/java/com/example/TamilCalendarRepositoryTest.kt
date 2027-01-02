package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FestivalFilter
import com.example.data.TamilCalendarRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TamilCalendarRepositoryTest {

    private suspend fun createLoadedRepo(): Pair<TamilCalendarRepository, com.example.data.CalendarYearBundle> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = TamilCalendarRepository(context)
        val result = repo.loadCalendar()
        assertTrue("Expected offline JSON to load cleanly: ${result.exceptionOrNull()}", result.isSuccess)
        return repo to result.getOrThrow()
    }

    @Test
    fun `all 365 days are unique sequential and completely populated`() = runTest {
        val (_, bundle) = createLoadedRepo()
        assertEquals(2027, bundle.year)
        assertEquals(365, bundle.days.size)
        assertEquals(365, bundle.days.map { it.isoDate }.toSet().size)
        assertEquals("2027-01-01", bundle.days.first().isoDate)
        assertEquals("2027-12-31", bundle.days.last().isoDate)

        // Verify every single day has non-blank core Panchangam & sun fields
        bundle.days.forEach { day ->
            assertTrue("Blank tamilMonth on ${day.isoDate}", day.tamilMonth.isNotBlank())
            assertTrue("Invalid tamilDay on ${day.isoDate}", day.tamilDay in 1..32)
            assertTrue("Blank tithi on ${day.isoDate}", day.tithi.isNotBlank())
            assertTrue("Blank tithiDetail on ${day.isoDate}", day.tithiDetail.isNotBlank())
            assertTrue("Blank nakshatram on ${day.isoDate}", day.nakshatram.isNotBlank())
            assertTrue("Blank nakshatramDetail on ${day.isoDate}", day.nakshatramDetail.isNotBlank())
            assertTrue("Blank nallaNeramMorning on ${day.isoDate}", day.nallaNeramMorning.isNotBlank())
            assertTrue("Blank nallaNeramEvening on ${day.isoDate}", day.nallaNeramEvening.isNotBlank())
            assertTrue("Blank sunrise on ${day.isoDate}", day.sunrise.isNotBlank())
            assertTrue("Blank sunset on ${day.isoDate}", day.sunset.isNotBlank())
            assertFalse("Awkward tomorrow tag left on ${day.isoDate}", day.tithiDetail.contains("(மறுநாள்)") || day.nakshatramDetail.contains("(மறுநாள்)"))
        }
    }

    @Test
    fun `all 12 tamil month starts match day 1 and solar year transition`() = runTest {
        val (repo, bundle) = createLoadedRepo()
        assertEquals(12, bundle.tamilMonthStarts.size)
        bundle.tamilMonthStarts.forEach { startInfo ->
            val day = repo.getDay(startInfo.startDate)
            assertNotNull("Missing start day for ${startInfo.monthName}", day)
            assertEquals("Wrong month name for ${startInfo.startDate}", startInfo.monthName, day?.tamilMonth)
            assertEquals("Expected Tamil day 1 on ${startInfo.startDate}", 1, day?.tamilDay)
        }

        assertEquals("பராபவ வருடம்", repo.getDay("2027-04-13")?.tamilYear)
        assertEquals("பிலவங்க வருடம்", repo.getDay("2027-04-14")?.tamilYear)
        assertTrue(bundle.vaikuntaNote.contains("2028"))
        assertTrue(bundle.locationLabel.contains("தர்மபுரி"))
        assertTrue(bundle.sources.size >= 4)
    }

    @Test
    fun `month counts match standard non-leap year 2027`() = runTest {
        val (repo, _) = createLoadedRepo()
        val expectedCounts = listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        expectedCounts.forEachIndexed { idx, expected ->
            val month = idx + 1
            assertEquals("Wrong day count for month $month", expected, repo.getMonthDays(month).size)
        }
    }

    @Test
    fun `adjacency boundaries enforce Jan 1 and Dec 31 limits`() = runTest {
        val (repo, _) = createLoadedRepo()
        assertFalse(repo.canMove("2027-01-01", -1))
        assertNull(repo.getAdjacentDay("2027-01-01", -1))
        assertTrue(repo.canMove("2027-01-01", 1))
        assertEquals("2027-01-02", repo.getAdjacentDay("2027-01-01", 1)?.isoDate)

        // Month boundary crossing
        assertEquals("2027-02-01", repo.getAdjacentDay("2027-01-31", 1)?.isoDate)
        assertEquals("2027-01-31", repo.getAdjacentDay("2027-02-01", -1)?.isoDate)

        assertTrue(repo.canMove("2027-12-31", -1))
        assertFalse(repo.canMove("2027-12-31", 1))
        assertNull(repo.getAdjacentDay("2027-12-31", 1))
    }

    @Test
    fun `all 7 weekday nalla neram windows match standard Tamil calendar chart`() = runTest {
        val (repo, _) = createLoadedRepo()
        val expected = mapOf(
            "2027-01-03" to ("07:45 - 08:45" to "03:15 - 04:15"), // Sunday
            "2027-01-04" to ("06:15 - 07:15" to "04:45 - 05:45"), // Monday
            "2027-01-05" to ("07:45 - 08:45" to "04:45 - 05:45"), // Tuesday
            "2027-01-06" to ("09:15 - 10:15" to "04:45 - 05:45"), // Wednesday
            "2027-01-07" to ("10:45 - 11:45" to "12:15 - 01:15"), // Thursday (noon)
            "2027-01-08" to ("09:15 - 10:15" to "04:45 - 05:45"), // Friday
            "2027-01-09" to ("07:45 - 08:45" to "04:45 - 05:45")  // Saturday
        )
        expected.forEach { (iso, pair) ->
            val day = repo.getDay(iso)!!
            assertEquals("Morning mismatch on $iso", pair.first, day.nallaNeramMorning)
            assertEquals("Evening/Noon mismatch on $iso", pair.second, day.nallaNeramEvening)
        }
    }

    @Test
    fun `festival filters and search work cleanly across all fields`() = runTest {
        val (repo, _) = createLoadedRepo()
        val all = repo.getFestivals(FestivalFilter.ALL)
        val fest = repo.getFestivals(FestivalFilter.FESTIVAL)
        val fast = repo.getFestivals(FestivalFilter.FASTING)
        val birth = repo.getFestivals(FestivalFilter.MONTH_BIRTH)

        assertTrue(all.size > fest.size)
        assertEquals(all.size, fest.size + fast.size + birth.size)
        assertTrue(fest.all { it.festivalCategory == "festival" })
        assertTrue(fast.all { it.festivalCategory == "fasting" })
        assertTrue(birth.all { it.festivalCategory == "month_birth" })
        assertEquals(10, birth.size) // 10 pure month births (Thai 1 & Chithirai 1 are major festivals)

        // Search edge cases
        assertTrue(repo.search("").isEmpty())
        assertTrue(repo.search("   ").isEmpty())
        assertTrue(repo.search("இல்லாதசொல்XYZ").isEmpty())

        // Search by festival, Tamil month, nakshatram, and exact date string
        assertTrue(repo.search("தீபாவளி").any { it.isoDate == "2027-10-28" })
        assertTrue(repo.search("ஆடிப் பெருக்கு").any { it.isoDate == "2027-08-03" })
        assertTrue(repo.search("சித்திரை 1").any { it.isoDate == "2027-04-14" })
        assertTrue(repo.search("ரோகிணி").isNotEmpty())
        assertTrue(repo.search("2027-12-12").any { it.festival?.contains("திருக்கார்த்திகை") == true })
    }

    @Test
    fun `concurrent calendar loads publish consistent index and search handles oversized input`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = TamilCalendarRepository(context)
        val results = (1..8).map {
            async { repo.loadCalendar() }
        }.awaitAll()

        assertTrue(results.all { it.isSuccess })
        assertEquals(365, results.first().getOrThrow().days.size)
        assertNotNull(repo.getDay("2027-04-14"))
        assertEquals(31, repo.getMonthDays(1).size)
        assertTrue(repo.getFestivals(FestivalFilter.ALL).isNotEmpty())

        // Oversized input must safely clamp and never match unexpectedly or throw
        val hugeQuery = "த".repeat(10_000)
        assertTrue(repo.search(hugeQuery).isEmpty())
    }
}
