package com.example

import com.example.calendar.CalendarDate
import com.example.calendar.CalendarSystem
import com.example.calendar.TripleCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripleCalendarTest {

    @Test
    fun knownDatesConvertAccurately() {
        // 2026-03-21 = 1 Hamal 1405 (Saturday)
        val nawroz1405Jdn = TripleCalendar.gregorianToJdn(2026, 3, 21)
        val nawroz1405 = TripleCalendar.fromJdn(nawroz1405Jdn)
        assertEquals(CalendarDate(1405, 1, 1), nawroz1405.shamsi)
        assertEquals(0, nawroz1405.dayOfWeekIndex) // Saturday

        // 2025-03-20 = 30 Hoot 1403 (leap year 1403!)
        val end1403Jdn = TripleCalendar.gregorianToJdn(2025, 3, 20)
        val end1403 = TripleCalendar.fromJdn(end1403Jdn)
        assertEquals(CalendarDate(1403, 12, 30), end1403.shamsi)
        assertTrue(TripleCalendar.isShamsiLeapYear(1403))
        assertFalse(TripleCalendar.isShamsiLeapYear(1404))

        // 2026-12-09 = 18 Qaws/Leendai 1405 = 28 Jumada al-Thani 1448 (Wednesday = index 4)
        val dec9Jdn = TripleCalendar.gregorianToJdn(2026, 12, 9)
        val dec9 = TripleCalendar.fromJdn(dec9Jdn)
        assertEquals(CalendarDate(1405, 9, 18), dec9.shamsi)
        assertEquals(CalendarDate(1448, 6, 28), dec9.qamari)
        assertEquals(4, dec9.dayOfWeekIndex) // Wednesday
    }

    @Test
    fun roundTripConversionsAcross1000DaysAreConsistent() {
        val startJdn = TripleCalendar.gregorianToJdn(2024, 1, 1)
        for (offset in 0 until 1500) {
            val jdn = startJdn + offset
            val triple = TripleCalendar.fromJdn(jdn)
            assertEquals(jdn, TripleCalendar.toJdn(CalendarSystem.GREGORIAN, triple.gregorian.year, triple.gregorian.month, triple.gregorian.day))
            assertEquals(jdn, TripleCalendar.toJdn(CalendarSystem.SHAMSI, triple.shamsi.year, triple.shamsi.month, triple.shamsi.day))
            assertEquals(jdn, TripleCalendar.toJdn(CalendarSystem.QAMARI, triple.qamari.year, triple.qamari.month, triple.qamari.day))
        }
    }
}
