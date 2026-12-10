package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calendar.CalendarHolidays
import com.example.calendar.CalendarSystem
import com.example.calendar.TripleCalendar
import com.example.data.UserSettings
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.UiCopy

@Composable
fun ConverterScreen(
    settings: UserSettings,
    copy: UiCopy,
    onOpenInCalendar: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var sourceSystem by remember { mutableStateOf(settings.primaryCalendar) }
    val initialDate = remember(sourceSystem, settings.hijriOffsetDays) {
        TripleCalendar.fromJdn(TripleCalendar.todayJdn(), settings.hijriOffsetDays).dateFor(sourceSystem)
    }

    var year by remember(sourceSystem) { mutableIntStateOf(initialDate.year) }
    var month by remember(sourceSystem) { mutableIntStateOf(initialDate.month) }
    var day by remember(sourceSystem) { mutableIntStateOf(initialDate.day) }
    var monthDropdownOpen by remember { mutableStateOf(false) }

    val maxDay = TripleCalendar.monthLength(sourceSystem, year, month)
    val clampedDay = day.coerceIn(1, maxDay)
    if (clampedDay != day) day = clampedDay

    val convertedJdn = remember(sourceSystem, year, month, clampedDay, settings.hijriOffsetDays) {
        TripleCalendar.toJdn(sourceSystem, year, month, clampedDay, settings.hijriOffsetDays)
    }
    val convertedTriple = remember(convertedJdn, settings.hijriOffsetDays) {
        TripleCalendar.fromJdn(convertedJdn, settings.hijriOffsetDays)
    }
    val occasions = remember(convertedTriple) { CalendarHolidays.occasionsFor(convertedTriple) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = copy.converterTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = copy.converterSubtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = copy.sourceCalendar,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CalendarSystem.entries.forEach { sys ->
                                FilterChip(
                                    selected = sourceSystem == sys,
                                    onClick = {
                                        val currentTriple = TripleCalendar.fromJdn(convertedJdn, settings.hijriOffsetDays)
                                        val nextDate = currentTriple.dateFor(sys)
                                        sourceSystem = sys
                                        year = nextDate.year
                                        month = nextDate.month
                                        day = nextDate.day
                                    },
                                    label = { Text(AppStrings.systemLabel(sys, settings.language), maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Year stepper
                        StepperRow(
                            label = copy.year,
                            valueText = AppStrings.localizeDigits(year.toString(), settings.language),
                            onDecrement = { year = (year - 1).coerceAtLeast(1) },
                            onIncrement = { year = (year + 1).coerceAtMost(3000) }
                        )

                        // Month selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = copy.month, style = MaterialTheme.typography.titleMedium)
                            Box {
                                OutlinedButton(
                                    onClick = { monthDropdownOpen = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("converter_month_button")
                                ) {
                                    Text(
                                        text = "${AppStrings.localizeDigits(month.toString(), settings.language)} - ${
                                            AppStrings.monthName(sourceSystem, month, settings.language)
                                        }",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                DropdownMenu(
                                    expanded = monthDropdownOpen,
                                    onDismissRequest = { monthDropdownOpen = false }
                                ) {
                                    for (m in 1..12) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "${AppStrings.localizeDigits(m.toString(), settings.language)} - ${
                                                        AppStrings.monthName(sourceSystem, m, settings.language)
                                                    }"
                                                )
                                            },
                                            onClick = {
                                                month = m
                                                monthDropdownOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Day stepper
                        StepperRow(
                            label = copy.day,
                            valueText = AppStrings.localizeDigits(clampedDay.toString(), settings.language),
                            onDecrement = { day = if (clampedDay <= 1) maxDay else clampedDay - 1 },
                            onIncrement = { day = if (clampedDay >= maxDay) 1 else clampedDay + 1 }
                        )
                    }
                }
            }

            // Conversion Result Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = copy.convertResult,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = AppStrings.weekdayFull(convertedTriple.dayOfWeekIndex, settings.language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }

                        ConvertedRowCard(
                            title = copy.shamsiLabel,
                            value = AppStrings.formatDate(convertedTriple.shamsi, CalendarSystem.SHAMSI, settings.language)
                        )
                        ConvertedRowCard(
                            title = copy.qamariLabel,
                            value = AppStrings.formatDate(convertedTriple.qamari, CalendarSystem.QAMARI, settings.language)
                        )
                        ConvertedRowCard(
                            title = copy.gregorianLabel,
                            value = AppStrings.formatDate(convertedTriple.gregorian, CalendarSystem.GREGORIAN, settings.language)
                        )

                        if (occasions.isNotEmpty()) {
                            occasions.forEach { occ ->
                                val title = if (settings.language == AppLanguage.PASHTO) occ.titlePs else occ.titleEn
                                Text(
                                    text = "• $title",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Button(
                            onClick = { onOpenInCalendar(convertedJdn) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("converter_open_in_calendar"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(copy.navCalendar)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun StepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(onClick = onDecrement, shape = RoundedCornerShape(12.dp)) {
                Text("-", fontWeight = FontWeight.Bold)
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = onIncrement, shape = RoundedCornerShape(12.dp)) {
                Text("+", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ConvertedRowCard(title: String, value: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
