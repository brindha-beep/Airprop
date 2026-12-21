package com.example.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.DayOfWeek
import java.util.Locale

object AirPropDateTime {
  private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())
  private val shortDateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())
  private val shortMonthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.getDefault())
  private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a", Locale.getDefault())
  private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
  private val monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault())
  private val weekdayDateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", Locale.getDefault())
  private val inputFormatters = listOf(
    DateTimeFormatter.ISO_LOCAL_DATE,
    DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US),
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US),
    DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US),
    DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US),
    DateTimeFormatter.ofPattern("M/d/yyyy", Locale.US),
    DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US),
    DateTimeFormatter.ofPattern("d/M/yyyy", Locale.US),
    DateTimeFormatter.ofPattern("dd / MM / yyyy", Locale.US),
    DateTimeFormatter.ofPattern("MMM d", Locale.US),
    DateTimeFormatter.ofPattern("d MMM", Locale.US),
  )

  fun today(): LocalDate = LocalDate.now(ZoneId.systemDefault())

  fun formatDate(date: LocalDate): String = date.format(dateFormatter)

  fun formatShortDate(date: LocalDate): String = date.format(shortDateFormatter)

  fun formatShortMonth(date: LocalDate): String = date.format(shortMonthFormatter)

  fun formatToday(): String = formatDate(today())

  fun formatTodayWithWeekday(): String = today().format(weekdayDateFormatter)

  fun formatMonth(date: LocalDate): String = date.format(monthFormatter)

  fun formatTime(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalTime().format(timeFormatter)

  fun formatDateTime(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(dateTimeFormatter)

  fun formatDateDaysFromToday(days: Long): String = formatDate(today().plusDays(days))

  fun formatDateOrOriginal(value: String): String = parseDate(value)?.let(::formatDate) ?: value

  fun currentYear(): Int = today().year

  fun parseDate(value: String): LocalDate? {
    val rawValue = value.trim()
    if (rawValue.startsWith("Today", ignoreCase = true)) return today()
    val candidate = rawValue
      .substringBefore(" •")
      .substringBefore(" at ")
      .replace(Regex(",\\s*\\d{1,2}:\\d{2}\\s*[AP]M$", RegexOption.IGNORE_CASE), "")
      .replace(Regex(",\\s*Just now$", RegexOption.IGNORE_CASE), "")
    if (candidate.isEmpty()) return null
    return inputFormatters.firstNotNullOfOrNull { formatter ->
      try {
        LocalDate.parse(candidate, formatter)
      } catch (_: DateTimeParseException) {
        try {
          LocalDate.parse("$candidate ${today().year}", DateTimeFormatter.ofPattern("MMM d yyyy", Locale.US))
        } catch (_: DateTimeParseException) {
          try {
            LocalDate.parse("$candidate ${today().year}", DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US))
          } catch (_: DateTimeParseException) {
            null
          }
        }
      }
    }
  }

  fun isWithinCurrentWeek(date: LocalDate, today: LocalDate = today()): Boolean {
    val firstDay = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val lastDay = firstDay.plusDays(6)
    return !date.isBefore(firstDay) && !date.isAfter(lastDay)
  }

  fun isWithinDateRange(date: LocalDate, range: String, today: LocalDate = today()): Boolean {
    if (date.isAfter(today)) return false
    val firstDay = when (range) {
      "This Month" -> YearMonth.from(today).atDay(1)
      "Last 30 Days" -> today.minusDays(29)
      "This Quarter" -> today.withMonth(((today.monthValue - 1) / 3) * 3 + 1).withDayOfMonth(1)
      "Year to Date" -> today.withDayOfYear(1)
      else -> return true
    }
    return !date.isBefore(firstDay)
  }

  fun isWithinDateRange(epochMillis: Long, range: String, today: LocalDate = today()): Boolean {
    val date = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
    return isWithinDateRange(date, range, today)
  }
}

@Composable
fun rememberCurrentDate(): LocalDate {
  val currentDate = produceState(initialValue = AirPropDateTime.today()) {
    while (true) {
      value = AirPropDateTime.today()
      delay(60_000L)
    }
  }
  return currentDate.value
}
