package com.simpletodo.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DateTimeUtilsTest {

    @Test
    fun utcDateAndLocalTimeRoundTrip_preservesCalendarDayAndTime() {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 25, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val combinedLocal = DateTimeUtils.combineUtcDateAndLocalTime(
            utcDateMillis = utcCal.timeInMillis,
            hourOfDay = 14,
            minute = 35
        )

        val localCal = Calendar.getInstance().apply { timeInMillis = combinedLocal }
        assertEquals(2026, localCal.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, localCal.get(Calendar.MONTH))
        assertEquals(25, localCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(14, localCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(35, localCal.get(Calendar.MINUTE))

        val backToUtc = DateTimeUtils.localMillisToUtcDatePickerMillis(combinedLocal)
        assertEquals(utcCal.timeInMillis, backToUtc)
    }
}
