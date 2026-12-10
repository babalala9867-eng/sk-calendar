package com.example.calendar

data class CalendarOccasion(
    val titleEn: String,
    val titlePs: String,
    val isHoliday: Boolean = false
)

object CalendarHolidays {

    fun occasionsFor(date: TripleDate): List<CalendarOccasion> {
        val list = mutableListOf<CalendarOccasion>()

        // Shamsi (Afghan) occasions
        when (date.shamsi.month to date.shamsi.day) {
            1 to 1 -> list.add(CalendarOccasion("Nawroz (Solar New Year)", "نوروز (لمریز نوی کال)", isHoliday = true))
            1 to 2 -> list.add(CalendarOccasion("Farmers' Day", "د بزګر ورځ", isHoliday = true))
            2 to 8 -> list.add(CalendarOccasion("Victory Day", "د جهاد د بري ورځ", isHoliday = true))
            5 to 28 -> list.add(CalendarOccasion("Afghan Independence Day", "د افغانستان د خپلواکۍ ورځ", isHoliday = true))
            6 to 18 -> list.add(CalendarOccasion("Martyrs' Day", "د شهیدانو ورځ", isHoliday = false))
            11 to 26 -> list.add(CalendarOccasion("Soviet Withdrawal Day", "د سرو لښکرو د وتلو ورځ", isHoliday = true))
            12 to 29 -> list.add(CalendarOccasion("Last Day of Shamsi Year", "د لمریز کال وروستۍ ورځ", isHoliday = false))
        }

        // Qamari (Islamic) occasions
        when (date.qamari.month to date.qamari.day) {
            1 to 1 -> list.add(CalendarOccasion("Islamic New Year (1 Muharram)", "د هجري قمري کال لومړۍ ورځ", isHoliday = true))
            1 to 10 -> list.add(CalendarOccasion("Day of Ashura", "د عاشورا ورځ", isHoliday = true))
            3 to 12 -> list.add(CalendarOccasion("Mawlid al-Nabi (PBUH)", "د نبوي میلاد مبارکه ورځ", isHoliday = true))
            7 to 27 -> list.add(CalendarOccasion("Isra and Mi'raj", "د معراج مبارکه شپه", isHoliday = false))
            8 to 15 -> list.add(CalendarOccasion("Shab-e-Barat", "د برات شپه", isHoliday = false))
            9 to 1 -> list.add(CalendarOccasion("First Day of Ramadan", "د روژې مبارکې میاشتې پیل", isHoliday = true))
            9 to 27 -> list.add(CalendarOccasion("Laylat al-Qadr (Observed)", "د قدر مبارکه شپه", isHoliday = false))
            10 to 1 -> list.add(CalendarOccasion("Eid al-Fitr", "د کوچني اختر لومړۍ ورځ", isHoliday = true))
            10 to 2 -> list.add(CalendarOccasion("Eid al-Fitr (Day 2)", "د کوچني اختر دوهمه ورځ", isHoliday = true))
            10 to 3 -> list.add(CalendarOccasion("Eid al-Fitr (Day 3)", "د کوچني اختر دریمه ورځ", isHoliday = true))
            12 to 9 -> list.add(CalendarOccasion("Day of Arafah", "د عرفې مبارکه ورځ", isHoliday = true))
            12 to 10 -> list.add(CalendarOccasion("Eid al-Adha", "د لوی اختر لومړۍ ورځ", isHoliday = true))
            12 to 11 -> list.add(CalendarOccasion("Eid al-Adha (Day 2)", "د لوی اختر دوهمه ورځ", isHoliday = true))
            12 to 12 -> list.add(CalendarOccasion("Eid al-Adha (Day 3)", "د لوی اختر دریمه ورځ", isHoliday = true))
        }

        // International / Gregorian occasions
        when (date.gregorian.month to date.gregorian.day) {
            1 to 1 -> list.add(CalendarOccasion("Gregorian New Year", "میلادي نوی کال", isHoliday = false))
            3 to 8 -> list.add(CalendarOccasion("International Women's Day", "د ښځو نړیواله ورځ", isHoliday = false))
            5 to 1 -> list.add(CalendarOccasion("International Workers' Day", "د کارګرانو نړیواله ورځ", isHoliday = false))
            9 to 21 -> list.add(CalendarOccasion("International Day of Peace", "د سولې نړیواله ورځ", isHoliday = false))
        }

        return list
    }
}
