package com.example.calendar

import java.util.Calendar

enum class CalendarSystem {
    SHAMSI,
    GREGORIAN,
    QAMARI
}

data class CalendarDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

data class TripleDate(
    val jdn: Int,
    val shamsi: CalendarDate,
    val gregorian: CalendarDate,
    val qamari: CalendarDate,
    val dayOfWeekIndex: Int // 0 = Saturday, 1 = Sunday, ..., 6 = Friday
) {
    fun dateFor(system: CalendarSystem): CalendarDate = when (system) {
        CalendarSystem.SHAMSI -> shamsi
        CalendarSystem.GREGORIAN -> gregorian
        CalendarSystem.QAMARI -> qamari
    }
}

object TripleCalendar {

    private val SHAMSI_BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    fun todayJdn(): Int {
        val cal = Calendar.getInstance()
        return gregorianToJdn(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun fromJdn(jdn: Int, hijriOffsetDays: Int = 0): TripleDate {
        return TripleDate(
            jdn = jdn,
            shamsi = jdnToShamsi(jdn),
            gregorian = jdnToGregorian(jdn),
            qamari = jdnToQamari(jdn + hijriOffsetDays),
            dayOfWeekIndex = dayOfWeekFromJdn(jdn)
        )
    }

    fun toJdn(system: CalendarSystem, year: Int, month: Int, day: Int, hijriOffsetDays: Int = 0): Int {
        return when (system) {
            CalendarSystem.SHAMSI -> shamsiToJdn(year, month, day)
            CalendarSystem.GREGORIAN -> gregorianToJdn(year, month, day)
            CalendarSystem.QAMARI -> qamariToJdn(year, month, day) - hijriOffsetDays
        }
    }

    /** 0 = Saturday, 1 = Sunday, 2 = Monday, 3 = Tuesday, 4 = Wednesday, 5 = Thursday, 6 = Friday */
    fun dayOfWeekFromJdn(jdn: Int): Int {
        val mod = (jdn + 2) % 7
        return if (mod < 0) mod + 7 else mod
    }

    // --- Gregorian ---
    fun gregorianToJdn(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Int): CalendarDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return CalendarDate(year, month, day)
    }

    fun isGregorianLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun gregorianMonthLength(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeapYear(year)) 29 else 28
        else -> 30
    }

    // --- Solar Hijri (Shamsi) via astronomical Borkowski breaks ---
    private data class ShamsiCalc(val leap: Int, val gy: Int, val march: Int)

    private fun shamsiCal(jy: Int): ShamsiCalc {
        val gy = jy + 621
        var leapJ = -14
        var jp = SHAMSI_BREAKS[0]
        var jump = 0
        for (i in 1 until SHAMSI_BREAKS.size) {
            val jm = SHAMSI_BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4
        if ((jump % 33) == 4 && (jump - n) == 4) {
            leapJ += 1
        }
        val leapG = (gy / 4) - (((gy / 100) + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) {
            n = n - jump + ((jump + 4) / 33) * 33
        }
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return ShamsiCalc(leap, gy, march)
    }

    fun isShamsiLeapYear(year: Int): Boolean {
        return shamsiCal(year).leap == 0
    }

    fun shamsiMonthLength(year: Int, month: Int): Int {
        return when {
            month <= 6 -> 31
            month <= 11 -> 30
            else -> if (isShamsiLeapYear(year)) 30 else 29
        }
    }

    fun shamsiToJdn(year: Int, month: Int, day: Int): Int {
        val r = shamsiCal(year)
        val marchJdn = gregorianToJdn(r.gy, 3, r.march)
        val daysBeforeMonth = if (month <= 7) {
            (month - 1) * 31
        } else {
            6 * 31 + (month - 7) * 30
        }
        return marchJdn + daysBeforeMonth + (day - 1)
    }

    fun jdnToShamsi(jdn: Int): CalendarDate {
        val g = jdnToGregorian(jdn)
        var jy = g.year - 621
        var r = shamsiCal(jy)
        var jdn1f = gregorianToJdn(r.gy, 3, r.march)
        if (jdn < jdn1f) {
            jy -= 1
            r = shamsiCal(jy)
            jdn1f = gregorianToJdn(r.gy, 3, r.march)
        }
        val k = jdn - jdn1f
        val jm: Int
        val jd: Int
        if (k < 186) {
            jm = 1 + k / 31
            jd = 1 + (k % 31)
        } else {
            val k2 = k - 186
            jm = 7 + k2 / 30
            jd = 1 + (k2 % 30)
        }
        return CalendarDate(jy, jm, jd)
    }

    // --- Lunar Hijri (Qamari) ---
    fun qamariToJdn(year: Int, month: Int, day: Int): Int {
        return ((11 * year + 3) / 30) + 354 * year + 30 * month - ((month - 1) / 2) + day + 1948440 - 385
    }

    fun jdnToQamari(jdn: Int): CalendarDate {
        val l0 = jdn - 1948440 + 10632
        val n = (l0 - 1) / 10631
        val l1 = l0 - 10631 * n + 354
        val j = ((10985 - l1) / 5316) * ((50 * l1) / 17719) + (l1 / 5670) * ((43 * l1) / 15238)
        val l2 = l1 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val month = (24 * l2) / 709
        val day = l2 - (709 * month) / 24
        val year = 30 * n + j - 30
        return CalendarDate(year, month, day)
    }

    fun isQamariLeapYear(year: Int): Boolean {
        return ((11 * year + 14) % 30) < 11
    }

    fun qamariMonthLength(year: Int, month: Int): Int {
        return when {
            month % 2 == 1 -> 30
            month == 12 && isQamariLeapYear(year) -> 30
            else -> 29
        }
    }

    fun monthLength(system: CalendarSystem, year: Int, month: Int): Int = when (system) {
        CalendarSystem.SHAMSI -> shamsiMonthLength(year, month)
        CalendarSystem.GREGORIAN -> gregorianMonthLength(year, month)
        CalendarSystem.QAMARI -> qamariMonthLength(year, month)
    }
}
