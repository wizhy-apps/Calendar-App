package `in`.wizhy.calendar.data.catalog

import `in`.wizhy.calendar.domain.model.CalendarEvent
import `in`.wizhy.calendar.domain.model.EventTiming
import `in`.wizhy.calendar.ui.theme.EventColor
import java.time.LocalDate

data class HolidayEntry(
    val date: LocalDate,
    val title: String,
    val description: String,
)

data class HolidayCalendarPack(
    val id: String,
    val name: String,
    val regionLabel: String,
    val description: String,
    val color: EventColor,
    val entries: List<HolidayEntry>,
)

/**
 * Offline, privacy-first catalog of built-in holiday and world calendars (2025–2028).
 * Adding a pack seeds its events directly into local Room storage with zero network access.
 */
object HolidayCalendarCatalog {

    val packs: List<HolidayCalendarPack> by lazy {
        listOf(
            indiaHolidaysPack(),
            usHolidaysPack(),
            ukBankHolidaysPack(),
            chineseLunarPack(),
            islamicObservancesPack(),
            internationalObservancesPack(),
        )
    }

    fun findById(id: String): HolidayCalendarPack? = packs.firstOrNull { it.id == id }

    fun toCalendarEvents(pack: HolidayCalendarPack, calendarId: Long): List<CalendarEvent> =
        pack.entries.map { entry ->
            CalendarEvent(
                id = 0L,
                calendarId = calendarId,
                title = entry.title,
                description = entry.description,
                location = pack.regionLabel,
                timing = EventTiming.AllDay(startDate = entry.date, endDate = entry.date),
            )
        }

    private fun indiaHolidaysPack(): HolidayCalendarPack {
        val entries = buildList {
            // Fixed annual Indian holidays & observances (2025–2028)
            for (year in 2025..2028) {
                add(HolidayEntry(LocalDate.of(year, 1, 1), "New Year's Day", "New Year observance"))
                add(HolidayEntry(LocalDate.of(year, 1, 14), "Makar Sankranti / Pongal", "Harvest festival celebrated across India"))
                add(HolidayEntry(LocalDate.of(year, 1, 26), "Republic Day", "National holiday celebrating the Constitution of India"))
                add(HolidayEntry(LocalDate.of(year, 4, 14), "Dr. B. R. Ambedkar Jayanti", "Birth anniversary of Dr. B. R. Ambedkar"))
                add(HolidayEntry(LocalDate.of(year, 5, 1), "Labour Day / Maharashtra Day", "International Workers' Day observance"))
                add(HolidayEntry(LocalDate.of(year, 8, 15), "Independence Day", "National holiday celebrating India's independence"))
                add(HolidayEntry(LocalDate.of(year, 10, 2), "Gandhi Jayanti", "National holiday marking Mahatma Gandhi's birthday"))
                add(HolidayEntry(LocalDate.of(year, 12, 25), "Christmas Day", "Gazetted holiday celebrating Christmas"))
            }
            // Major lunar/variable festivals (2025–2028)
            add(HolidayEntry(LocalDate.of(2025, 2, 26), "Maha Shivaratri", "Major Hindu festival honoring Lord Shiva"))
            add(HolidayEntry(LocalDate.of(2025, 3, 14), "Holi", "Festival of Colors"))
            add(HolidayEntry(LocalDate.of(2025, 3, 31), "Eid ul-Fitr", "Festival marking the end of Ramadan"))
            add(HolidayEntry(LocalDate.of(2025, 4, 6), "Ram Navami", "Celebration of Lord Rama's birth"))
            add(HolidayEntry(LocalDate.of(2025, 4, 18), "Good Friday", "Christian observance"))
            add(HolidayEntry(LocalDate.of(2025, 5, 12), "Buddha Purnima", "Birth of Gautama Buddha"))
            add(HolidayEntry(LocalDate.of(2025, 6, 7), "Eid al-Adha (Bakrid)", "Festival of Sacrifice"))
            add(HolidayEntry(LocalDate.of(2025, 8, 9), "Raksha Bandhan", "Celebration of the sibling bond"))
            add(HolidayEntry(LocalDate.of(2025, 8, 16), "Janmashtami", "Birth of Lord Krishna"))
            add(HolidayEntry(LocalDate.of(2025, 8, 27), "Ganesh Chaturthi", "Festival celebrating Lord Ganesha"))
            add(HolidayEntry(LocalDate.of(2025, 10, 2), "Dussehra (Vijayadashami)", "Victory of good over evil"))
            add(HolidayEntry(LocalDate.of(2025, 10, 20), "Diwali (Deepavali)", "Festival of Lights"))
            add(HolidayEntry(LocalDate.of(2025, 11, 5), "Guru Nanak Jayanti", "Birth anniversary of Guru Nanak Dev Ji"))

            add(HolidayEntry(LocalDate.of(2026, 2, 15), "Maha Shivaratri", "Major Hindu festival honoring Lord Shiva"))
            add(HolidayEntry(LocalDate.of(2026, 3, 4), "Holi", "Festival of Colors"))
            add(HolidayEntry(LocalDate.of(2026, 3, 21), "Eid ul-Fitr", "Festival marking the end of Ramadan"))
            add(HolidayEntry(LocalDate.of(2026, 3, 26), "Ram Navami", "Celebration of Lord Rama's birth"))
            add(HolidayEntry(LocalDate.of(2026, 4, 3), "Good Friday", "Christian observance"))
            add(HolidayEntry(LocalDate.of(2026, 5, 1), "Buddha Purnima", "Birth of Gautama Buddha"))
            add(HolidayEntry(LocalDate.of(2026, 5, 27), "Eid al-Adha (Bakrid)", "Festival of Sacrifice"))
            add(HolidayEntry(LocalDate.of(2026, 8, 28), "Raksha Bandhan", "Celebration of the sibling bond"))
            add(HolidayEntry(LocalDate.of(2026, 9, 4), "Janmashtami", "Birth of Lord Krishna"))
            add(HolidayEntry(LocalDate.of(2026, 9, 14), "Ganesh Chaturthi", "Festival celebrating Lord Ganesha"))
            add(HolidayEntry(LocalDate.of(2026, 10, 20), "Dussehra (Vijayadashami)", "Victory of good over evil"))
            add(HolidayEntry(LocalDate.of(2026, 11, 8), "Diwali (Deepavali)", "Festival of Lights"))
            add(HolidayEntry(LocalDate.of(2026, 11, 24), "Guru Nanak Jayanti", "Birth anniversary of Guru Nanak Dev Ji"))

            add(HolidayEntry(LocalDate.of(2027, 3, 6), "Maha Shivaratri", "Major Hindu festival honoring Lord Shiva"))
            add(HolidayEntry(LocalDate.of(2027, 3, 10), "Eid ul-Fitr", "Festival marking the end of Ramadan"))
            add(HolidayEntry(LocalDate.of(2027, 3, 22), "Holi", "Festival of Colors"))
            add(HolidayEntry(LocalDate.of(2027, 3, 26), "Good Friday", "Christian observance"))
            add(HolidayEntry(LocalDate.of(2027, 4, 15), "Ram Navami", "Celebration of Lord Rama's birth"))
            add(HolidayEntry(LocalDate.of(2027, 5, 17), "Eid al-Adha (Bakrid)", "Festival of Sacrifice"))
            add(HolidayEntry(LocalDate.of(2027, 5, 20), "Buddha Purnima", "Birth of Gautama Buddha"))
            add(HolidayEntry(LocalDate.of(2027, 8, 17), "Raksha Bandhan", "Celebration of the sibling bond"))
            add(HolidayEntry(LocalDate.of(2027, 8, 25), "Janmashtami", "Birth of Lord Krishna"))
            add(HolidayEntry(LocalDate.of(2027, 9, 4), "Ganesh Chaturthi", "Festival celebrating Lord Ganesha"))
            add(HolidayEntry(LocalDate.of(2027, 10, 9), "Dussehra (Vijayadashami)", "Victory of good over evil"))
            add(HolidayEntry(LocalDate.of(2027, 10, 29), "Diwali (Deepavali)", "Festival of Lights"))
            add(HolidayEntry(LocalDate.of(2027, 11, 14), "Guru Nanak Jayanti", "Birth anniversary of Guru Nanak Dev Ji"))

            add(HolidayEntry(LocalDate.of(2028, 2, 23), "Maha Shivaratri", "Major Hindu festival honoring Lord Shiva"))
            add(HolidayEntry(LocalDate.of(2028, 2, 27), "Eid ul-Fitr", "Festival marking the end of Ramadan"))
            add(HolidayEntry(LocalDate.of(2028, 3, 11), "Holi", "Festival of Colors"))
            add(HolidayEntry(LocalDate.of(2028, 4, 3), "Ram Navami", "Celebration of Lord Rama's birth"))
            add(HolidayEntry(LocalDate.of(2028, 4, 14), "Good Friday", "Christian observance"))
            add(HolidayEntry(LocalDate.of(2028, 5, 5), "Eid al-Adha (Bakrid)", "Festival of Sacrifice"))
            add(HolidayEntry(LocalDate.of(2028, 5, 8), "Buddha Purnima", "Birth of Gautama Buddha"))
            add(HolidayEntry(LocalDate.of(2028, 8, 5), "Raksha Bandhan", "Celebration of the sibling bond"))
            add(HolidayEntry(LocalDate.of(2028, 8, 12), "Janmashtami", "Birth of Lord Krishna"))
            add(HolidayEntry(LocalDate.of(2028, 8, 23), "Ganesh Chaturthi", "Festival celebrating Lord Ganesha"))
            add(HolidayEntry(LocalDate.of(2028, 9, 27), "Dussehra (Vijayadashami)", "Victory of good over evil"))
            add(HolidayEntry(LocalDate.of(2028, 10, 17), "Diwali (Deepavali)", "Festival of Lights"))
            add(HolidayEntry(LocalDate.of(2028, 11, 2), "Guru Nanak Jayanti", "Birth anniversary of Guru Nanak Dev Ji"))
        }.sortedBy { it.date }

        return HolidayCalendarPack(
            id = "india_holidays",
            name = "India Holidays & Festivals",
            regionLabel = "India",
            description = "National holidays and major festivals (Diwali, Holi, Eid, Pongal & more)",
            color = EventColor.AMBER,
            entries = entries,
        )
    }

    private fun usHolidaysPack(): HolidayCalendarPack {
        val entries = buildList {
            for (year in 2025..2028) {
                add(HolidayEntry(LocalDate.of(year, 1, 1), "New Year's Day", "US federal holiday"))
                add(HolidayEntry(LocalDate.of(year, 6, 19), "Juneteenth", "US federal holiday commemorating emancipation"))
                add(HolidayEntry(LocalDate.of(year, 7, 4), "Independence Day", "US federal holiday celebrating July 4th"))
                add(HolidayEntry(LocalDate.of(year, 11, 11), "Veterans Day", "Honoring US military veterans"))
                add(HolidayEntry(LocalDate.of(year, 12, 25), "Christmas Day", "US federal holiday"))
            }
            // Floating federal holidays
            add(HolidayEntry(LocalDate.of(2025, 1, 20), "MLK Jr. Day", "Martin Luther King Jr. Day"))
            add(HolidayEntry(LocalDate.of(2025, 2, 17), "Presidents' Day", "Washington's Birthday observance"))
            add(HolidayEntry(LocalDate.of(2025, 5, 26), "Memorial Day", "Honoring fallen military personnel"))
            add(HolidayEntry(LocalDate.of(2025, 9, 1), "Labor Day", "US federal holiday honoring workers"))
            add(HolidayEntry(LocalDate.of(2025, 10, 13), "Columbus / Indigenous Peoples' Day", "US federal holiday"))
            add(HolidayEntry(LocalDate.of(2025, 11, 27), "Thanksgiving Day", "US federal holiday"))

            add(HolidayEntry(LocalDate.of(2026, 1, 19), "MLK Jr. Day", "Martin Luther King Jr. Day"))
            add(HolidayEntry(LocalDate.of(2026, 2, 16), "Presidents' Day", "Washington's Birthday observance"))
            add(HolidayEntry(LocalDate.of(2026, 5, 25), "Memorial Day", "Honoring fallen military personnel"))
            add(HolidayEntry(LocalDate.of(2026, 9, 7), "Labor Day", "US federal holiday honoring workers"))
            add(HolidayEntry(LocalDate.of(2026, 10, 12), "Columbus / Indigenous Peoples' Day", "US federal holiday"))
            add(HolidayEntry(LocalDate.of(2026, 11, 26), "Thanksgiving Day", "US federal holiday"))

            add(HolidayEntry(LocalDate.of(2027, 1, 18), "MLK Jr. Day", "Martin Luther King Jr. Day"))
            add(HolidayEntry(LocalDate.of(2027, 2, 15), "Presidents' Day", "Washington's Birthday observance"))
            add(HolidayEntry(LocalDate.of(2027, 5, 31), "Memorial Day", "Honoring fallen military personnel"))
            add(HolidayEntry(LocalDate.of(2027, 9, 6), "Labor Day", "US federal holiday honoring workers"))
            add(HolidayEntry(LocalDate.of(2027, 10, 11), "Columbus / Indigenous Peoples' Day", "US federal holiday"))
            add(HolidayEntry(LocalDate.of(2027, 11, 25), "Thanksgiving Day", "US federal holiday"))

            add(HolidayEntry(LocalDate.of(2028, 1, 17), "MLK Jr. Day", "Martin Luther King Jr. Day"))
            add(HolidayEntry(LocalDate.of(2028, 2, 21), "Presidents' Day", "Washington's Birthday observance"))
            add(HolidayEntry(LocalDate.of(2028, 5, 29), "Memorial Day", "Honoring fallen military personnel"))
            add(HolidayEntry(LocalDate.of(2028, 9, 4), "Labor Day", "US federal holiday honoring workers"))
            add(HolidayEntry(LocalDate.of(2028, 10, 9), "Columbus / Indigenous Peoples' Day", "US federal holiday"))
            add(HolidayEntry(LocalDate.of(2028, 11, 23), "Thanksgiving Day", "US federal holiday"))
        }.sortedBy { it.date }

        return HolidayCalendarPack(
            id = "us_holidays",
            name = "US Holidays & Observances",
            regionLabel = "United States",
            description = "Federal holidays including Independence Day, Thanksgiving, MLK Jr. Day & more",
            color = EventColor.BLUE,
            entries = entries,
        )
    }

    private fun ukBankHolidaysPack(): HolidayCalendarPack {
        val entries = buildList {
            for (year in 2025..2028) {
                add(HolidayEntry(LocalDate.of(year, 1, 1), "New Year's Day", "UK bank holiday"))
                add(HolidayEntry(LocalDate.of(year, 12, 25), "Christmas Day", "UK bank holiday"))
                add(HolidayEntry(LocalDate.of(year, 12, 26), "Boxing Day", "UK bank holiday"))
            }
            add(HolidayEntry(LocalDate.of(2025, 4, 18), "Good Friday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2025, 4, 21), "Easter Monday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2025, 5, 5), "Early May Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2025, 5, 26), "Spring Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2025, 8, 25), "Summer Bank Holiday", "UK bank holiday"))

            add(HolidayEntry(LocalDate.of(2026, 4, 3), "Good Friday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2026, 4, 6), "Easter Monday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2026, 5, 4), "Early May Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2026, 5, 25), "Spring Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2026, 8, 31), "Summer Bank Holiday", "UK bank holiday"))

            add(HolidayEntry(LocalDate.of(2027, 3, 26), "Good Friday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2027, 3, 29), "Easter Monday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2027, 5, 3), "Early May Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2027, 5, 31), "Spring Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2027, 8, 30), "Summer Bank Holiday", "UK bank holiday"))

            add(HolidayEntry(LocalDate.of(2028, 4, 14), "Good Friday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2028, 4, 17), "Easter Monday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2028, 5, 1), "Early May Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2028, 5, 29), "Spring Bank Holiday", "UK bank holiday"))
            add(HolidayEntry(LocalDate.of(2028, 8, 28), "Summer Bank Holiday", "UK bank holiday"))
        }.sortedBy { it.date }

        return HolidayCalendarPack(
            id = "uk_bank_holidays",
            name = "UK Bank Holidays",
            regionLabel = "United Kingdom",
            description = "Official bank holidays including Easter, Spring & Summer bank holidays",
            color = EventColor.PURPLE,
            entries = entries,
        )
    }

    private fun chineseLunarPack(): HolidayCalendarPack {
        val entries = listOf(
            // 2025
            HolidayEntry(LocalDate.of(2025, 1, 29), "Lunar New Year (Year of the Snake)", "Chinese Spring Festival"),
            HolidayEntry(LocalDate.of(2025, 2, 12), "Lantern Festival", "15th day of the 1st lunar month"),
            HolidayEntry(LocalDate.of(2025, 4, 4), "Qingming Festival", "Tomb-Sweeping Day"),
            HolidayEntry(LocalDate.of(2025, 5, 31), "Dragon Boat Festival", "Duanwu Festival"),
            HolidayEntry(LocalDate.of(2025, 8, 29), "Qixi Festival", "Chinese Valentine's Day"),
            HolidayEntry(LocalDate.of(2025, 10, 6), "Mid-Autumn Festival", "Mooncake & Harvest Festival"),
            HolidayEntry(LocalDate.of(2025, 10, 29), "Double Ninth Festival", "Chongyang Festival"),
            HolidayEntry(LocalDate.of(2025, 12, 21), "Dongzhi (Winter Solstice)", "Traditional solstice festival"),
            // 2026
            HolidayEntry(LocalDate.of(2026, 2, 17), "Lunar New Year (Year of the Horse)", "Chinese Spring Festival"),
            HolidayEntry(LocalDate.of(2026, 3, 3), "Lantern Festival", "15th day of the 1st lunar month"),
            HolidayEntry(LocalDate.of(2026, 4, 5), "Qingming Festival", "Tomb-Sweeping Day"),
            HolidayEntry(LocalDate.of(2026, 6, 19), "Dragon Boat Festival", "Duanwu Festival"),
            HolidayEntry(LocalDate.of(2026, 8, 19), "Qixi Festival", "Chinese Valentine's Day"),
            HolidayEntry(LocalDate.of(2026, 9, 25), "Mid-Autumn Festival", "Mooncake & Harvest Festival"),
            HolidayEntry(LocalDate.of(2026, 10, 18), "Double Ninth Festival", "Chongyang Festival"),
            HolidayEntry(LocalDate.of(2026, 12, 22), "Dongzhi (Winter Solstice)", "Traditional solstice festival"),
            // 2027
            HolidayEntry(LocalDate.of(2027, 2, 6), "Lunar New Year (Year of the Goat)", "Chinese Spring Festival"),
            HolidayEntry(LocalDate.of(2027, 2, 20), "Lantern Festival", "15th day of the 1st lunar month"),
            HolidayEntry(LocalDate.of(2027, 4, 5), "Qingming Festival", "Tomb-Sweeping Day"),
            HolidayEntry(LocalDate.of(2027, 6, 9), "Dragon Boat Festival", "Duanwu Festival"),
            HolidayEntry(LocalDate.of(2027, 8, 8), "Qixi Festival", "Chinese Valentine's Day"),
            HolidayEntry(LocalDate.of(2027, 9, 15), "Mid-Autumn Festival", "Mooncake & Harvest Festival"),
            HolidayEntry(LocalDate.of(2027, 10, 8), "Double Ninth Festival", "Chongyang Festival"),
            HolidayEntry(LocalDate.of(2027, 12, 22), "Dongzhi (Winter Solstice)", "Traditional solstice festival"),
            // 2028
            HolidayEntry(LocalDate.of(2028, 1, 26), "Lunar New Year (Year of the Monkey)", "Chinese Spring Festival"),
            HolidayEntry(LocalDate.of(2028, 2, 9), "Lantern Festival", "15th day of the 1st lunar month"),
            HolidayEntry(LocalDate.of(2028, 4, 4), "Qingming Festival", "Tomb-Sweeping Day"),
            HolidayEntry(LocalDate.of(2028, 5, 28), "Dragon Boat Festival", "Duanwu Festival"),
            HolidayEntry(LocalDate.of(2028, 8, 26), "Qixi Festival", "Chinese Valentine's Day"),
            HolidayEntry(LocalDate.of(2028, 10, 3), "Mid-Autumn Festival", "Mooncake & Harvest Festival"),
            HolidayEntry(LocalDate.of(2028, 10, 26), "Double Ninth Festival", "Chongyang Festival"),
            HolidayEntry(LocalDate.of(2028, 12, 21), "Dongzhi (Winter Solstice)", "Traditional solstice festival"),
        )

        return HolidayCalendarPack(
            id = "chinese_lunar",
            name = "Chinese / Lunar Festivals",
            regionLabel = "Lunar Calendar",
            description = "Lunar New Year, Lantern, Dragon Boat, Mid-Autumn & Solstice festivals",
            color = EventColor.ROSE,
            entries = entries,
        )
    }

    private fun islamicObservancesPack(): HolidayCalendarPack {
        val entries = listOf(
            // 2025
            HolidayEntry(LocalDate.of(2025, 3, 1), "Start of Ramadan", "Beginning of the holy month of fasting (approx.)"),
            HolidayEntry(LocalDate.of(2025, 3, 31), "Eid al-Fitr", "Festival of Breaking the Fast (approx.)"),
            HolidayEntry(LocalDate.of(2025, 6, 5), "Day of Arafah", "Sacred day of the Hajj pilgrimage (approx.)"),
            HolidayEntry(LocalDate.of(2025, 6, 6), "Eid al-Adha", "Festival of Sacrifice (approx.)"),
            HolidayEntry(LocalDate.of(2025, 6, 26), "Islamic New Year (1447 AH)", "First day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2025, 7, 5), "Ashura", "10th day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2025, 9, 4), "Mawlid al-Nabi", "Birthday of Prophet Muhammad (approx.)"),
            // 2026
            HolidayEntry(LocalDate.of(2026, 2, 18), "Start of Ramadan", "Beginning of the holy month of fasting (approx.)"),
            HolidayEntry(LocalDate.of(2026, 3, 20), "Eid al-Fitr", "Festival of Breaking the Fast (approx.)"),
            HolidayEntry(LocalDate.of(2026, 5, 26), "Day of Arafah", "Sacred day of the Hajj pilgrimage (approx.)"),
            HolidayEntry(LocalDate.of(2026, 5, 27), "Eid al-Adha", "Festival of Sacrifice (approx.)"),
            HolidayEntry(LocalDate.of(2026, 6, 16), "Islamic New Year (1448 AH)", "First day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2026, 6, 25), "Ashura", "10th day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2026, 8, 25), "Mawlid al-Nabi", "Birthday of Prophet Muhammad (approx.)"),
            // 2027
            HolidayEntry(LocalDate.of(2027, 2, 8), "Start of Ramadan", "Beginning of the holy month of fasting (approx.)"),
            HolidayEntry(LocalDate.of(2027, 3, 10), "Eid al-Fitr", "Festival of Breaking the Fast (approx.)"),
            HolidayEntry(LocalDate.of(2027, 5, 16), "Day of Arafah", "Sacred day of the Hajj pilgrimage (approx.)"),
            HolidayEntry(LocalDate.of(2027, 5, 17), "Eid al-Adha", "Festival of Sacrifice (approx.)"),
            HolidayEntry(LocalDate.of(2027, 6, 6), "Islamic New Year (1449 AH)", "First day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2027, 6, 15), "Ashura", "10th day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2027, 8, 15), "Mawlid al-Nabi", "Birthday of Prophet Muhammad (approx.)"),
            // 2028
            HolidayEntry(LocalDate.of(2028, 1, 28), "Start of Ramadan", "Beginning of the holy month of fasting (approx.)"),
            HolidayEntry(LocalDate.of(2028, 2, 27), "Eid al-Fitr", "Festival of Breaking the Fast (approx.)"),
            HolidayEntry(LocalDate.of(2028, 5, 4), "Day of Arafah", "Sacred day of the Hajj pilgrimage (approx.)"),
            HolidayEntry(LocalDate.of(2028, 5, 5), "Eid al-Adha", "Festival of Sacrifice (approx.)"),
            HolidayEntry(LocalDate.of(2028, 5, 25), "Islamic New Year (1450 AH)", "First day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2028, 6, 3), "Ashura", "10th day of Muharram (approx.)"),
            HolidayEntry(LocalDate.of(2028, 8, 3), "Mawlid al-Nabi", "Birthday of Prophet Muhammad (approx.)"),
        )

        return HolidayCalendarPack(
            id = "islamic_hijri",
            name = "Islamic (Hijri) Observances",
            regionLabel = "Hijri Calendar",
            description = "Ramadan, Eid al-Fitr, Eid al-Adha, Ashura & Islamic New Year",
            color = EventColor.GREEN,
            entries = entries,
        )
    }

    private fun internationalObservancesPack(): HolidayCalendarPack {
        val entries = buildList {
            for (year in 2025..2028) {
                add(HolidayEntry(LocalDate.of(year, 2, 4), "World Cancer Day", "Global awareness day"))
                add(HolidayEntry(LocalDate.of(year, 3, 8), "International Women's Day", "Global celebration of women's achievements"))
                add(HolidayEntry(LocalDate.of(year, 3, 22), "World Water Day", "UN observance for freshwater sustainability"))
                add(HolidayEntry(LocalDate.of(year, 4, 22), "Earth Day", "Global environmental protection day"))
                add(HolidayEntry(LocalDate.of(year, 5, 1), "International Labour Day", "Global workers' day"))
                add(HolidayEntry(LocalDate.of(year, 6, 5), "World Environment Day", "UN environmental awareness day"))
                add(HolidayEntry(LocalDate.of(year, 6, 21), "International Yoga Day", "UN observance celebrating yoga & wellness"))
                add(HolidayEntry(LocalDate.of(year, 10, 10), "World Mental Health Day", "Global mental health awareness"))
                add(HolidayEntry(LocalDate.of(year, 10, 24), "United Nations Day", "Anniversary of the UN Charter"))
                add(HolidayEntry(LocalDate.of(year, 12, 10), "Human Rights Day", "Adoption of the Universal Declaration of Human Rights"))
            }
        }.sortedBy { it.date }

        return HolidayCalendarPack(
            id = "international_observances",
            name = "International Observances",
            regionLabel = "Worldwide",
            description = "Earth Day, Women's Day, Yoga Day, Mental Health Day & UN observances",
            color = EventColor.TEAL,
            entries = entries,
        )
    }
}
