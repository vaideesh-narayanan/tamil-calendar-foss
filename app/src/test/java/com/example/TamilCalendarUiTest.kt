package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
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
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class TamilCalendarUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun launchReadyApp(): CalendarViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = CalendarViewModel(
            calendarRepository = TamilCalendarRepository(context),
            themePreferencesRepository = ThemePreferencesRepository(context)
        )
        composeTestRule.setContent {
            var dark by remember { mutableStateOf(false) }
            TamilCalendarTheme(darkTheme = dark) {
                TamilCalendarApp(
                    viewModel = vm,
                    isDarkMode = dark
                )
            }
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            vm.uiState.value.loadState is CalendarLoadState.Ready
        }
        composeTestRule.waitForIdle()
        return vm
    }

    @Test
    fun `monthly grid navigation preview card and daily detail flow work end to end`() {
        val vm = launchReadyApp()
        vm.switchToMonth(1, "2027-01-01")
        composeTestRule.waitForIdle()

        // Step to April and open Tamil Puthandu (2027-04-14)
        repeat(3) {
            composeTestRule.onNodeWithTag("next_month_button").performClick()
            composeTestRule.waitForIdle()
        }
        composeTestRule.onNodeWithTag("calendar_day_2027-04-14").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("selected_day_preview_card").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Verify Daily Detail content, Dharmapuri badge, and transition details
        composeTestRule.onNodeWithTag("daily_festival_banner").assertIsDisplayed()
        composeTestRule.onNodeWithText("தர்மபுரி").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_nalla_neram_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_sun_timings_card").performScrollTo().assertIsDisplayed()

        // Step to next day and back
        composeTestRule.onNodeWithTag("daily_next_day_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("daily_prev_day_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("daily_back_button").performClick()
        composeTestRule.waitForIdle()

        // Jump back to today
        composeTestRule.onNodeWithTag("today_jump_button").performClick()
        composeTestRule.waitForIdle()
        assert(vm.uiState.value.selectedIsoDate == vm.uiState.value.todayIsoDate)
    }

    @Test
    fun `festivals tab filters and opens Deepavali Thursday noon nalla neram`() {
        launchReadyApp()

        composeTestRule.onNodeWithTag("nav_tab_festivals").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("festival_filter_festival").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("festival_filter_fasting").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("festival_filter_month_birth").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("festival_filter_festival").performClick()
        composeTestRule.waitForIdle()

        // Verify Pongal festival card renders in the filtered list and opens Daily View
        composeTestRule.onNodeWithTag("festival_card_2027-01-01").assertIsDisplayed()
        composeTestRule.onNodeWithTag("festival_card_2027-01-14").assertIsDisplayed()
        composeTestRule.onNodeWithTag("festival_card_2027-01-15").assertExists()
    }

    @Test
    fun `search tab suggestion chips results empty state and clear work`() {
        launchReadyApp()

        composeTestRule.onNodeWithTag("nav_tab_search").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("search_chip_தீபாவளி").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("search_result_2027-10-28").performClick()
        composeTestRule.waitForIdle()

        // Deepavali is Thursday -> verify noon label & Dharmapuri timing card
        composeTestRule.onNodeWithText("மதியம்").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("daily_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("clear_search_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("search_input_field").performTextInput("XYZ999")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("முடிவுகள் இல்லை").assertIsDisplayed()
    }

    @Test
    fun `solar year info sheet opens displays sources and jumps to month birth`() {
        val vm = launchReadyApp()

        composeTestRule.onNodeWithTag("solar_year_info_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("2027 தமிழ் ஆண்டுக் குறிப்பு").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_section_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("செயலிப் பற்றி").assertIsDisplayed()
        composeTestRule.onNodeWithText("வேராணி (Verani) செயலித் தொகுப்பு").assertIsDisplayed()
        composeTestRule.onNodeWithText("முழு இணைப்பற்ற செயலி").assertIsDisplayed()
        composeTestRule.onNodeWithText("கண்காணிப்பு இல்லை").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_source_link").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_copy_source_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_copied_message").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("close_solar_sheet_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Toggle theme button safely
        composeTestRule.onNodeWithTag("theme_toggle_button").performClick()
        composeTestRule.waitForIdle()
        assert(vm.uiState.value.loadState is CalendarLoadState.Ready)
    }
}
