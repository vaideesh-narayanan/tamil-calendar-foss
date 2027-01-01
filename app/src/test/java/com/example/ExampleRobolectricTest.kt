package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FestivalFilter
import com.example.data.TamilCalendarRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
    assertEquals("தமிழ் நாட்காட்டி", appName)
  }

  @Test
  fun `verified 2027 thirukanitha dharmapuri calendar json passes all audit checks`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = TamilCalendarRepository(context)
    val result = repo.loadCalendar()
    assertTrue("Expected JSON load success: ${result.exceptionOrNull()}", result.isSuccess)
    val bundle = result.getOrThrow()
    assertEquals(365, bundle.days.size)
    assertEquals(12, bundle.tamilMonthStarts.size)
    assertTrue(bundle.locationLabel.contains("தர்மபுரி"))
    assertTrue(bundle.sources.size >= 4)

    // Verify Jan 1 Dharmapuri sunrise & DrikPanchang matching transition
    val jan1 = repo.getDay("2027-01-01")
    assertNotNull(jan1)
    assertEquals("பராபவ வருடம்", jan1?.tamilYear)
    assertEquals("காலை 06:38", jan1?.sunrise)
    assertEquals("கிருஷ்ண நவமி", jan1?.tithi)
    assertEquals("சித்திரை", jan1?.nakshatram)

    // Verify Thai Pongal (Jan 15) fixed from mean drift
    val pongal = repo.getDay("2027-01-15")
    assertEquals("சுக்ல சப்தமி", pongal?.tithi)
    assertEquals("ரேவதி", pongal?.nakshatram)
    assertTrue(pongal?.nakshatramDetail.orEmpty().contains("11:51"))

    // Verify Tamil Puthandu (Apr 14) exact transitions matching DrikPanchang
    val puthandu = repo.getDay("2027-04-14")
    assertEquals("சித்திரை", puthandu?.tamilMonth)
    assertEquals(1, puthandu?.tamilDay)
    assertEquals("பிலவங்க வருடம்", puthandu?.tamilYear)
    assertEquals("சுக்ல அஷ்டமி", puthandu?.tithi)
    assertTrue(puthandu?.tithiDetail.orEmpty().contains("03:24"))
    assertEquals("புனர்பூசம்", puthandu?.nakshatram)
    assertTrue(puthandu?.nakshatramDetail.orEmpty().contains("10:52"))

    // Verify corrected festival dates
    assertTrue(repo.getDay("2027-05-20")?.festival.orEmpty().contains("வைகாசி விசாகம்"))
    assertTrue(repo.getDay("2027-07-28")?.festival.orEmpty().contains("ஆடி கிருத்திகை"))
    assertTrue(repo.getDay("2027-08-03")?.festival.orEmpty().contains("ஆடிப் பெருக்கு"))
    assertEquals(null, repo.getDay("2027-08-05")?.festival)
    assertTrue(repo.getDay("2027-08-16")?.festival.orEmpty().contains("ஆவணி அவிட்டம்"))
    assertTrue(repo.getDay("2027-09-29")?.festival.orEmpty().contains("மகாளய அமாவாசை"))
    assertTrue(repo.getDay("2027-11-04")?.festival.orEmpty().contains("சூரசம்ஹாரம்"))

    // Verify Deepavali (Oct 28) sunrise Nakshatram & Nalla Neram Thursday slot
    val deepavali = repo.getDay("2027-10-28")
    assertEquals("கிருஷ்ண சதுர்தசி", deepavali?.tithi)
    assertEquals("ஹஸ்தம்", deepavali?.nakshatram)
    assertEquals("12:15 - 01:15", deepavali?.nallaNeramEvening)

    // Verify Karthigai Deepam (Dec 12) sunrise Nakshatram & Sunday Nalla Neram
    val karthigai = repo.getDay("2027-12-12")
    assertEquals("சுக்ல சதுர்தசி", karthigai?.tithi)
    assertEquals("கார்த்திகை", karthigai?.nakshatram)
    assertEquals("07:45 - 08:45", karthigai?.nallaNeramMorning)

    val pongalMatches = repo.search("பொங்கல்")
    assertTrue("Expected Pongal search matches", pongalMatches.size >= 3)
    assertTrue(repo.getFestivals(FestivalFilter.FESTIVAL).isNotEmpty())
  }
}
