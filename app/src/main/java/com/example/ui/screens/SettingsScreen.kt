package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.CalendarSystem
import com.example.data.BackgroundPreset
import com.example.data.ThemeMode
import com.example.data.UserSettings
import com.example.data.WeekStart
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.UiCopy
import com.example.notifications.NotificationHelper
import java.io.File

@Composable
fun SettingsScreen(
    settings: UserSettings,
    copy: UiCopy,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPrimaryCalendarChange: (CalendarSystem) -> Unit,
    onWeekStartChange: (WeekStart) -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    on24HourChange: (Boolean) -> Unit,
    onShowAnalogChange: (Boolean) -> Unit,
    onBackgroundPresetChange: (BackgroundPreset) -> Unit,
    onBackgroundDimChange: (Float) -> Unit,
    onCustomPhotoPicked: (android.net.Uri) -> Unit,
    onCustomVideoPicked: (android.net.Uri) -> Unit,
    onDailyNotifChange: (Boolean, Int?, Int?) -> Unit,
    onPersistentNotifChange: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasNotifPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    var showNotifTimeDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasNotifPermission = granted
            if (granted) {
                onDailyNotifChange(true, settings.dailyNotifHour, settings.dailyNotifMinute)
            }
        }
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onCustomPhotoPicked) }
    )

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onCustomVideoPicked) }
    )

    val bgOptions = remember(copy) {
        listOf(
            BackgroundPreset.MOTION_AURORA to copy.bgMotionAurora,
            BackgroundPreset.MOTION_STARS to copy.bgMotionStars,
            BackgroundPreset.MOTION_DAWN to copy.bgMotionDawn,
            BackgroundPreset.PHOTO_HINDUKUSH to copy.bgPhotoHindukush,
            BackgroundPreset.PHOTO_EMERALD to copy.bgPhotoEmerald,
            BackgroundPreset.PHOTO_MEADOW to copy.bgPhotoMeadow,
            BackgroundPreset.CLEAN_SOLID to copy.bgCleanSolid
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Language & Night Mode
            item {
                SettingsSectionCard(
                    title = copy.sectionAppearance,
                    icon = Icons.Filled.Language
                ) {
                    Text(
                        text = copy.languageLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.language == AppLanguage.PASHTO,
                            onClick = { onLanguageChange(AppLanguage.PASHTO) },
                            label = { Text(copy.pashtoOption) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_pashto_chip")
                        )
                        FilterChip(
                            selected = settings.language == AppLanguage.ENGLISH,
                            onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                            label = { Text(copy.englishOption) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_english_chip")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = copy.themeModeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeModeChip(
                            selected = settings.themeMode == ThemeMode.SYSTEM,
                            label = copy.themeSystem,
                            onClick = { onThemeModeChange(ThemeMode.SYSTEM) },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModeChip(
                            selected = settings.themeMode == ThemeMode.LIGHT,
                            label = copy.themeLight,
                            onClick = { onThemeModeChange(ThemeMode.LIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModeChip(
                            selected = settings.themeMode == ThemeMode.DARK,
                            label = copy.themeDark,
                            onClick = { onThemeModeChange(ThemeMode.DARK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Background Studio (Live Motion, Wallpapers, Custom Photo, Custom Video)
            item {
                SettingsSectionCard(
                    title = copy.sectionBackground,
                    icon = Icons.Filled.Wallpaper
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(bgOptions) { (preset, label) ->
                            BackgroundPreviewTile(
                                preset = preset,
                                label = label,
                                selected = settings.backgroundPreset == preset,
                                onClick = { onBackgroundPresetChange(preset) }
                            )
                        }
                    }

                    // Active custom photo/video badge if set
                    if (settings.backgroundPreset == BackgroundPreset.CUSTOM_PHOTO ||
                        settings.backgroundPreset == BackgroundPreset.CUSTOM_VIDEO
                    ) {
                        val isVideo = settings.backgroundPreset == BackgroundPreset.CUSTOM_VIDEO
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (isVideo) copy.bgCustomVideo else copy.bgCustomPhoto,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_photo_bg_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.pickPhotoBg, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = {
                                videoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_video_bg_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(copy.pickVideoBg, maxLines = 1)
                        }
                    }

                    if (settings.backgroundPreset != BackgroundPreset.CLEAN_SOLID) {
                        Column {
                            Text(
                                text = "${copy.backgroundDimLabel}: ${
                                    AppStrings.localizeDigits("${(settings.backgroundDim * 100).toInt()}%", settings.language)
                                }",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = settings.backgroundDim,
                                onValueChange = onBackgroundDimChange,
                                valueRange = 0.15f..0.85f
                            )
                        }
                    }

                    TextButton(
                        onClick = { onBackgroundPresetChange(BackgroundPreset.MOTION_AURORA) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(copy.resetBg)
                    }
                }
            }

            // 3. Calendar & Clock Options
            item {
                SettingsSectionCard(
                    title = copy.sectionCalendar,
                    icon = Icons.Filled.Schedule
                ) {
                    Text(
                        text = copy.primaryCalendarLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CalendarSystem.entries.forEach { sys ->
                            FilterChip(
                                selected = settings.primaryCalendar == sys,
                                onClick = { onPrimaryCalendarChange(sys) },
                                label = { Text(AppStrings.systemLabel(sys, settings.language), maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(
                        text = copy.weekStartLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.weekStart == WeekStart.SATURDAY,
                            onClick = { onWeekStartChange(WeekStart.SATURDAY) },
                            label = { Text(copy.weekStartSat, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = settings.weekStart == WeekStart.SUNDAY,
                            onClick = { onWeekStartChange(WeekStart.SUNDAY) },
                            label = { Text(copy.weekStartSun, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = settings.weekStart == WeekStart.MONDAY,
                            onClick = { onWeekStartChange(WeekStart.MONDAY) },
                            label = { Text(copy.weekStartMon, maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Qamari moon-sighting offset
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = copy.hijriAdjustmentLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onHijriOffsetChange(settings.hijriOffsetDays - 1) },
                                enabled = settings.hijriOffsetDays > -2,
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("-") }
                            Text(
                                text = AppStrings.localizeDigits(
                                    if (settings.hijriOffsetDays > 0) "+${settings.hijriOffsetDays}" else "${settings.hijriOffsetDays}",
                                    settings.language
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedButton(
                                onClick = { onHijriOffsetChange(settings.hijriOffsetDays + 1) },
                                enabled = settings.hijriOffsetDays < 2,
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("+") }
                        }
                    }

                    SwitchRow(
                        title = copy.clockFormat24h,
                        checked = settings.is24HourClock,
                        onCheckedChange = on24HourChange
                    )

                    SwitchRow(
                        title = copy.showAnalogClock,
                        checked = settings.showAnalogClock,
                        onCheckedChange = onShowAnalogChange
                    )
                }
            }

            // 4. Mobile Notifications
            item {
                SettingsSectionCard(
                    title = copy.sectionNotifications,
                    icon = Icons.Filled.NotificationsActive
                ) {
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = copy.notifPermissionNeeded,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                                ) {
                                    Text(copy.grantPermission)
                                }
                            }
                        }
                    }

                    SwitchRow(
                        title = copy.dailyNotifTitle,
                        subtitle = copy.dailyNotifDesc,
                        checked = settings.dailyNotifEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onDailyNotifChange(enabled, null, null)
                            }
                        }
                    )

                    if (settings.dailyNotifEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = copy.notifTimeLabel, style = MaterialTheme.typography.bodyMedium)
                            OutlinedButton(
                                onClick = { showNotifTimeDialog = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    AppStrings.localizeDigits(
                                        String.format("%02d:%02d", settings.dailyNotifHour, settings.dailyNotifMinute),
                                        settings.language
                                    ),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    SwitchRow(
                        title = copy.persistentNotifTitle,
                        subtitle = copy.persistentNotifDesc,
                        checked = settings.persistentNotifEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onPersistentNotifChange(enabled)
                            }
                        }
                    )

                    Button(
                        onClick = {
                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                                Toast.makeText(context, copy.testNotifSent, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_test_notification_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(copy.testNotification)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    if (showNotifTimeDialog) {
        var tempHour by remember { mutableIntStateOf(settings.dailyNotifHour) }
        var tempMin by remember { mutableIntStateOf(settings.dailyNotifMinute) }
        AlertDialog(
            onDismissRequest = { showNotifTimeDialog = false },
            title = { Text(copy.notifTimeLabel) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { tempHour = (tempHour + 23) % 24 }) { Text("-") }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = AppStrings.localizeDigits(String.format("%02d:%02d", tempHour, tempMin), settings.language),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedButton(onClick = { tempHour = (tempHour + 1) % 24 }) { Text("+") }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(onClick = { tempMin = (tempMin + 15) % 60 }) { Text(":15") }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onDailyNotifChange(true, tempHour, tempMin)
                    showNotifTimeDialog = false
                }) {
                    Text(copy.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotifTimeDialog = false }) { Text(copy.cancel) }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun ThemeModeChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        modifier = modifier
    )
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun BackgroundPreviewTile(
    preset: BackgroundPreset,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(84.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 104.dp)
                .clip(RoundedCornerShape(16.dp))
                .then(
                    if (selected) {
                        Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                    } else {
                        Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when (preset) {
                BackgroundPreset.MOTION_AURORA -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0xFF0B3B31), Color(0xFF18A081), Color(0xFFE8B954))))
                    )
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                }
                BackgroundPreset.MOTION_STARS -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0xFF040812), Color(0xFF152946))))
                    )
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFFF3D48A))
                }
                BackgroundPreset.MOTION_DAWN -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0xFF282038), Color(0xFFE07368), Color(0xFFF7B963))))
                    )
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.White)
                }
                BackgroundPreset.PHOTO_HINDUKUSH -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_bg_hindukush),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                BackgroundPreset.PHOTO_EMERALD -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_bg_emerald_arch),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                BackgroundPreset.PHOTO_MEADOW -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_bg_meadow_dawn),
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}
