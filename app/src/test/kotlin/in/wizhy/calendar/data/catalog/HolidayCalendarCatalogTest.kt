package `in`.wizhy.calendar.data.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HolidayCalendarCatalogTest {

    @Test
    fun `catalog contains unique pack ids and names`() {
        val packs = HolidayCalendarCatalog.packs
        assertTrue(packs.size >= 6)
        assertEquals(packs.size, packs.map { it.id }.distinct().size)
        assertEquals(packs.size, packs.map { it.name }.distinct().size)
    }

    @Test
    fun `india and us holiday packs exist with multi-year events`() {
        val india = HolidayCalendarCatalog.findById("india_holidays")
        val us = HolidayCalendarCatalog.findById("us_holidays")
        assertNotNull(india)
        assertNotNull(us)
        assertTrue(india!!.entries.any { it.title.contains("Diwali") })
        assertTrue(india.entries.any { it.title.contains("Independence Day") })
        assertTrue(us!!.entries.any { it.title.contains("Thanksgiving") })
        assertTrue(us.entries.any { it.title.contains("Independence Day") })
    }

    @Test
    fun `toCalendarEvents maps all entries with target calendarId`() {
        val pack = HolidayCalendarCatalog.findById("chinese_lunar")!!
        val events = HolidayCalendarCatalog.toCalendarEvents(pack, calendarId = 42L)
        assertEquals(pack.entries.size, events.size)
        assertTrue(events.all { it.calendarId == 42L })
    }
}
