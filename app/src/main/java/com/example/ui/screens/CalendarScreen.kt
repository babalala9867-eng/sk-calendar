package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calendar.CalendarHolidays
import com.example.calendar.CalendarSystem
import com.example.calendar.TripleCalendar
import com.example.data.CalendarEventEntity
import com.example.data.ThemeMode
import com.example.data.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.UiCopy
import com.example.ui.theme.EventColors
import com.example.ui.theme.HolidayRedDark
import com.example.ui.theme.HolidayRedLight

@Composable
fun CalendarScreen(
    settings: UserSettings,
    copy: UiCopy,
    selectedJdn: Int,
    viewedYearMonth: Pair<Int, Int>,
    eventsInMonth: Map<Int, List<CalendarEventEntity>>,
    selectedDayEvents: List<CalendarEventEntity>,
    onSelectSystem: (CalendarSystem) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDay: (Int) -> Unit,
    onAddEventForSelected: () -> Unit,
    onDeleteEvent: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayJdn = TripleCalendar.todayJdn()
    val primarySys = settings.primaryCalendar
    val (year, month) = viewedYearMonth
    val offset = settings.hijriOffsetDays

    val monthLength = TripleCalendar.monthLength(primarySys, year, month)
    val firstDayJdn = TripleCalendar.toJdn(primarySys, year, month, 1, offset)
    val lastDayJdn = firstDayJdn + monthLength - 1

    val firstTriple = remember(firstDayJdn, offset) { TripleCalendar.fromJdn(firstDayJdn, offset) }
    val lastTriple = remember(lastDayJdn, offset) { TripleCalendar.fromJdn(lastDayJdn, offset) }

    val startOffset = remember(firstTriple.dayOfWeekIndex, settings.weekStart) {
        (firstTriple.dayOfWeekIndex - settings.weekStart.dayOfWeekIndex + 7) % 7
    }
    val totalCells = startOffset + monthLength
    val rowsCount = (totalCells + 6) / 7

    val selectedTriple = remember(selectedJdn, offset) { TripleCalendar.fromJdn(selectedJdn, offset) }
    val selectedOccasions = remember(selectedTriple) { CalendarHolidays.occasionsFor(selectedTriple) }

    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val holidayColor = if (isDark) HolidayRedDark else HolidayRedLight

    val secondarySubtitles = buildSecondarySpanLabel(firstTriple, lastTriple, primarySys, settings.language)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Calendar System Selector Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CalendarSystem.entries.forEach { system ->
                        FilterChip(
                            selected = primarySys == system,
                            onClick = { onSelectSystem(system) },
                            label = {
                                Text(
                                    text = AppStrings.systemLabel(system, settings.language),
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chip_sys_${system.name.lowercase()}")
                        )
                    }
                }
            }

            // Month Grid Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Header row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = onPreviousMonth,
                                modifier = Modifier.testTag("prev_month_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous month"
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${AppStrings.monthName(primarySys, month, settings.language)} ${
                                        AppStrings.localizeDigits(year.toString(), settings.language)
                                    }",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = secondarySubtitles,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = onJumpToToday,
                                    modifier = Modifier.testTag("jump_today_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Today,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(copy.today)
                                }
                                IconButton(
                                    onClick = onNextMonth,
                                    modifier = Modifier.testTag("next_month_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next month"
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Weekday headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0 until 7) {
                                val dowIndex = (settings.weekStart.dayOfWeekIndex + col) % 7
                                val isFriday = dowIndex == 6
                                Text(
                                    text = AppStrings.weekdayShort(dowIndex, settings.language),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (isFriday) holidayColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Days Matrix
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (row in 0 until rowsCount) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (col in 0 until 7) {
                                        val cellIdx = row * 7 + col
                                        val dayNum = cellIdx - startOffset + 1
                                        if (dayNum in 1..monthLength) {
                                            val cellJdn = firstDayJdn + (dayNum - 1)
                                            val cellTriple = TripleCalendar.fromJdn(cellJdn, offset)
                                            val cellEvents = eventsInMonth[cellJdn].orEmpty()
                                            val cellHolidays = CalendarHolidays.occasionsFor(cellTriple)
                                            val hasHoliday = cellHolidays.any { it.isHoliday } || cellTriple.dayOfWeekIndex == 6

                                            CalendarDayCell(
                                                tripleDate = cellTriple,
                                                primarySystem = primarySys,
                                                language = settings.language,
                                                isToday = cellJdn == todayJdn,
                                                isSelected = cellJdn == selectedJdn,
                                                isHoliday = hasHoliday,
                                                holidayColor = holidayColor,
                                                events = cellEvents,
                                                onClick = { onSelectDay(cellJdn) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected Day Triple Details Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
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
                                    text = AppStrings.weekdayFull(selectedTriple.dayOfWeekIndex, settings.language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = AppStrings.formatDate(
                                        selectedTriple.dateFor(primarySys),
                                        primarySys,
                                        settings.language
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = onAddEventForSelected,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("calendar_add_event_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(copy.addEvent)
                            }
                        }

                        // All 3 calendar equivalents
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TripleDateRow(
                                    label = copy.shamsiLabel,
                                    value = AppStrings.formatDate(selectedTriple.shamsi, CalendarSystem.SHAMSI, settings.language)
                                )
                                TripleDateRow(
                                    label = copy.qamariLabel,
                                    value = AppStrings.formatDate(selectedTriple.qamari, CalendarSystem.QAMARI, settings.language)
                                )
                                TripleDateRow(
                                    label = copy.gregorianLabel,
                                    value = AppStrings.formatDate(selectedTriple.gregorian, CalendarSystem.GREGORIAN, settings.language)
                                )
                            }
                        }

                        if (selectedOccasions.isNotEmpty()) {
                            selectedOccasions.forEach { occ ->
                                val occName = if (settings.language == AppLanguage.PASHTO) occ.titlePs else occ.titleEn
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (occ.isHoliday) {
                                        holidayColor.copy(alpha = 0.14f)
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                    }
                                ) {
                                    Text(
                                        text = occName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (occ.isHoliday) holidayColor else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedDayEvents.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f)
                    ) {
                        Text(
                            text = copy.noEventsYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(selectedDayEvents, key = { it.id }) { event ->
                    EventItemCard(
                        event = event,
                        settings = settings,
                        copy = copy,
                        onDelete = { onDeleteEvent(event.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun CalendarDayCell(
    tripleDate: com.example.calendar.TripleDate,
    primarySystem: CalendarSystem,
    language: AppLanguage,
    isToday: Boolean,
    isSelected: Boolean,
    isHoliday: Boolean,
    holidayColor: Color,
    events: List<CalendarEventEntity>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mainDay = tripleDate.dateFor(primarySystem).day
    val (sub1, sub2) = when (primarySystem) {
        CalendarSystem.SHAMSI -> tripleDate.qamari.day to tripleDate.gregorian.day
        CalendarSystem.GREGORIAN -> tripleDate.shamsi.day to tripleDate.qamari.day
        CalendarSystem.QAMARI -> tripleDate.shamsi.day to tripleDate.gregorian.day
    }

    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f)
    }

    val mainTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isHoliday -> holidayColor
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    val subTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.80f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = AppStrings.localizeDigits(mainDay.toString(), language),
                fontSize = 15.sp,
                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = mainTextColor
            )

            if (events.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    events.take(3).forEach { ev ->
                        val dotColor = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            EventColors[ev.colorIndex.coerceIn(0, EventColors.lastIndex)]
                        }
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = AppStrings.localizeDigits(sub1.toString(), language),
                    fontSize = 9.sp,
                    color = subTextColor
                )
                Text(
                    text = sub2.toString(),
                    fontSize = 9.sp,
                    color = subTextColor
                )
            }
        }
    }
}

@Composable
private fun TripleDateRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun buildSecondarySpanLabel(
    first: com.example.calendar.TripleDate,
    last: com.example.calendar.TripleDate,
    primary: CalendarSystem,
    lang: AppLanguage
): String {
    val secondarySystems = CalendarSystem.entries.filter { it != primary }
    return secondarySystems.joinToString("  •  ") { sys ->
        val d1 = first.dateFor(sys)
        val d2 = last.dateFor(sys)
        val m1 = AppStrings.monthName(sys, d1.month, lang)
        val m2 = AppStrings.monthName(sys, d2.month, lang)
        if (d1.month == d2.month && d1.year == d2.year) {
            "$m1 ${AppStrings.localizeDigits(d1.year.toString(), lang)}"
        } else {
            "$m1 – $m2 ${AppStrings.localizeDigits(d2.year.toString(), lang)}"
        }
    }
}
