package `in`.wizhy.calendar.domain.validation

import `in`.wizhy.calendar.domain.model.EventTiming
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventValidatorTest {

    @Test
    fun `blank title fails validation`() {
        val result = EventValidator.validate(
            title = "   ",
            timing = EventTiming.AllDay(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 28)),
            calendarId = 1L,
        )
        assertFalse(result.isValid)
        assertNotNull(result.titleError)
    }

    @Test
    fun `all-day end date before start date fails validation`() {
        val result = EventValidator.validate(
            title = "Trip",
            timing = EventTiming.AllDay(LocalDate.of(2026, 11, 28), LocalDate.of(2026, 11, 27)),
            calendarId = 1L,
        )
        assertFalse(result.isValid)
        assertNotNull(result.timingError)
    }

    @Test
    fun `timed end time equal to or before start time fails validation`() {
        val start = Instant.parse("2026-11-28T10:00:00Z")
        val result = EventValidator.validate(
            title = "Meeting",
            timing = EventTiming.Timed(start = start, end = start),
            calendarId = 1L,
        )
        assertFalse(result.isValid)
        assertNotNull(result.timingError)
    }

    @Test
    fun `valid timed event passes validation`() {
        val start = Instant.parse("2026-11-28T10:00:00Z")
        val end = Instant.parse("2026-11-28T11:00:00Z")
        val result = EventValidator.validate(
            title = "Team Sync",
            timing = EventTiming.Timed(start = start, end = end),
            calendarId = 1L,
        )
        assertTrue(result.isValid)
        assertNull(result.titleError)
        assertNull(result.timingError)
        assertNull(result.calendarError)
    }

    @Test
    fun `past all-day date fails validation when disallowPast is true`() {
        val today = LocalDate.of(2026, 12, 22)
        val result = EventValidator.validate(
            title = "Old event",
            timing = EventTiming.AllDay(today.minusDays(1), today.minusDays(1)),
            calendarId = 1L,
            disallowPast = true,
            today = today,
        )
        assertFalse(result.isValid)
        assertNotNull(result.timingError)
    }

    @Test
    fun `past timed event fails validation when disallowPast is true`() {
        val now = Instant.parse("2026-12-22T12:00:00Z")
        val result = EventValidator.validate(
            title = "Late meeting",
            timing = EventTiming.Timed(
                start = now.minusSeconds(3600),
                end = now.plusSeconds(1800),
            ),
            calendarId = 1L,
            disallowPast = true,
            nowInstant = now,
        )
        assertFalse(result.isValid)
        assertNotNull(result.timingError)
    }

    @Test
    fun `current or future timed event passes validation when disallowPast is true`() {
        val now = Instant.parse("2026-12-22T12:00:00Z")
        val result = EventValidator.validate(
            title = "Upcoming meeting",
            timing = EventTiming.Timed(
                start = now,
                end = now.plusSeconds(3600),
            ),
            calendarId = 1L,
            disallowPast = true,
            nowInstant = now,
        )
        assertTrue(result.isValid)
        assertNull(result.timingError)
    }
}
