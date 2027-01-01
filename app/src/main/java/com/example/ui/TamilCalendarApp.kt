package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.DailyDetailScreen
import com.example.ui.screens.FestivalsScreen
import com.example.ui.screens.MonthlyCalendarScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SolarYearInfoSheet
import com.example.ui.theme.LocalCalendarAccents

private data class NavDestinationItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_ITEMS = listOf(
    NavDestinationItem(
        tab = MainTab.MONTH,
        labelRes = R.string.nav_month,
        selectedIcon = Icons.Rounded.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_month"
    ),
    NavDestinationItem(
        tab = MainTab.FESTIVALS,
        labelRes = R.string.nav_festivals,
        selectedIcon = Icons.Rounded.Celebration,
        unselectedIcon = Icons.Outlined.Celebration,
        testTag = "nav_tab_festivals"
    ),
    NavDestinationItem(
        tab = MainTab.SEARCH,
        labelRes = R.string.nav_search,
        selectedIcon = Icons.Rounded.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_tab_search"
    )
)

@Composable
fun TamilCalendarApp(
    viewModel: CalendarViewModel,
    isDarkMode: Boolean
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when (val load = state.loadState) {
        is CalendarLoadState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = stringResource(R.string.loading_calendar),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is CalendarLoadState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = stringResource(R.string.error_loading_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = load.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = viewModel::loadCalendarData,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("retry_load_button")
                    ) {
                        Text(text = stringResource(R.string.error_retry))
                    }
                }
            }
        }

        is CalendarLoadState.Ready -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp
                val detailDay = state.detailDay

                AnimatedContent(
                    targetState = detailDay != null,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith
                            fadeOut(animationSpec = tween(160))
                    },
                    label = "root_screen_transition"
                ) { showingDetail ->
                    if (showingDetail && detailDay != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .statusBarsPadding()
                        ) {
                            DailyDetailScreen(
                                day = detailDay,
                                canMovePrev = state.canMovePrevDay,
                                canMoveNext = state.canMoveNextDay,
                                onBack = viewModel::closeDailyDetail,
                                onPrevDay = { viewModel.moveDetailDay(-1) },
                                onNextDay = { viewModel.moveDetailDay(1) },
                                onShowSolarInfo = { viewModel.setSolarYearSheetVisible(true) }
                            )
                        }
                    } else if (useRail) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                        ) {
                            NavigationRail(
                                containerColor = LocalCalendarAccents.current.cardSurface,
                                windowInsets = WindowInsets.safeDrawing,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.weight(1f))
                                NAV_ITEMS.forEach { item ->
                                    val selected = state.activeTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = stringResource(item.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(item.labelRes),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(item.testTag)
                                    )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .statusBarsPadding()
                            ) {
                                MainTabContent(
                                    state = state,
                                    isDarkMode = isDarkMode,
                                    viewModel = viewModel
                                )
                            }
                        }
                    } else {
                        Scaffold(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                NavigationBar(
                                    containerColor = LocalCalendarAccents.current.cardSurface,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    NAV_ITEMS.forEach { item ->
                                        val selected = state.activeTab == item.tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(item.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = stringResource(item.labelRes)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(item.labelRes),
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                MainTabContent(
                                    state = state,
                                    isDarkMode = isDarkMode,
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }

                // Solar Year Transition Info Bottom Sheet
                val transition = state.solarYearTransition
                if (state.showSolarYearSheet && transition != null) {
                    SolarYearInfoSheet(
                        transition = transition,
                        tamilMonthStarts = state.tamilMonthStarts,
                        locationLabel = state.locationLabel,
                        calculationMethod = state.calculationMethod,
                        vaikuntaNote = state.vaikuntaNote,
                        sources = state.sources,
                        onDismiss = { viewModel.setSolarYearSheetVisible(false) },
                        onJumpToDate = { iso ->
                            viewModel.openDailyDetail(iso)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    state: CalendarUiState,
    isDarkMode: Boolean,
    viewModel: CalendarViewModel
) {
    AnimatedContent(
        targetState = state.activeTab,
        transitionSpec = {
            fadeIn(animationSpec = tween(190)) togetherWith
                fadeOut(animationSpec = tween(140))
        },
        label = "main_tab_content"
    ) { tab ->
        when (tab) {
            MainTab.MONTH -> {
                MonthlyCalendarScreen(
                    currentMonth = state.currentMonth,
                    monthDays = state.monthDays,
                    selectedDay = state.selectedDay,
                    todayIsoDate = state.todayIsoDate,
                    isDarkMode = isDarkMode,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onJumpToToday = viewModel::jumpToToday,
                    onSelectDate = viewModel::selectDate,
                    onOpenDailyDetail = viewModel::openDailyDetail,
                    onToggleTheme = viewModel::toggleDarkMode,
                    onShowSolarInfo = { viewModel.setSolarYearSheetVisible(true) }
                )
            }

            MainTab.FESTIVALS -> {
                FestivalsScreen(
                    festivals = state.filteredFestivals,
                    activeFilter = state.festivalFilter,
                    isDarkMode = isDarkMode,
                    onFilterChange = viewModel::setFestivalFilter,
                    onOpenDailyDetail = viewModel::openDailyDetail,
                    onToggleTheme = viewModel::toggleDarkMode,
                    onShowSolarInfo = { viewModel.setSolarYearSheetVisible(true) }
                )
            }

            MainTab.SEARCH -> {
                SearchScreen(
                    query = state.searchQuery,
                    results = state.searchResults,
                    isDarkMode = isDarkMode,
                    onQueryChange = viewModel::updateSearchQuery,
                    onClearQuery = viewModel::clearSearch,
                    onOpenDailyDetail = viewModel::openDailyDetail,
                    onToggleTheme = viewModel::toggleDarkMode,
                    onShowSolarInfo = { viewModel.setSolarYearSheetVisible(true) }
                )
            }
        }
    }
}
