package `in`.wizhy.calendar.domain.validation

import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.domain.recurrence.RecurrenceEndType
import `in`.wizhy.calendar.domain.recurrence.RecurrenceRule
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

data class EventValidationResult(
    val titleError: String? = null,
    val timingError: String? = null,
    val calendarError: String? = null,
    val recurrenceError: String? = null,
) {
    val isValid: Boolean
        get() = titleError == null && timingError == null && calendarError == null && recurrenceError == null
}

/**
 * Validates user-entered event fields without silently mutating dates or times.
 */
object EventValidator {

    fun validate(
        title: String,
        timing: EventTiming,
        calendarId: Long,
        recurrenceRule: RecurrenceRule? = null,
        disallowPast: Boolean = false,
        nowInstant: Instant = Instant.now(),
        today: LocalDate = LocalDate.now(),
    ): EventValidationResult {
        val titleError = when {
            title.isBlank() -> "Event title is required."
            title.length > 200 -> "Event title must be 200 characters or fewer."
            else -> null
        }

        val timingError = when (timing) {
            is EventTiming.AllDay -> when {
                timing.endDate.isBefore(timing.startDate) ->
                    "End date cannot be before start date."
                disallowPast && timing.startDate.isBefore(today) ->
                    "Past dates are not allowed. Please choose today or a future date."
                else -> null
            }
            is EventTiming.Timed -> when {
                !timing.end.isAfter(timing.start) ->
                    "End time must be after start time."
                disallowPast && timing.start.isBefore(nowInstant.minusSeconds(59)) ->
                    "Past date and time are not allowed. Please choose the current or a future time."
                else -> null
            }
        }

        val calendarError = if (calendarId <= 0L) {
            "Please select a calendar."
        } else {
            null
        }

        val recurrenceError = recurrenceRule?.let { rule ->
            val startDate = when (timing) {
                is EventTiming.AllDay -> timing.startDate
                is EventTiming.Timed -> LocalDateTime.ofInstant(timing.start, ZoneId.systemDefault()).toLocalDate()
            }
            when {
                rule.interval < 1 -> "Recurrence interval must be at least 1."
                rule.endType == RecurrenceEndType.COUNT && (rule.count == null || rule.count < 1) ->
                    "Occurrence count must be at least 1."
                rule.endType == RecurrenceEndType.UNTIL_DATE &&
                    (rule.untilDate == null || rule.untilDate.isBefore(startDate)) ->
                    "Recurrence end date cannot be before event start date."
                else -> null
            }
        }

        return EventValidationResult(
            titleError = titleError,
            timingError = timingError,
            calendarError = calendarError,
            recurrenceError = recurrenceError,
        )
    }
}
