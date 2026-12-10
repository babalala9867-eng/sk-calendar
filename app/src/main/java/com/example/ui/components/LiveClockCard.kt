package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calendar.CalendarSystem
import com.example.calendar.TripleDate
import com.example.data.UserSettings
import com.example.i18n.AppStrings
import com.example.i18n.UiCopy
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiveClockHeroCard(
    today: TripleDate,
    settings: UserSettings,
    copy: UiCopy,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val remainder = 1000L - (nowMillis % 1000L)
            delay(remainder.coerceAtLeast(100L))
        }
    }

    val cal = remember(nowMillis) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val displayHour = if (settings.is24HourClock) {
        hour24
    } else {
        val h12 = hour24 % 12
        if (h12 == 0) 12 else h12
    }
    val amPm = if (!settings.is24HourClock) {
        if (hour24 < 12) copy.amLabel else copy.pmLabel
    } else ""

    val timeStr = AppStrings.localizeDigits(
        String.format("%02d:%02d:%02d", displayHour, minute, second),
        settings.language
    )

    val surfaceColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
    val borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = surfaceColor,
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = AppStrings.weekdayFull(today.dayOfWeekIndex, settings.language),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = copy.offlineBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = timeStr,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            letterSpacing = (-0.5).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (amPm.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = amPm,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val primaryDate = today.dateFor(settings.primaryCalendar)
                    Text(
                        text = AppStrings.formatDate(primaryDate, settings.primaryCalendar, settings.language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (settings.showAnalogClock) {
                    Spacer(modifier = Modifier.width(12.dp))
                    AnalogClockDial(
                        hour24 = hour24,
                        minute = minute,
                        second = second,
                        modifier = Modifier.size(92.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TripleDateChip(
                    label = copy.shamsiLabel,
                    value = AppStrings.formatDate(today.shamsi, CalendarSystem.SHAMSI, settings.language),
                    isPrimary = settings.primaryCalendar == CalendarSystem.SHAMSI,
                    modifier = Modifier.weight(1f)
                )
                TripleDateChip(
                    label = copy.qamariLabel,
                    value = AppStrings.formatDate(today.qamari, CalendarSystem.QAMARI, settings.language),
                    isPrimary = settings.primaryCalendar == CalendarSystem.QAMARI,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            TripleDateChip(
                label = copy.gregorianLabel,
                value = AppStrings.formatDate(today.gregorian, CalendarSystem.GREGORIAN, settings.language),
                isPrimary = settings.primaryCalendar == CalendarSystem.GREGORIAN,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TripleDateChip(
    label: String,
    value: String,
    isPrimary: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isPrimary) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        }
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun AnalogClockDial(
    hour24: Int,
    minute: Int,
    second: Int,
    modifier: Modifier = Modifier
) {
    val dialBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val ringColor = MaterialTheme.colorScheme.primary
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val handColor = MaterialTheme.colorScheme.onSurface
    val secondHandColor = MaterialTheme.colorScheme.secondary

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f - 4.dp.toPx()

        drawCircle(color = dialBg, radius = radius, center = center)
        drawCircle(color = ringColor.copy(alpha = 0.65f), radius = radius, center = center, style = Stroke(width = 2.dp.toPx()))

        for (i in 0 until 12) {
            val angle = (i * 30.0 - 90.0) * PI / 180.0
            val inner = radius * if (i % 3 == 0) 0.76f else 0.84f
            val outer = radius * 0.94f
            drawLine(
                color = if (i % 3 == 0) ringColor else tickColor,
                start = Offset(center.x + (inner * cos(angle)).toFloat(), center.y + (inner * sin(angle)).toFloat()),
                end = Offset(center.x + (outer * cos(angle)).toFloat(), center.y + (outer * sin(angle)).toFloat()),
                strokeWidth = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val hourAngle = (((hour24 % 12) + minute / 60f) * 30.0 - 90.0) * PI / 180.0
        val minAngle = ((minute + second / 60f) * 6.0 - 90.0) * PI / 180.0
        val secAngle = (second * 6.0 - 90.0) * PI / 180.0

        drawLine(
            color = handColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.50f * cos(hourAngle)).toFloat(),
                center.y + (radius * 0.50f * sin(hourAngle)).toFloat()
            ),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = handColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.72f * cos(minAngle)).toFloat(),
                center.y + (radius * 0.72f * sin(minAngle)).toFloat()
            ),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawLine(
            color = secondHandColor,
            start = center,
            end = Offset(
                center.x + (radius * 0.80f * cos(secAngle)).toFloat(),
                center.y + (radius * 0.80f * sin(secAngle)).toFloat()
            ),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawCircle(color = secondHandColor, radius = 3.2.dp.toPx(), center = center)
    }
}
