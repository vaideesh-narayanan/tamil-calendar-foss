package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Brightness5
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TamilCalendarDay
import com.example.ui.components.CalendarTopUtilityActions
import com.example.ui.components.CategoryDotIndicator
import com.example.ui.components.FestivalCategoryBadge
import com.example.ui.components.OrnamentalGoldDivider
import com.example.ui.components.SolarYearBadge
import com.example.ui.theme.LocalCalendarAccents

private val WEEKDAY_HEADERS_TAMIL = listOf("ஞா", "தி", "செ", "பு", "வி", "வெ", "ச")

@Composable
fun MonthlyCalendarScreen(
    currentMonth: Int,
    monthDays: List<TamilCalendarDay>,
    selectedDay: TamilCalendarDay?,
    todayIsoDate: String,
    isDarkMode: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (String) -> Unit,
    onOpenDailyDetail: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onShowSolarInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalCalendarAccents.current
    val firstDay = monthDays.firstOrNull()
    val lastDay = monthDays.lastOrNull()

    val tamilMonthSpan = remember(firstDay, lastDay) {
        if (firstDay == null || lastDay == null) ""
        else if (firstDay.tamilMonth == lastDay.tamilMonth) firstDay.tamilMonth
        else "${firstDay.tamilMonth} – ${lastDay.tamilMonth}"
    }

    val solarYearBadgeText = remember(firstDay, lastDay) {
        if (firstDay == null || lastDay == null) ""
        else if (firstDay.tamilYear == lastDay.tamilYear) firstDay.tamilYear
        else "${firstDay.tamilYear.replace(" வருடம்", "")} – ${lastDay.tamilYear}"
    }

    val leadingBlanks = firstDay?.dayOfWeekIndex ?: 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Brand Title & Utility Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.offline_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CalendarTopUtilityActions(
                    isDarkMode = isDarkMode,
                    onToggleTheme = onToggleTheme,
                    onShowSolarInfo = onShowSolarInfo
                )
            }

            // Month Navigation Card Header
            Surface(
                shape = MaterialTheme.shapes.large,
                color = accents.cardSurface,
                border = BorderStroke(1.dp, accents.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onPreviousMonth,
                            enabled = currentMonth > 1,
                            modifier = Modifier.testTag("prev_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.prev_month_cd),
                                tint = if (currentMonth > 1) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${firstDay?.gregorianMonthTamil.orEmpty()} 2027",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = tamilMonthSpan,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }

                        IconButton(
                            onClick = onNextMonth,
                            enabled = currentMonth < 12,
                            modifier = Modifier.testTag("next_month_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.next_month_cd),
                                tint = if (currentMonth < 12) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SolarYearBadge(
                            label = solarYearBadgeText,
                            onClick = onShowSolarInfo,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onJumpToToday,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, accents.subtleGoldBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("today_jump_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.today_label),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    OrnamentalGoldDivider()

                    // Weekday Header Row
                    Row(modifier = Modifier.fillMaxWidth()) {
                        WEEKDAY_HEADERS_TAMIL.forEachIndexed { index, label ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (index == 0) accents.sundayTint
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }

                    // Calendar Grid with smooth month switch animation
                    AnimatedContent(
                        targetState = Pair(currentMonth, monthDays),
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith
                                fadeOut(animationSpec = tween(160))
                        },
                        label = "calendar_grid_month"
                    ) { (_, days) ->
                        val totalCells = leadingBlanks + days.size
                        val rowCount = (totalCells + 6) / 7
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (rowIdx in 0 until rowCount) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (colIdx in 0 until 7) {
                                        val cellIdx = rowIdx * 7 + colIdx
                                        val dayIdx = cellIdx - leadingBlanks
                                        if (dayIdx in days.indices) {
                                            val item = days[dayIdx]
                                            CalendarGridDayCell(
                                                day = item,
                                                isSelected = selectedDay?.isoDate == item.isoDate,
                                                isToday = item.isoDate == todayIsoDate,
                                                onClick = {
                                                    if (selectedDay?.isoDate == item.isoDate) {
                                                        onOpenDailyDetail(item.isoDate)
                                                    } else {
                                                        onSelectDate(item.isoDate)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(0.92f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Minimal Legend Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = accents.festivalDot, label = "பண்டிகை")
                        LegendDot(color = accents.fastingDot, label = "விரதம்")
                        LegendDot(color = accents.monthBirthDot, label = "மாதப் பிறப்பு")
                    }
                }
            }

            // Selected Day Summary Preview Card -> Tap to open full Daily View
            selectedDay?.let { day ->
                SelectedDayPreviewCard(
                    day = day,
                    onClick = { onOpenDailyDetail(day.isoDate) }
                )
            }

            // Monthly Highlights Chip Strip
            val monthFestivals = remember(monthDays) {
                monthDays.filter { !it.festival.isNullOrBlank() && it.festivalCategory != "fasting" }
                    .ifEmpty { monthDays.filter { !it.festival.isNullOrBlank() }.take(4) }
            }
            if (monthFestivals.isNotEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, accents.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Celebration,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${firstDay?.gregorianMonthTamil.orEmpty()} மாதச் சிறப்புகள்",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        monthFestivals.take(5).forEach { fest ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenDailyDetail(fest.isoDate) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "${fest.day}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.width(28.dp)
                                    )
                                    Text(
                                        text = fest.festival.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CalendarGridDayCell(
    day: TamilCalendarDay,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalCalendarAccents.current
    val hasFestival = day.festivalCategory == "festival"
    val isSunday = day.dayOfWeekIndex == 0

    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        hasFestival -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        isToday -> accents.goldContainer.copy(alpha = 0.75f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0f)
    }

    val borderStroke = when {
        isSelected -> null
        isToday -> BorderStroke(1.2.dp, accents.gold)
        day.festivalCategory == "month_birth" -> BorderStroke(1.dp, accents.subtleGoldBorder)
        else -> null
    }

    val primaryTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isSunday || hasFestival -> accents.sundayTint
        else -> MaterialTheme.colorScheme.onSurface
    }

    val secondaryTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val a11yText = buildString {
        append("${day.day} ${day.gregorianMonthTamil}, ${day.tamilMonth} ${day.tamilDay}")
        if (!day.festival.isNullOrBlank()) append(", ${day.festival}")
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(0.88f)
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .then(
                if (borderStroke != null) {
                    Modifier.border(borderStroke, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .semantics { contentDescription = a11yText }
            .testTag("calendar_day_${day.isoDate}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 3.dp)
        ) {
            Text(
                text = "${day.day}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = if (isSelected || isToday || hasFestival) FontWeight.Bold else FontWeight.Medium
                ),
                color = primaryTextColor
            )
            Text(
                text = "${day.tamilDay}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 12.sp
                ),
                color = secondaryTextColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (!day.festival.isNullOrBlank()) {
                CategoryDotIndicator(
                    category = day.festivalCategory,
                    isSelected = isSelected
                )
            } else {
                Spacer(modifier = Modifier.height(5.dp))
            }
        }
    }
}

@Composable
private fun SelectedDayPreviewCard(
    day: TamilCalendarDay,
    onClick: () -> Unit
) {
    val accents = LocalCalendarAccents.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = accents.cardSurface,
        border = BorderStroke(1.dp, accents.subtleGoldBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_day_preview_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${day.day} ${day.gregorianMonthTamil} 2027 • ${day.weekdayTamil}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${day.tamilMonth} ${day.tamilDay} • ${day.tamilYear}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.open_daily_view),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (!day.festival.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FestivalCategoryBadge(category = day.festivalCategory)
                    Text(
                        text = day.festival,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OrnamentalGoldDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PreviewMiniMetric(
                    icon = Icons.Rounded.Brightness5,
                    label = stringResource(R.string.tithi_label),
                    value = day.tithi,
                    modifier = Modifier.weight(1f)
                )
                PreviewMiniMetric(
                    icon = Icons.Rounded.Schedule,
                    label = stringResource(R.string.nalla_neram_label),
                    value = day.nallaNeramMorning,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PreviewMiniMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = LocalCalendarAccents.current.goldContainer,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = LocalCalendarAccents.current.onGoldContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = color,
            modifier = Modifier.size(7.dp)
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
