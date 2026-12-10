package com.example.i18n

import com.example.calendar.CalendarDate
import com.example.calendar.CalendarSystem
import com.example.calendar.TripleDate

enum class AppLanguage {
    PASHTO,
    ENGLISH
}

object AppStrings {

    val shamsiMonthsPs = listOf(
        "وری", "غویی", "غبرګولی", "چنګاښ", "زمری", "وږی",
        "تله", "لړم", "لیندۍ", "مرغومی", "سلواغه", "کب"
    )

    val shamsiMonthsEn = listOf(
        "Hamal", "Sawr", "Jawza", "Saratan", "Asad", "Sunbula",
        "Mizan", "Aqrab", "Qaws", "Jadi", "Dalwa", "Hoot"
    )

    val gregorianMonthsPs = listOf(
        "جنوري", "فبروري", "مارچ", "اپریل", "مې", "جون",
        "جولای", "اګست", "سپتمبر", "اکتوبر", "نومبر", "دسمبر"
    )

    val gregorianMonthsEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    val qamariMonthsPs = listOf(
        "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثاني", "جمادی‌الاول", "جمادی‌الثاني",
        "رجب", "شعبان", "رمضان", "شوال", "ذوالقعده", "ذوالحجه"
    )

    val qamariMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' I", "Rabi' II", "Jumada I", "Jumada II",
        "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    // Index 0 = Saturday .. 6 = Friday
    val weekdaysFullPs = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    val weekdaysShortPs = listOf(
        "ش", "ی", "د", "س", "چ", "پ", "ج"
    )

    val weekdaysFullEn = listOf(
        "Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    )

    val weekdaysShortEn = listOf(
        "Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri"
    )

    fun monthName(system: CalendarSystem, month: Int, lang: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return when (system) {
            CalendarSystem.SHAMSI -> if (lang == AppLanguage.PASHTO) shamsiMonthsPs[idx] else shamsiMonthsEn[idx]
            CalendarSystem.GREGORIAN -> if (lang == AppLanguage.PASHTO) gregorianMonthsPs[idx] else gregorianMonthsEn[idx]
            CalendarSystem.QAMARI -> if (lang == AppLanguage.PASHTO) qamariMonthsPs[idx] else qamariMonthsEn[idx]
        }
    }

    fun weekdayFull(dayOfWeekIndex: Int, lang: AppLanguage): String {
        val idx = dayOfWeekIndex.coerceIn(0, 6)
        return if (lang == AppLanguage.PASHTO) weekdaysFullPs[idx] else weekdaysFullEn[idx]
    }

    fun weekdayShort(dayOfWeekIndex: Int, lang: AppLanguage): String {
        val idx = dayOfWeekIndex.coerceIn(0, 6)
        return if (lang == AppLanguage.PASHTO) weekdaysShortPs[idx] else weekdaysShortEn[idx]
    }

    fun formatDate(date: CalendarDate, system: CalendarSystem, lang: AppLanguage): String {
        val mName = monthName(system, date.month, lang)
        return "${localizeDigits(date.day.toString(), lang)} $mName ${localizeDigits(date.year.toString(), lang)}"
    }

    fun formatTripleSummary(date: TripleDate, lang: AppLanguage): String {
        val s = formatDate(date.shamsi, CalendarSystem.SHAMSI, lang)
        val q = formatDate(date.qamari, CalendarSystem.QAMARI, lang)
        val g = formatDate(date.gregorian, CalendarSystem.GREGORIAN, lang)
        return "$s  •  $q  •  $g"
    }

    fun localizeDigits(input: String, lang: AppLanguage): String {
        if (lang == AppLanguage.ENGLISH) return input
        val pashtoDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
        val sb = StringBuilder(input.length)
        for (c in input) {
            if (c in '0'..'9') {
                sb.append(pashtoDigits[c - '0'])
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    fun systemLabel(system: CalendarSystem, lang: AppLanguage): String = when (system) {
        CalendarSystem.SHAMSI -> if (lang == AppLanguage.PASHTO) "لمریز (شمسي)" else "Shamsi (Solar)"
        CalendarSystem.GREGORIAN -> if (lang == AppLanguage.PASHTO) "میلادي" else "Gregorian"
        CalendarSystem.QAMARI -> if (lang == AppLanguage.PASHTO) "قمري (هجري)" else "Qamari (Hijri)"
    }
}

data class UiCopy(
    val appTitle: String,
    val navToday: String,
    val navCalendar: String,
    val navConverter: String,
    val navSettings: String,
    val today: String,
    val jumpToToday: String,
    val liveClock: String,
    val shamsiLabel: String,
    val qamariLabel: String,
    val gregorianLabel: String,
    val occasionsTitle: String,
    val eventsTitle: String,
    val noEventsYet: String,
    val addEvent: String,
    val eventTitleHint: String,
    val eventNoteHint: String,
    val eventTimeLabel: String,
    val remindMe: String,
    val save: String,
    val cancel: String,
    val delete: String,
    val converterTitle: String,
    val converterSubtitle: String,
    val sourceCalendar: String,
    val year: String,
    val month: String,
    val day: String,
    val convertResult: String,
    val settingsTitle: String,
    val sectionAppearance: String,
    val languageLabel: String,
    val pashtoOption: String,
    val englishOption: String,
    val themeModeLabel: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val sectionCalendar: String,
    val primaryCalendarLabel: String,
    val weekStartLabel: String,
    val weekStartSat: String,
    val weekStartSun: String,
    val weekStartMon: String,
    val hijriAdjustmentLabel: String,
    val clockFormat24h: String,
    val showAnalogClock: String,
    val sectionBackground: String,
    val backgroundDimLabel: String,
    val pickPhotoBg: String,
    val pickVideoBg: String,
    val resetBg: String,
    val bgMotionAurora: String,
    val bgMotionStars: String,
    val bgMotionDawn: String,
    val bgPhotoHindukush: String,
    val bgPhotoEmerald: String,
    val bgPhotoMeadow: String,
    val bgCleanSolid: String,
    val bgCustomPhoto: String,
    val bgCustomVideo: String,
    val sectionNotifications: String,
    val dailyNotifTitle: String,
    val dailyNotifDesc: String,
    val persistentNotifTitle: String,
    val persistentNotifDesc: String,
    val notifTimeLabel: String,
    val testNotification: String,
    val notifPermissionNeeded: String,
    val grantPermission: String,
    val testNotifSent: String,
    val holidayBadge: String,
    val offlineBadge: String,
    val amLabel: String,
    val pmLabel: String
)

fun uiCopy(lang: AppLanguage): UiCopy = if (lang == AppLanguage.PASHTO) {
    UiCopy(
        appTitle = "SK کلینډر",
        navToday = "نن او ساعت",
        navCalendar = "کلینډر",
        navConverter = "بدلونکی",
        navSettings = "سیټینګ",
        today = "نن",
        jumpToToday = "نن ته ستنېدل",
        liveClock = "ژوندی ساعت",
        shamsiLabel = "لمریز (شمسي)",
        qamariLabel = "قمري (هجري)",
        gregorianLabel = "میلادي",
        occasionsTitle = "مهمې ورځې او رخصتۍ",
        eventsTitle = "یادښتونه او برنامې",
        noEventsYet = "په دې ورځ کوم یادښت نه شته. د نوې برنامې اضافه کولو لپاره + تڼۍ کېکاږئ.",
        addEvent = "نوی یادښت",
        eventTitleHint = "د یادښت سرلیک (مثلاً: ناسته، رخصتي...)",
        eventNoteHint = "نور تفصیل (اختیاري)",
        eventTimeLabel = "د یادونې وخت",
        remindMe = "موبایل نوټیفیکیشن راوړي",
        save = "خوندي کول",
        cancel = "لغوه",
        delete = "لرې کول",
        converterTitle = "د تاریخ بدلونکی",
        converterSubtitle = "لمریز، قمري او میلادي تاریخونه په بشپړه توګه آفلاین سره واړوئ",
        sourceCalendar = "اصلي تقویم وټاکئ",
        year = "کال",
        month = "میاشت",
        day = "ورځ",
        convertResult = "پایلې په درې واړو تقویمونو کې",
        settingsTitle = "سیټینګ او تنظیمات",
        sectionAppearance = "ژبه او بڼه (نایټ موډ)",
        languageLabel = "د اپلیکیشن ژبه",
        pashtoOption = "پښتو",
        englishOption = "English",
        themeModeLabel = "د شپې حالت (Night Mode)",
        themeSystem = "سیسټم",
        themeLight = "روښانه",
        themeDark = "شپه (تور)",
        sectionCalendar = "د تقویم او ساعت تنظیمات",
        primaryCalendarLabel = "اصلي تقویم",
        weekStartLabel = "د اونۍ پیل",
        weekStartSat = "شنبه",
        weekStartSun = "یکشنبه",
        weekStartMon = "دوشنبه",
        hijriAdjustmentLabel = "د قمري تاریخ تنظیم (ورځې)",
        clockFormat24h = "۲۴ ساعته بڼه",
        showAnalogClock = "عقربه‌يي ساعت ښودل",
        sectionBackground = "بیګراونډ سکرین (روان، ویډیو، عکس)",
        backgroundDimLabel = "د شالید تیاره کچه",
        pickPhotoBg = "له ګالري عکس",
        pickVideoBg = "له ګالري ویډیو",
        resetBg = "معیاري ته ستنول",
        bgMotionAurora = "روان شنه څپه",
        bgMotionStars = "روان ستوري",
        bgMotionDawn = "روان سهار",
        bgPhotoHindukush = "هندوکش غرونه",
        bgPhotoEmerald = "زمرد محراب",
        bgPhotoMeadow = "زرغون سهار",
        bgCleanSolid = "ساده رسمي",
        bgCustomPhoto = "شخصي عکس",
        bgCustomVideo = "شخصي ویډیو",
        sectionNotifications = "د موبایل نوټیفیکیشن",
        dailyNotifTitle = "ورځنی سهارنی نوټیفیکیشن",
        dailyNotifDesc = "هره ورځ ستاسو موبایل ته درې واړه نېټې راوړي",
        persistentNotifTitle = "په نوټیفیکیشن بار کې د نن نېټه",
        persistentNotifDesc = "د موبایل په پورتنۍ برخه کې نننۍ نېټه تل ښيي",
        notifTimeLabel = "د ورځني خبرتیا وخت",
        testNotification = "ازمایښتي نوټیفیکیشن راوړه",
        notifPermissionNeeded = "د نوټیفیکیشن لېږلو لپاره اجازه اړینه ده",
        grantPermission = "اجازه ورکړئ",
        testNotifSent = "نوټیفیکیشن ستاسو موبایل ته ولېږل شو",
        holidayBadge = "رخصتي",
        offlineBadge = "بشپړ آفلاین",
        amLabel = "سهار",
        pmLabel = "ماښام"
    )
} else {
    UiCopy(
        appTitle = "SK Calendar",
        navToday = "Today",
        navCalendar = "Calendar",
        navConverter = "Convert",
        navSettings = "Settings",
        today = "Today",
        jumpToToday = "Back to Today",
        liveClock = "Live Clock",
        shamsiLabel = "Shamsi (Solar)",
        qamariLabel = "Qamari (Hijri)",
        gregorianLabel = "Gregorian",
        occasionsTitle = "Occasions & Holidays",
        eventsTitle = "Notes & Reminders",
        noEventsYet = "No notes or events for this day. Tap + to add a reminder.",
        addEvent = "New Event",
        eventTitleHint = "Event title (e.g., Meeting, Appointment...)",
        eventNoteHint = "Details or notes (optional)",
        eventTimeLabel = "Reminder time",
        remindMe = "Send mobile notification",
        save = "Save",
        cancel = "Cancel",
        delete = "Delete",
        converterTitle = "Date Converter",
        converterSubtitle = "Convert seamlessly between Shamsi, Qamari, and Gregorian offline",
        sourceCalendar = "Source Calendar",
        year = "Year",
        month = "Month",
        day = "Day",
        convertResult = "Converted Dates",
        settingsTitle = "Settings",
        sectionAppearance = "Language & Night Mode",
        languageLabel = "App Language",
        pashtoOption = "پښتو",
        englishOption = "English",
        themeModeLabel = "Theme & Night Mode",
        themeSystem = "System",
        themeLight = "Light",
        themeDark = "Night Mode",
        sectionCalendar = "Calendar & Clock",
        primaryCalendarLabel = "Primary Calendar",
        weekStartLabel = "Start of Week",
        weekStartSat = "Saturday",
        weekStartSun = "Sunday",
        weekStartMon = "Monday",
        hijriAdjustmentLabel = "Qamari Day Offset",
        clockFormat24h = "24-Hour Clock",
        showAnalogClock = "Show Analog Clock Dial",
        sectionBackground = "Background Screen (Live, Video & Photo)",
        backgroundDimLabel = "Overlay Contrast",
        pickPhotoBg = "Pick Photo",
        pickVideoBg = "Pick Video",
        resetBg = "Reset Default",
        bgMotionAurora = "Live Aurora",
        bgMotionStars = "Live Starfield",
        bgMotionDawn = "Live Dawn",
        bgPhotoHindukush = "Hindu Kush",
        bgPhotoEmerald = "Emerald Arch",
        bgPhotoMeadow = "Morning Hills",
        bgCleanSolid = "Clean Official",
        bgCustomPhoto = "Custom Photo",
        bgCustomVideo = "Custom Video",
        sectionNotifications = "Mobile Notifications",
        dailyNotifTitle = "Daily Morning Date Alert",
        dailyNotifDesc = "Sends today's Shamsi, Qamari & Gregorian date to your phone",
        persistentNotifTitle = "Status Bar Today Date",
        persistentNotifDesc = "Keep today's triple date visible in your notification shade",
        notifTimeLabel = "Daily Alert Time",
        testNotification = "Send Test Notification",
        notifPermissionNeeded = "Notification permission is required to alert you",
        grantPermission = "Grant Permission",
        testNotifSent = "Notification sent to your device",
        holidayBadge = "Holiday",
        offlineBadge = "100% Offline",
        amLabel = "AM",
        pmLabel = "PM"
    )
}
