package `in`.wizhy.calendar.ui.screens.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Upcoming
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.domain.calendar.AgendaDayGroup
import `in`.wizhy.calendar.domain.calendar.TimelineEventItem
import `in`.wizhy.calendar.ui.components.WizhyEmptyState
import `in`.wizhy.calendar.ui.theme.LocalIsDarkTheme
import `in`.wizhy.calendar.ui.theme.LocalWizhySpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val AGENDA_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")

/**
 * Chronological list of upcoming events grouped by date.
 */
@Composable
fun AgendaScreen(
    agendaGroups: List<AgendaDayGroup>,
    onEventClick: (Long) -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier,
    pastAgendaGroups: List<AgendaDayGroup> = emptyList(),
    today: LocalDate = LocalDate.now(),
) {
    val spacing = LocalWizhySpacing.current
    var showPastEvents by remember { mutableStateOf(false) }
    val displayedGroups = if (showPastEvents) pastAgendaGroups else agendaGroups

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screen, vertical = spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            FilterChip(
                selected = !showPastEvents,
                onClick = { showPastEvents = false },
                label = { Text("Upcoming (${agendaGroups.sumOf { it.events.size }})") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Upcoming,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
            FilterChip(
                selected = showPastEvents,
                onClick = { showPastEvents = true },
                label = { Text("Past (${pastAgendaGroups.sumOf { it.events.size }})") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }

        if (displayedGroups.isEmpty()) {
            WizhyEmptyState(
                icon = if (showPastEvents) Icons.Rounded.History else Icons.Rounded.ViewAgenda,
                title = if (showPastEvents) "No past events" else "No upcoming events",
                subtitle = if (showPastEvents) {
                    "Events from the last 90 days will appear here."
                } else {
                    "Tap + to schedule a new event, or switch to Past to view previous events."
                },
                actionLabel = if (showPastEvents) null else "New event",
                onActionClick = if (showPastEvents) null else onCreateEventClick,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    horizontal = spacing.screen,
                    vertical = spacing.sm,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                displayedGroups.forEach { group ->
                    item(key = "header_${showPastEvents}_${group.date}") {
                        AgendaDateHeader(date = group.date, today = today)
                    }
                    items(
                        items = group.events,
                        key = { event -> "${showPastEvents}_${group.date}_${event.id}" },
                    ) { event ->
                        AgendaEventCard(
                            event = event,
                            onClick = { onEventClick(event.id) },
                        )
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}

@Composable
private fun AgendaDateHeader(
    date: LocalDate,
    today: LocalDate,
) {
    val spacing = LocalWizhySpacing.current
    val label = remember(date, today) {
        val base = date.format(AGENDA_DATE_FORMATTER)
        when (date) {
            today -> "Today • $base"
            today.plusDays(1) -> "Tomorrow • $base"
            else -> base
        }
    }
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        color = if (date == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = spacing.sm, bottom = spacing.xs),
    )
}

@Composable
private fun AgendaEventCard(
    event: TimelineEventItem,
    onClick: () -> Unit,
) {
    val spacing = LocalWizhySpacing.current
    val isDark = LocalIsDarkTheme.current

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(event.color.accentColor(isDark)),
            )
            Spacer(modifier = Modifier.width(spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    Text(
                        text = event.timeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!event.location.isNullOrBlank()) {
                        Text(
                            text = "• ${event.location}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(spacing.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(event.color.accentColor(isDark)),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = event.calendarName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
