package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalCalendarAccents

@Composable
fun OrnamentalGoldDivider(
    modifier: Modifier = Modifier,
    color: Color = LocalCalendarAccents.current.gold.copy(alpha = 0.55f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val gap = 18.dp.toPx()

        drawLine(
            color = color,
            start = Offset(0f, midY),
            end = Offset((midX - gap).coerceAtLeast(0f), midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = color,
            start = Offset((midX + gap).coerceAtMost(size.width), midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )
        drawCircle(
            color = color,
            radius = 3.dp.toPx(),
            center = Offset(midX, midY)
        )
        drawCircle(
            color = color.copy(alpha = 0.65f),
            radius = 1.8.dp.toPx(),
            center = Offset(midX - 9.dp.toPx(), midY)
        )
        drawCircle(
            color = color.copy(alpha = 0.65f),
            radius = 1.8.dp.toPx(),
            center = Offset(midX + 9.dp.toPx(), midY)
        )
    }
}

@Composable
fun SolarYearBadge(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalCalendarAccents.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = accents.goldContainer,
        border = BorderStroke(1.dp, accents.subtleGoldBorder),
        modifier = modifier.testTag("solar_year_badge")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = accents.onGoldContainer,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accents.onGoldContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FestivalCategoryBadge(
    category: String?,
    modifier: Modifier = Modifier
) {
    val accents = LocalCalendarAccents.current
    val (label, bgColor, fgColor) = when (category) {
        "festival" -> Triple("பண்டிகை", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
        "fasting" -> Triple("விரதம்", accents.goldContainer, accents.onGoldContainer)
        "month_birth" -> Triple("மாதப் பிறப்பு", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
        else -> Triple("சிறப்பு நாள்", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun CalendarTopUtilityActions(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    onShowSolarInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onShowSolarInfo,
            modifier = Modifier.testTag("solar_year_info_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.solar_year_info_cd),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.testTag("theme_toggle_button")
        ) {
            Icon(
                imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = stringResource(R.string.toggle_theme_cd),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun CategoryDotIndicator(
    category: String?,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val accents = LocalCalendarAccents.current
    val dotColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        category == "festival" -> accents.festivalDot
        category == "month_birth" -> accents.monthBirthDot
        category == "fasting" -> accents.fastingDot
        else -> Color.Transparent
    }
    if (dotColor != Color.Transparent) {
        Box(modifier = modifier) {
            Surface(
                shape = CircleShape,
                color = dotColor,
                modifier = Modifier.size(5.dp)
            ) {}
        }
    }
}
