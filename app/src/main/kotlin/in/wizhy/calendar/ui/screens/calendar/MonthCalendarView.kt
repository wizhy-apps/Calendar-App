package `in`.wizhy.calendar.ui.screens.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import java.util.Locale

/**
 * Interactive month calendar grid with weekday headers, month navigation,
 * today/selected highlights, event indicator dots, and selected-day event list.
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
    today: LocalDate = LocalDate.now(),
) {
    val spacing = LocalWizhySpacing.current
    val swipeThresholdPx = with(LocalDensity.current) { 56.dp.toPx() }
    val weekdayHeaders = remember(firstDayOfWeek) {
        MonthGridCalculator.weekdayHeaders(firstDayOfWeek)
    }
    val selectedDayEvents = eventsByDate[selectedDate].orEmpty()

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(displayedMonth) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            totalDrag += dragAmount
                        },
                        onDragEnd = {
                            when {
                                totalDrag <= -swipeThresholdPx -> onNextMonth()
                                totalDrag >= swipeThresholdPx -> onPreviousMonth()
                            }
                            totalDrag = 0f
                        },
                        onDragCancel = { totalDrag = 0f },
                    )
                },
        ) {
            MonthHeaderBar(
                displayedMonth = displayedMonth,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onTitleClick = onMonthTitleClick,
            )

            WeekdayHeaderRow(
                weekdayHeaders = weekdayHeaders,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.sm),
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            AnimatedContent(
                targetState = displayedMonth,
                transitionSpec = {
                    val forward = targetState.isAfter(initialState)
                    val slideIn = slideInHorizontally(animationSpec = tween(250)) { width ->
                        if (forward) width / 3 else -width / 3
                    } + fadeIn(animationSpec = tween(250))
                    val slideOut = slideOutHorizontally(animationSpec = tween(250)) { width ->
                        if (forward) -width / 3 else width / 3
                    } + fadeOut(animationSpec = tween(200))
                    slideIn togetherWith slideOut
                },
                label = "month_grid_transition",
            ) { month ->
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
        }

        Spacer(modifier = Modifier.height(spacing.sm))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        SelectedDayEventsSection(
            selectedDate = selectedDate,
            events = selectedDayEvents,
            onEventClick = onEventClick,
            onCreateEventClick = onCreateEventClick,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        )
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

    val badgeColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        cell.isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.background.copy(alpha = 0f)
    }

    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        cell.isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        cell.isCurrentMonth -> MaterialTheme.colorScheme.onBackground
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    }

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = dateDescription }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = cell.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected || cell.isToday) FontWeight.SemiBold else FontWeight.Normal,
                color = textColor,
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(6.dp),
        ) {
            events.take(3).forEach { event ->
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(event.color.accentColor(isDark)),
                )
            }
        }
    }
}

@Composable
private fun SelectedDayEventsSection(
    selectedDate: LocalDate,
    events: List<MonthEventSummary>,
    onEventClick: (Long) -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current
    val dateLabel = remember(selectedDate) {
        selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))
    }

    Column(
        modifier = modifier.padding(horizontal = spacing.screen, vertical = spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = if (events.isEmpty()) "No events" else "${events.size} event${if (events.size == 1) "" else "s"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        if (events.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Nothing scheduled for this day.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onCreateEventClick) {
                    Text("New event")
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                items(events, key = { it.id }) { event ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = event.color.chipColor(isDark),
                        ),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEventClick(event.id) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = spacing.md, vertical = spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(28.dp)
                                    .clip(MaterialTheme.shapes.extraSmall)
                                    .background(event.color.accentColor(isDark)),
                            )
                            Spacer(modifier = Modifier.width(spacing.md))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = event.color.accentColor(isDark),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (event.isAllDay) "All day" else event.timeLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = event.color.accentColor(isDark).copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
