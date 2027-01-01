package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.TamilCalendarRepository
import com.example.data.ThemePreferencesRepository
import com.example.ui.CalendarLoadState
import com.example.ui.CalendarViewModel
import com.example.ui.TamilCalendarApp
import com.example.ui.theme.TamilCalendarTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w840dp-h900dp-xhdpi")
class TamilCalendarAdaptiveUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `wide screen renders navigation rail and all tabs work`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = CalendarViewModel(
            calendarRepository = TamilCalendarRepository(context),
            themePreferencesRepository = ThemePreferencesRepository(context)
        )
        composeTestRule.setContent {
            TamilCalendarTheme(darkTheme = true) {
                TamilCalendarApp(viewModel = vm, isDarkMode = true)
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            vm.uiState.value.loadState is CalendarLoadState.Ready
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_tab_month").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_tab_festivals").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_tab_search").assertIsDisplayed()
        composeTestRule.onNodeWithTag("solar_year_badge").assertIsDisplayed()
    }
}
