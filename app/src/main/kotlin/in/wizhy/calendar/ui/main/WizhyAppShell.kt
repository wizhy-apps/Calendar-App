package `in`.wizhy.calendar.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import `in`.wizhy.calendar.DeviceCalendarRoute
import `in`.wizhy.calendar.EventCreateRoute
import `in`.wizhy.calendar.EventDetailRoute
import `in`.wizhy.calendar.ImportExportRoute
import `in`.wizhy.calendar.SearchRoute
import `in`.wizhy.calendar.data.preferences.TimeFormatPreference
import `in`.wizhy.calendar.domain.model.WizhyCalendar
import `in`.wizhy.calendar.ui.components.CalendarViewMode
import `in`.wizhy.calendar.ui.components.WizhyCalendarTopBar
import `in`.wizhy.calendar.ui.components.WizhySectionTopBar
import `in`.wizhy.calendar.ui.navigation.BottomNavTab
import `in`.wizhy.calendar.ui.screens.CalendarShellScreen
import `in`.wizhy.calendar.ui.screens.agenda.AgendaScreen
import `in`.wizhy.calendar.ui.screens.calendar.MonthYearPickerDialog
import `in`.wizhy.calendar.ui.screens.calendars.CalendarsScreen
import `in`.wizhy.calendar.ui.screens.settings.SettingsScreen
import `in`.wizhy.calendar.ui.theme.EventColor
import `in`.wizhy.calendar.ui.theme.ThemeMode
import `in`.wizhy.calendar.viewmodel.AppShellUiState
import `in`.wizhy.calendar.viewmodel.CalendarsUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

/**
 * Main responsive application shell hosting the four top-level tabs,
 * adaptive navigation (bottom NavigationBar on compact widths, NavigationRail on ≥600dp),
 * top app bar, and primary event-creation FAB.
 */
@Composable
fun WizhyAppShell(
    uiState: AppShellUiState,
    calendarsUiState: CalendarsUiState = CalendarsUiState(),
    onTabSelected: (BottomNavTab) -> Unit,
    onViewModeChange: (CalendarViewMode) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onTodayClick: () -> Unit,
    onMonthSelected: (YearMonth) -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit,
    onTimeFormatChange: (TimeFormatPreference) -> Unit = {},
    onWeekStartChange: (java.time.DayOfWeek) -> Unit = {},
    onDefaultReminderChange: (Int) -> Unit = {},
    onToggleCalendarVisibility: (WizhyCalendar) -> Unit = {},
    onCreateCalendar: (String, EventColor) -> Unit = { _, _ -> },
    onAddCatalogCalendar: (String) -> Unit = {},
    onUpdateCalendar: (WizhyCalendar, String, EventColor) -> Unit = { _, _, _ -> },
    onDeleteCalendar: (WizhyCalendar) -> Unit = {},
    onClearCalendarError: () -> Unit = {},
    onNavigate: (Any) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showMonthYearPicker by remember { mutableStateOf(false) }

    val monthYearTitle = remember(uiState.displayedMonth) {
        uiState.displayedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                WizhyNavigationRail(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = onTabSelected,
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    when (uiState.selectedTab) {
                        BottomNavTab.CALENDAR -> WizhyCalendarTopBar(
                            title = monthYearTitle,
                            viewMode = uiState.calendarViewMode,
                            onViewModeChange = onViewModeChange,
                            onTodayClick = {
                                onTodayClick()
                                scope.launch {
                                    snackbarHostState.showSnackbar("Jumped to today")
                                }
                            },
                            onSearchClick = { onNavigate(SearchRoute) },
                            onTitleClick = { showMonthYearPicker = true },
                        )

                        BottomNavTab.AGENDA -> WizhySectionTopBar(
                            title = "Agenda",
                            actions = {
                                IconButton(onClick = { onNavigate(SearchRoute) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search events",
                                    )
                                }
                            },
                        )

                        BottomNavTab.CALENDARS -> WizhySectionTopBar(title = "Calendars")
                        BottomNavTab.SETTINGS -> WizhySectionTopBar(title = "Settings")
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        WizhyBottomNavigationBar(
                            selectedTab = uiState.selectedTab,
                            onTabSelected = onTabSelected,
                            onCreateEventClick = {
                                onNavigate(EventCreateRoute(initialDateIso = uiState.selectedDate.toString()))
                            },
                        )
                    }
                },
                floatingActionButton = {
                    // Centered coral '+' pill lives inside the bottom bar on compact screens
                },
            ) { innerPadding ->
                val contentModifier = Modifier.padding(innerPadding)
                when (uiState.selectedTab) {
                    BottomNavTab.CALENDAR -> CalendarShellScreen(
                        viewMode = uiState.calendarViewMode,
                        displayedMonth = uiState.displayedMonth,
                        selectedDate = uiState.selectedDate,
                        firstDayOfWeek = uiState.firstDayOfWeek,
                        eventsByDate = uiState.eventsByDate,
                        timelineLayoutsByDate = uiState.timelineLayoutsByDate,
                        onViewModeChange = onViewModeChange,
                        onDateSelected = onDateSelected,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onPreviousWeek = onPreviousWeek,
                        onNextWeek = onNextWeek,
                        onPreviousDay = onPreviousDay,
                        onNextDay = onNextDay,
                        onEventClick = { eventId -> onNavigate(EventDetailRoute(eventId)) },
                        onCreateEventClick = {
                            onNavigate(EventCreateRoute(initialDateIso = uiState.selectedDate.toString()))
                        },
                        onMonthTitleClick = { showMonthYearPicker = true },
                        onMonthSelected = onMonthSelected,
                        modifier = contentModifier,
                    )

                    BottomNavTab.AGENDA -> AgendaScreen(
                        agendaGroups = uiState.agendaGroups,
                        pastAgendaGroups = uiState.pastAgendaGroups,
                        onEventClick = { eventId -> onNavigate(EventDetailRoute(eventId)) },
                        onCreateEventClick = {
                            onNavigate(EventCreateRoute(initialDateIso = uiState.selectedDate.toString()))
                        },
                        modifier = contentModifier,
                    )

                    BottomNavTab.CALENDARS -> CalendarsScreen(
                        uiState = calendarsUiState,
                        onToggleVisibility = onToggleCalendarVisibility,
                        onCreateCalendar = onCreateCalendar,
                        onAddCatalogCalendar = onAddCatalogCalendar,
                        onUpdateCalendar = onUpdateCalendar,
                        onDeleteCalendar = onDeleteCalendar,
                        onOpenDeviceIntegration = { onNavigate(DeviceCalendarRoute) },
                        onClearError = onClearCalendarError,
                        modifier = contentModifier,
                    )

                    BottomNavTab.SETTINGS -> SettingsScreen(
                        preferences = uiState.userPreferences,
                        onThemeModeChange = onThemeModeChange,
                        onTimeFormatChange = onTimeFormatChange,
                        onWeekStartChange = onWeekStartChange,
                        onDefaultReminderChange = onDefaultReminderChange,
                        onOpenDeviceIntegration = { onNavigate(DeviceCalendarRoute) },
                        onOpenImportExport = { onNavigate(ImportExportRoute) },
                        modifier = contentModifier,
                    )
                }
            }
        }
    }

    if (showMonthYearPicker) {
        MonthYearPickerDialog(
            initialYearMonth = uiState.displayedMonth,
            onSelect = { yearMonth ->
                onMonthSelected(yearMonth)
                showMonthYearPicker = false
            },
            onDismiss = { showMonthYearPicker = false },
        )
    }
}

private val CoralAccent = Color(0xFFFF7A5C)

@Composable
private fun WizhyBottomNavigationBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    onCreateEventClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(68.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left two tabs: Calendar, Agenda
            BottomNavIconItem(
                tab = BottomNavTab.CALENDAR,
                selected = selectedTab == BottomNavTab.CALENDAR,
                onClick = { onTabSelected(BottomNavTab.CALENDAR) },
                modifier = Modifier.weight(1f),
            )
            BottomNavIconItem(
                tab = BottomNavTab.AGENDA,
                selected = selectedTab == BottomNavTab.AGENDA,
                onClick = { onTabSelected(BottomNavTab.AGENDA) },
                modifier = Modifier.weight(1f),
            )

            // Center coral '+' pill button
            Surface(
                onClick = onCreateEventClick,
                shape = RoundedCornerShape(18.dp),
                color = CoralAccent,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .width(68.dp)
                    .height(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New event",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            // Right two tabs: Calendars, Settings
            BottomNavIconItem(
                tab = BottomNavTab.CALENDARS,
                selected = selectedTab == BottomNavTab.CALENDARS,
                onClick = { onTabSelected(BottomNavTab.CALENDARS) },
                modifier = Modifier.weight(1f),
            )
            BottomNavIconItem(
                tab = BottomNavTab.SETTINGS,
                selected = selectedTab == BottomNavTab.SETTINGS,
                onClick = { onTabSelected(BottomNavTab.SETTINGS) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomNavIconItem(
    tab: BottomNavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .width(if (selected) 10.dp else 0.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(if (selected) CoralAccent else Color.Transparent),
        )
    }
}

@Composable
private fun WizhyNavigationRail(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
) {
    NavigationRail(
        modifier = Modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
