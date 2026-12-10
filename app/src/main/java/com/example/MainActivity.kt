package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calendar.TripleCalendar
import com.example.data.BackgroundPreset
import com.example.data.ThemeMode
import com.example.i18n.AppLanguage
import com.example.i18n.uiCopy
import com.example.ui.CalendarViewModel
import com.example.ui.components.AddEventDialog
import com.example.ui.components.BackgroundLayer
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.SkCalendarTheme

enum class SkTab {
    TODAY,
    CALENDAR,
    CONVERTER,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkCalendarRoot()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkCalendarRoot(viewModel: CalendarViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedJdn by viewModel.selectedJdn.collectAsStateWithLifecycle()
    val viewedYearMonth by viewModel.viewedYearMonth.collectAsStateWithLifecycle()
    val eventsInMonth by viewModel.eventsForViewedMonth.collectAsStateWithLifecycle()
    val selectedDayEvents by viewModel.eventsForSelectedDay.collectAsStateWithLifecycle()
    val upcomingEvents by viewModel.upcomingEvents.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(SkTab.TODAY) }
    var showAddEventDialog by remember { mutableStateOf(false) }
    var dialogTargetJdn by remember { mutableStateOf(TripleCalendar.todayJdn()) }

    val copy = remember(settings.language) { uiCopy(settings.language) }
    val isCurrentlyDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    if (currentTab != SkTab.TODAY) {
        BackHandler {
            currentTab = SkTab.TODAY
        }
    }

    SkCalendarTheme(
        language = settings.language,
        themeMode = settings.themeMode
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            BackgroundLayer(settings = settings)

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    val overWallpaper = settings.backgroundPreset != BackgroundPreset.CLEAN_SOLID
                    val barContentColor = if (overWallpaper) Color.White else MaterialTheme.colorScheme.onSurface
                    CenterAlignedTopAppBar(
                        modifier = Modifier.statusBarsPadding(),
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = barContentColor,
                            actionIconContentColor = barContentColor,
                            navigationIconContentColor = barContentColor
                        ),
                        navigationIcon = {
                            Surface(
                                onClick = {
                                    viewModel.setLanguage(
                                        if (settings.language == AppLanguage.PASHTO) AppLanguage.ENGLISH else AppLanguage.PASHTO
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f),
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .testTag("quick_lang_toggle")
                            ) {
                                Text(
                                    text = if (settings.language == AppLanguage.PASHTO) "EN" else "پښتو",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = copy.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.toggleQuickNightMode(isCurrentlyDark) },
                                modifier = Modifier.testTag("quick_night_mode_toggle")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.80f)
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentlyDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = copy.themeModeLabel,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        NavigationBarItem(
                            selected = currentTab == SkTab.TODAY,
                            onClick = { currentTab = SkTab.TODAY },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == SkTab.TODAY) Icons.Filled.Schedule else Icons.Outlined.Schedule,
                                    contentDescription = copy.navToday
                                )
                            },
                            label = { Text(copy.navToday, maxLines = 1) },
                            modifier = Modifier.testTag("nav_today")
                        )
                        NavigationBarItem(
                            selected = currentTab == SkTab.CALENDAR,
                            onClick = { currentTab = SkTab.CALENDAR },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == SkTab.CALENDAR) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth,
                                    contentDescription = copy.navCalendar
                                )
                            },
                            label = { Text(copy.navCalendar, maxLines = 1) },
                            modifier = Modifier.testTag("nav_calendar")
                        )
                        NavigationBarItem(
                            selected = currentTab == SkTab.CONVERTER,
                            onClick = { currentTab = SkTab.CONVERTER },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == SkTab.CONVERTER) Icons.Filled.SwapHoriz else Icons.Outlined.SwapHoriz,
                                    contentDescription = copy.navConverter
                                )
                            },
                            label = { Text(copy.navConverter, maxLines = 1) },
                            modifier = Modifier.testTag("nav_converter")
                        )
                        NavigationBarItem(
                            selected = currentTab == SkTab.SETTINGS,
                            onClick = { currentTab = SkTab.SETTINGS },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == SkTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                    contentDescription = copy.navSettings
                                )
                            },
                            label = { Text(copy.navSettings, maxLines = 1) },
                            modifier = Modifier.testTag("nav_settings")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentTab) {
                        SkTab.TODAY -> TodayScreen(
                            settings = settings,
                            copy = copy,
                            upcomingEvents = upcomingEvents,
                            onAddEventToday = {
                                dialogTargetJdn = TripleCalendar.todayJdn()
                                showAddEventDialog = true
                            },
                            onDeleteEvent = { viewModel.deleteEvent(it) },
                            onOpenCalendar = { currentTab = SkTab.CALENDAR },
                            onOpenBackgroundSettings = { currentTab = SkTab.SETTINGS }
                        )

                        SkTab.CALENDAR -> CalendarScreen(
                            settings = settings,
                            copy = copy,
                            selectedJdn = selectedJdn,
                            viewedYearMonth = viewedYearMonth,
                            eventsInMonth = eventsInMonth,
                            selectedDayEvents = selectedDayEvents,
                            onSelectSystem = { viewModel.setPrimaryCalendar(it) },
                            onPreviousMonth = { viewModel.previousMonth() },
                            onNextMonth = { viewModel.nextMonth() },
                            onJumpToToday = { viewModel.jumpToToday() },
                            onSelectDay = { viewModel.selectDay(it) },
                            onAddEventForSelected = {
                                dialogTargetJdn = selectedJdn
                                showAddEventDialog = true
                            },
                            onDeleteEvent = { viewModel.deleteEvent(it) }
                        )

                        SkTab.CONVERTER -> ConverterScreen(
                            settings = settings,
                            copy = copy,
                            onOpenInCalendar = { jdn ->
                                viewModel.jumpToDate(jdn)
                                currentTab = SkTab.CALENDAR
                            }
                        )

                        SkTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            copy = copy,
                            onLanguageChange = { viewModel.setLanguage(it) },
                            onThemeModeChange = { viewModel.setThemeMode(it) },
                            onPrimaryCalendarChange = { viewModel.setPrimaryCalendar(it) },
                            onWeekStartChange = { viewModel.setWeekStart(it) },
                            onHijriOffsetChange = { viewModel.setHijriOffset(it) },
                            on24HourChange = { viewModel.set24HourClock(it) },
                            onShowAnalogChange = { viewModel.setShowAnalogClock(it) },
                            onBackgroundPresetChange = { viewModel.setBackgroundPreset(it) },
                            onBackgroundDimChange = { viewModel.setBackgroundDim(it) },
                            onCustomPhotoPicked = { uri -> viewModel.saveCustomMedia(uri, isVideo = false) },
                            onCustomVideoPicked = { uri -> viewModel.saveCustomMedia(uri, isVideo = true) },
                            onDailyNotifChange = { enabled, h, m -> viewModel.updateDailyNotification(enabled, h, m) },
                            onPersistentNotifChange = { viewModel.updatePersistentNotification(it) },
                            onSendTestNotification = { viewModel.sendTestNotification() }
                        )
                    }
                }
            }

            if (showAddEventDialog) {
                val targetTriple = remember(dialogTargetJdn, settings.hijriOffsetDays) {
                    TripleCalendar.fromJdn(dialogTargetJdn, settings.hijriOffsetDays)
                }
                AddEventDialog(
                    date = targetTriple,
                    primarySystem = settings.primaryCalendar,
                    language = settings.language,
                    copy = copy,
                    onDismiss = { showAddEventDialog = false },
                    onSave = { title, note, hour, minute, notify, colorIdx ->
                        viewModel.addEvent(
                            jdn = dialogTargetJdn,
                            title = title,
                            note = note,
                            hour = hour,
                            minute = minute,
                            notifyEnabled = notify,
                            colorIndex = colorIdx
                        )
                        showAddEventDialog = false
                    }
                )
            }
        }
    }
}
