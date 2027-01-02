package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.FestivalFilter
import com.example.data.TamilCalendarRepository
import com.example.data.ThemePreferencesRepository
import com.example.ui.CalendarLoadState
import com.example.ui.CalendarViewModel
import com.example.ui.MainTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalendarViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun createLoadedViewModel(): CalendarViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = CalendarViewModel(
            calendarRepository = TamilCalendarRepository(context),
            themePreferencesRepository = ThemePreferencesRepository(context)
        )
        // Wait for Dispatchers.IO JSON parse to finish reliably on Robolectric
        val start = System.currentTimeMillis()
        while (vm.uiState.value.loadState is CalendarLoadState.Loading && System.currentTimeMillis() - start < 5000) {
            testDispatcher.scheduler.runCurrent()
            Thread.sleep(20)
        }
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue("ViewModel did not reach Ready state", vm.uiState.value.loadState is CalendarLoadState.Ready)
        return vm
    }

    @Test
    fun `month navigation respects Jan and Dec bounds and jumpToToday resets`() = runTest(testDispatcher) {
        val vm = createLoadedViewModel()
        vm.switchToMonth(1)
        assertEquals(1, vm.uiState.value.currentMonth)
        vm.previousMonth()
        assertEquals(1, vm.uiState.value.currentMonth)

        vm.nextMonth()
        assertEquals(2, vm.uiState.value.currentMonth)

        vm.switchToMonth(12)
        assertEquals(12, vm.uiState.value.currentMonth)
        vm.nextMonth()
        assertEquals(12, vm.uiState.value.currentMonth)

        vm.jumpToToday()
        assertEquals(vm.uiState.value.todayIsoDate, vm.uiState.value.selectedIsoDate)
        assertNull(vm.uiState.value.detailIsoDate)
    }

    @Test
    fun `daily detail open close and cross-month stepping work accurately`() = runTest(testDispatcher) {
        val vm = createLoadedViewModel()

        vm.openDailyDetail("2027-04-13")
        assertEquals("2027-04-13", vm.uiState.value.detailIsoDate)
        assertEquals("பராபவ வருடம்", vm.uiState.value.detailDay?.tamilYear)
        assertTrue(vm.uiState.value.canMovePrevDay)
        assertTrue(vm.uiState.value.canMoveNextDay)

        vm.moveDetailDay(1)
        assertEquals("2027-04-14", vm.uiState.value.detailIsoDate)
        assertEquals("பிலவங்க வருடம்", vm.uiState.value.detailDay?.tamilYear)
        assertEquals("சித்திரை", vm.uiState.value.detailDay?.tamilMonth)

        vm.openDailyDetail("2027-01-01")
        assertFalse(vm.uiState.value.canMovePrevDay)
        vm.moveDetailDay(-1)
        assertEquals("2027-01-01", vm.uiState.value.detailIsoDate)

        vm.openDailyDetail("2027-12-31")
        assertFalse(vm.uiState.value.canMoveNextDay)
        vm.moveDetailDay(1)
        assertEquals("2027-12-31", vm.uiState.value.detailIsoDate)

        vm.closeDailyDetail()
        assertNull(vm.uiState.value.detailIsoDate)
        assertNull(vm.uiState.value.detailDay)
    }

    @Test
    fun `tabs filters search clear and solar sheet state transitions work`() = runTest(testDispatcher) {
        val vm = createLoadedViewModel()

        vm.selectTab(MainTab.FESTIVALS)
        assertEquals(MainTab.FESTIVALS, vm.uiState.value.activeTab)
        val allCount = vm.uiState.value.filteredFestivals.size
        vm.setFestivalFilter(FestivalFilter.FESTIVAL)
        assertTrue(vm.uiState.value.filteredFestivals.size < allCount)
        assertTrue(vm.uiState.value.filteredFestivals.all { it.festivalCategory == "festival" })

        vm.selectTab(MainTab.SEARCH)
        vm.updateSearchQuery("தீபாவளி")
        assertTrue(vm.uiState.value.searchResults.any { it.isoDate == "2027-10-28" })
        vm.clearSearch()
        assertEquals("", vm.uiState.value.searchQuery)
        assertTrue(vm.uiState.value.searchResults.isEmpty())

        vm.setSolarYearSheetVisible(true)
        assertTrue(vm.uiState.value.showSolarYearSheet)
        vm.setSolarYearSheetVisible(false)
        assertFalse(vm.uiState.value.showSolarYearSheet)

        vm.selectDate("2027-08-03")
        assertEquals("2027-08-03", vm.uiState.value.selectedIsoDate)
        assertEquals(8, vm.uiState.value.currentMonth)
        assertNotNull(vm.uiState.value.selectedDay?.festival)
        advanceUntilIdle()
    }

    @Test
    fun `search query is clamped and factory rejects unsupported ViewModel class`() = runTest(testDispatcher) {
        val vm = createLoadedViewModel()
        val hugeInput = "a".repeat(500)
        vm.updateSearchQuery(hugeInput)
        assertEquals(TamilCalendarRepository.MAX_SEARCH_QUERY_LENGTH, vm.uiState.value.searchQuery.length)
        assertTrue(vm.uiState.value.searchResults.isEmpty())

        val context = ApplicationProvider.getApplicationContext<Context>()
        val factory = CalendarViewModel.Factory(
            calendarRepository = TamilCalendarRepository(context),
            themePreferencesRepository = ThemePreferencesRepository(context)
        )
        class UnsupportedViewModel : androidx.lifecycle.ViewModel()
        var threw = false
        try {
            factory.create(UnsupportedViewModel::class.java)
        } catch (_: IllegalArgumentException) {
            threw = true
        }
        assertTrue("Expected Factory.create to reject unsupported ViewModel class", threw)
    }
}
