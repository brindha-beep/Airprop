package com.example

import com.example.util.AirPropDateTime
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AirPropDateTimeTest {
  @Test
  fun formatsDateAndParsesSupportedLegacyInputs() {
    val date = LocalDate.of(2026, 12, 19)

    assertEquals("19 Dec 2026", AirPropDateTime.formatDate(date))
    assertEquals(date, AirPropDateTime.parseDate("12/19/2026"))
    assertEquals(date, AirPropDateTime.parseDate("19 / 12 / 2026"))
    assertEquals(date, AirPropDateTime.parseDate("Dec 19, 2026, 4:15 PM"))
    assertEquals(date, AirPropDateTime.parseDate("19 Dec 2026 • 4:15 PM"))
    assertNull(AirPropDateTime.parseDate("not a date"))
  }

  @Test
  fun dateRangesUseCalendarBoundariesAndExcludeFutureDates() {
    val today = LocalDate.of(2026, 12, 19)

    assertTrue(AirPropDateTime.isWithinDateRange(LocalDate.of(2026, 12, 1), "This Month", today))
    assertFalse(AirPropDateTime.isWithinDateRange(LocalDate.of(2026, 11, 30), "This Month", today))
    assertTrue(AirPropDateTime.isWithinDateRange(LocalDate.of(2026, 11, 20), "Last 30 Days", today))
    assertFalse(AirPropDateTime.isWithinDateRange(LocalDate.of(2026, 11, 19), "Last 30 Days", today))
    assertTrue(AirPropDateTime.isWithinDateRange(LocalDate.of(2026, 10, 1), "This Quarter", today))
    assertFalse(AirPropDateTime.isWithinDateRange(LocalDate.of(2026, 9, 30), "This Quarter", today))
    assertFalse(AirPropDateTime.isWithinDateRange(LocalDate.of(2026, 12, 20), "Year to Date", today))
  }

  @Test
  fun currentDayAndWeekFiltersFollowTheProvidedDate() {
    val today = LocalDate.of(2026, 12, 19)

    assertEquals(AirPropDateTime.today(), AirPropDateTime.parseDate("Today, 10 Dec"))
    assertTrue(AirPropDateTime.isWithinCurrentWeek(LocalDate.of(2026, 12, 14), today))
    assertTrue(AirPropDateTime.isWithinCurrentWeek(LocalDate.of(2026, 12, 20), today))
    assertFalse(AirPropDateTime.isWithinCurrentWeek(LocalDate.of(2026, 12, 21), today))
  }
}
