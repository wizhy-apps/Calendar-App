package `in`.wizhy.calendar.ui.screens.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.wizhy.calendar.domain.calendar.MonthDayCell
import `in`.wizhy.calendar.domain.calendar.MonthGridCalculator
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged

private const val MONTH_PAGER_BASE_PAGE = 1200
private const val MONTH_PAGER_PAGE_COUNT = 2401
private val CoralHighlight = Color(0xFFFF7A5C)
private val MidnightHeaderTop = Color(0xFF0A0E26)
private val MidnightHeaderBottom = Color(0xFF040614)
private val SoftSkyCalendarBg = Color(0xFFF3F7FD)

/**
 * Interactive month calendar grid with silky-smooth horizontal paging,
 * collapsible Month ↔ Week strip header, dark midnight-navy rounded events sheet,
 * color-pill event rows, and upcoming events feed.
 */
@Composable
fun MonthCalendarView(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    eventsByDate: Map<LocalDate, List<MonthEventSummary>>,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEventClick: (Long) -> Unit = {},
    onMonthTitleClick: (() -> Unit)? = null,
    onMonthSelected: ((YearMonth) -> Unit)? = null,
    today: LocalDate = LocalDate.now(),
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current
    val weekdayHeaders = remember(firstDayOfWeek) {
        MonthGridCalculator.weekdayHeaders(firstDayOfWeek)
    }
    val selectedDayEvents = eventsByDate[selectedDate].orEmpty()
    val upcomingEntries = remember(eventsByDate, selectedDate) {
        eventsByDate.entries
            .filter { (date, list) -> date.isAfter(selectedDate) && list.isNotEmpty() }
            .sortedBy { it.key }
            .flatMap { (date, list) -> list.map { date to it } }
            .take(15)
    }

    // Collapsible state: false = full Month grid, true = compact 7-day Week strip
    var isSheetExpanded by remember { mutableStateOf(false) }

    // Anchor pager around initial month so swiping has full 1:1 physics and zero friction
    val anchorMonth = remember { displayedMonth }
    val pagerState = rememberPagerState(
        initialPage = MONTH_PAGER_BASE_PAGE,
        pageCount = { MONTH_PAGER_PAGE_COUNT },
    )

    // Sync user swipe → ViewModel displayedMonth
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { page ->
                val swipedMonth = anchorMonth.plusMonths((page - MONTH_PAGER_BASE_PAGE).toLong())
                if (swipedMonth != displayedMonth) {
                    if (onMonthSelected != null) {
                        onMonthSelected(swipedMonth)
                    } else if (swipedMonth.isAfter(displayedMonth)) {
                        onNextMonth()
                    } else {
                        onPreviousMonth()
                    }
                }
            }
    }

    // Sync external month change (Today, <, >, Month/Year picker) → pager position
    LaunchedEffect(displayedMonth) {
        val targetPage = (MONTH_PAGER_BASE_PAGE + ChronoUnit.MONTHS.between(anchorMonth, displayedMonth).toInt())
            .coerceIn(0, MONTH_PAGER_PAGE_COUNT - 1)
        if (pagerState.currentPage != targetPage) {
            if (abs(pagerState.currentPage - targetPage) <= 3) {
                pagerState.animateScrollToPage(targetPage)
            } else {
                pagerState.scrollToPage(targetPage)
            }
        }
    }

    val calendarBgColor = if (isDark) MaterialTheme.colorScheme.background else SoftSkyCalendarBg

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(calendarBgColor),
    ) {
        AnimatedContent(
            targetState = isSheetExpanded,
            transitionSpec = {
                (fadeIn(tween(220)) + expandVertically(tween(260))) togetherWith
                    (fadeOut(tween(180)) + shrinkVertically(tween(240)))
            },
            label = "month_week_collapse",
        ) { expanded ->
            if (expanded) {
                // Compact 7-day Week Strip (matches right mockup)
                CompactWeekStrip(
                    selectedDate = selectedDate,
                    firstDayOfWeek = firstDayOfWeek,
                    eventsByDate = eventsByDate,
                    today = today,
                    onDateSelected = onDateSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.sm, vertical = spacing.xs),
                )
            } else {
                // Full Month Pager (matches left mockup)
                Column(modifier = Modifier.fillMaxWidth()) {
                    WeekdayHeaderRow(
                        weekdayHeaders = weekdayHeaders,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = spacing.sm),
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        modifier = Modifier.fillMaxWidth(),
                    ) { page ->
                        val month = remember(page, anchorMonth) {
                            anchorMonth.plusMonths((page - MONTH_PAGER_BASE_PAGE).toLong())
                        }
                        val cells = remember(month, firstDayOfWeek, today) {
                            MonthGridCalculator.buildMonthGrid(
                                yearMonth = month,
                                firstDayOfWeek = firstDayOfWeek,
                                today = today,
                            )
                        }
                        MonthGrid(
                            cells = cells,
                            selectedDate = selectedDate,
                            eventsByDate = eventsByDate,
                            onDateSelected = onDateSelected,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.sm),
                        )
                    }
                    Spacer(modifier = Modifier.height(spacing.sm))
                }
            }
        }

        // Pull-up Midnight Navy + White Rounded Events Sheet
        SelectedDayEventsSheet(
            selectedDate = selectedDate,
            events = selectedDayEvents,
            upcomingEntries = upcomingEntries,
            isExpanded = isSheetExpanded,
            onToggleExpand = { isSheetExpanded = !isSheetExpanded },
            onExpand = { isSheetExpanded = true },
            onCollapse = { isSheetExpanded = false },
            onEventClick = onEventClick,
            onCreateEventClick = onCreateEventClick,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
    }
}

@Composable
private fun CompactWeekStrip(
    selectedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    eventsByDate: Map<LocalDate, List<MonthEventSummary>>,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val locale = Locale.getDefault()
    val weekDates = remember(selectedDate, firstDayOfWeek) {
        val diff = ((selectedDate.dayOfWeek.value - firstDayOfWeek.value) + 7) % 7
        val start = selectedDate.minusDays(diff.toLong())
        List(7) { start.plusDays(it.toLong()) }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        weekDates.forEach { date ->
            val isSelected = date == selectedDate
            val isToday = date == today
            val events = eventsByDate[date].orEmpty()
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                shadowElevation = if (isSelected) 3.dp else 0.dp,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) { onDateSelected(date) },
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isSelected -> CoralHighlight
                            isToday -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onBackground
                        },
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.height(5.dp),
                    ) {
                        events.take(4).forEach { event ->
                            Box(
                                modifier = Modifier
                                    .size(4.5.dp)
                                    .clip(CircleShape)
                                    .background(event.color.accentColor(isDark)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeaderBar(
    displayedMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTitleClick: (() -> Unit)? = null,
) {
    val spacing = LocalWizhySpacing.current
    val monthLabel = remember(displayedMonth) {
        displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.sm, vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous month",
            )
        }
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .then(
                    if (onTitleClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onTitleClick)
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = spacing.sm, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (onTitleClick != null) {
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose month and year",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        IconButton(onClick = onNextMonth) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Next month",
            )
        }
    }
}

/**
 * Interactive month and year picker dialog allowing quick navigation to any month/year.
 */
@Composable
fun MonthYearPickerDialog(
    initialYearMonth: YearMonth,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    val currentYearMonth = remember { YearMonth.now() }
    val yearRange = remember(initialYearMonth, currentYearMonth) {
        val minYear = minOf(initialYearMonth.year, currentYearMonth.year) - 50
        val maxYear = maxOf(initialYearMonth.year, currentYearMonth.year) + 50
        (minYear..maxYear).toList()
    }
    var selectedYear by remember(initialYearMonth) { mutableIntStateOf(initialYearMonth.year) }
    var selectedMonth by remember(initialYearMonth) { mutableStateOf(initialYearMonth.month) }

    val yearListState = rememberLazyListState()
    LaunchedEffect(Unit) {
        val index = yearRange.indexOf(selectedYear).coerceAtLeast(0)
        yearListState.scrollToItem((index - 2).coerceAtLeast(0))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Jump to month & year",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
            ) {
                // Year selector strip
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Text(
                        text = "Year",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LazyRow(
                        state = yearListState,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(yearRange, key = { it }) { year ->
                            val isSelected = year == selectedYear
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { selectedYear = year },
                            ) {
                                Text(
                                    text = year.toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                // 3 x 4 Month grid
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Text(
                        text = "Month",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    val months = Month.entries
                    val locale = Locale.getDefault()
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            for (col in 0 until 3) {
                                val month = months[row * 3 + col]
                                val isSelected = month == selectedMonth
                                val isCurrent = selectedYear == currentYearMonth.year && month == currentYearMonth.month
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        isCurrent -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { selectedMonth = month },
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 10.dp),
                                    ) {
                                        Text(
                                            text = month.getDisplayName(TextStyle.SHORT, locale),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                isCurrent -> MaterialTheme.colorScheme.onPrimaryContainer
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                TextButton(
                    onClick = {
                        onSelect(currentYearMonth)
                        onDismiss()
                    },
                ) {
                    Text("This month")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSelect(YearMonth.of(selectedYear, selectedMonth))
                    onDismiss()
                },
            ) {
                Text("Go")
            }
        },
    )
}

@Composable
private fun WeekdayHeaderRow(
    weekdayHeaders: List<DayOfWeek>,
    modifier: Modifier = Modifier,
) {
    val locale = Locale.getDefault()
    Row(modifier = modifier) {
        weekdayHeaders.forEach { dayOfWeek ->
            Text(
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MonthGrid(
    cells: List<MonthDayCell>,
    selectedDate: LocalDate,
    eventsByDate: Map<LocalDate, List<MonthEventSummary>>,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val weeks = remember(cells) { cells.chunked(7) }
    Column(modifier = modifier) {
        weeks.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { cell ->
                    MonthDayCellView(
                        cell = cell,
                        isSelected = cell.date == selectedDate,
                        events = eventsByDate[cell.date].orEmpty(),
                        onClick = { onDateSelected(cell.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthDayCellView(
    cell: MonthDayCell,
    isSelected: Boolean,
    events: List<MonthEventSummary>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalIsDarkTheme.current
    val dateDescription = remember(cell, isSelected, events.size) {
        buildString {
            append(cell.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")))
            if (cell.isToday) append(", Today")
            if (isSelected) append(", Selected")
            if (events.isNotEmpty()) append(", ${events.size} events")
        }
    }

    val textColor = when {
        isSelected -> CoralHighlight
        cell.isToday -> MaterialTheme.colorScheme.primary
        cell.isCurrentMonth -> MaterialTheme.colorScheme.onBackground
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            isSelected -> MaterialTheme.colorScheme.surface
            cell.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else -> Color.Transparent
        },
        shadowElevation = if (isSelected) 3.dp else 0.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 2.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = dateDescription },
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            Text(
                text = cell.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected || cell.isToday) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(5.dp),
            ) {
                events.take(4).forEach { event ->
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(event.color.accentColor(isDark)),
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDayEventsSheet(
    selectedDate: LocalDate,
    events: List<MonthEventSummary>,
    upcomingEntries: List<Pair<LocalDate, MonthEventSummary>>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onExpand: () -> Unit,
    onCollapse: () -> Unit,
    onEventClick: (Long) -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current
    val dateLabel = remember(selectedDate) {
        selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"))
    }
    val upcomingDateFormatter = remember { DateTimeFormatter.ofPattern("EEE, d MMM") }

    // Outer dark midnight-navy rounded card
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(MidnightHeaderTop, MidnightHeaderBottom),
                ),
            ),
    ) {
        // Dark header band — tap or swipe up/down to expand/collapse month grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .pointerInput(isExpanded) {
                    var totalDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onVerticalDrag = { _, dragAmount -> totalDrag += dragAmount },
                        onDragEnd = {
                            if (totalDrag < -40f) onExpand()
                            else if (totalDrag > 40f) onCollapse()
                            totalDrag = 0f
                        },
                    )
                }
                .padding(horizontal = 22.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CoralHighlight),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                contentDescription = if (isExpanded) "Show full month" else "Expand events",
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(22.dp),
            )
        }

        // Inner white rounded sheet containing event pill rows & upcoming events
        val listState = rememberLazyListState()
        val sheetNestedScroll = remember(isExpanded) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    // When collapsed and user scrolls UP inside the events list, expand the entire dark+white sheet first
                    if (!isExpanded && available.y < -12f) {
                        onExpand()
                        return Offset(0f, available.y)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    // When expanded, at the top of the list, and user scrolls DOWN, collapse back to full Month grid
                    val atTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
                    if (isExpanded && atTop && available.y > 18f) {
                        onCollapse()
                        return Offset(0f, available.y)
                    }
                    return Offset.Zero
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .nestedScroll(sheetNestedScroll),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (events.isEmpty()) {
                    item(key = "empty_selected_day") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = spacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "No events scheduled for this day.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onCreateEventClick) {
                                Text("Add", color = CoralHighlight, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                } else {
                    items(events, key = { "day_${selectedDate}_${it.id}" }) { event ->
                        ReferenceEventRow(
                            event = event,
                            isDark = isDark,
                            onClick = { onEventClick(event.id) },
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                }

                if (upcomingEntries.isNotEmpty()) {
                    item(key = "upcoming_header") {
                        Text(
                            text = "UPCOMING EVENTS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
                        )
                    }
                    items(
                        items = upcomingEntries,
                        key = { (date, event) -> "up_${date}_${event.id}" },
                    ) { (date, event) ->
                        ReferenceEventRow(
                            event = event,
                            isDark = isDark,
                            dateBadgePrefix = date.format(upcomingDateFormatter),
                            onClick = { onEventClick(event.id) },
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                    }
                }

                item(key = "sheet_bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ReferenceEventRow(
    event: MonthEventSummary,
    isDark: Boolean,
    onClick: () -> Unit,
    dateBadgePrefix: String? = null,
) {
    val pillColor = event.color.accentColor(isDark)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp),
    ) {
        // Uppercase color-coded pill badge (matches reference "THERESA", "YOU", "RUTH", etc.)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = pillColor,
            ) {
                Text(
                    text = event.calendarName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFF0F0F14) else Color.White,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
            }
            if (dateBadgePrefix != null) {
                Text(
                    text = dateBadgePrefix,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Main event row: Title | Time | Location
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1.2f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (event.isAllDay) "All day" else event.timeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            if (!event.location.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .width(1.dp)
                        .height(14.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Text(
                    text = event.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(0.75f),
                )
            }
        }
    }
}
