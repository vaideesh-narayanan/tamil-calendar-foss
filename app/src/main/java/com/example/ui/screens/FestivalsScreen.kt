package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FestivalFilter
import com.example.data.TamilCalendarDay
import com.example.ui.components.CalendarTopUtilityActions
import com.example.ui.components.FestivalCategoryBadge
import com.example.ui.theme.LocalCalendarAccents

@Composable
fun FestivalsScreen(
    festivals: List<TamilCalendarDay>,
    activeFilter: FestivalFilter,
    isDarkMode: Boolean,
    onFilterChange: (FestivalFilter) -> Unit,
    onOpenDailyDetail: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onShowSolarInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalCalendarAccents.current
    val grouped = remember(festivals) {
        festivals.groupBy { "${it.gregorianMonthTamil} 2027" }
    }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    androidx.compose.runtime.LaunchedEffect(activeFilter) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.nav_festivals),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "2027 • ${festivals.size} சிறப்பு நாட்கள்",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CalendarTopUtilityActions(
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme,
                    onShowSolarInfo = onShowSolarInfo
                )
            }

            // Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = listOf(
                    FestivalFilter.ALL to stringResource(R.string.filter_all),
                    FestivalFilter.FESTIVAL to stringResource(R.string.filter_festival),
                    FestivalFilter.FASTING to stringResource(R.string.filter_fasting),
                    FestivalFilter.MONTH_BIRTH to stringResource(R.string.filter_month_birth)
                )
                options.forEach { (filter, label) ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(filter) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = accents.cardSurface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = accents.hairlineBorder,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("festival_filter_${filter.name.lowercase()}")
                    )
                }
            }

            if (festivals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Celebration,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.search_no_results_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    grouped.forEach { (monthTitle, monthItems) ->
                        item(key = "header_$monthTitle") {
                            Text(
                                text = monthTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp, start = 4.dp)
                            )
                        }
                        items(monthItems, key = { it.isoDate }) { day ->
                            FestivalRowCard(
                                day = day,
                                onClick = { onOpenDailyDetail(day.isoDate) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun FestivalRowCard(
    day: TamilCalendarDay,
    onClick: () -> Unit
) {
    val accents = LocalCalendarAccents.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = accents.cardSurface,
        border = BorderStroke(
            1.dp,
            if (day.festivalCategory == "festival") accents.subtleGoldBorder else accents.hairlineBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("festival_card_${day.isoDate}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date Pill Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (day.festivalCategory == "festival")
                    MaterialTheme.colorScheme.primaryContainer
                else accents.goldContainer,
                modifier = Modifier.width(56.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Text(
                        text = "${day.day}",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (day.festivalCategory == "festival")
                            MaterialTheme.colorScheme.primary
                        else accents.onGoldContainer
                    )
                    Text(
                        text = day.weekdayTamil.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (day.festivalCategory == "festival")
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                        else accents.onGoldContainer.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = day.festival.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${day.tamilMonth} ${day.tamilDay}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FestivalCategoryBadge(category = day.festivalCategory)
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
