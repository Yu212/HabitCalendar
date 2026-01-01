package com.yu212.habitcalendar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yu212.habitcalendar.data.CalendarEntity
import com.yu212.habitcalendar.ui.theme.AccentCompletion
import com.yu212.habitcalendar.ui.theme.AccentWeekHighlight
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitApp(viewModel: HabitViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val calendars by viewModel.calendars.collectAsStateWithLifecycle()
    val selectedCalendar by viewModel.selectedCalendar.collectAsStateWithLifecycle()
    val selectedCalendarId by viewModel.selectedCalendarId.collectAsStateWithLifecycle()
    val visibleMonth by viewModel.visibleMonth.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var calendarToDelete by remember { mutableStateOf<CalendarEntity?>(null) }

    val baseMonth = remember { YearMonth.now() }
    val basePage = remember { 5000 }
    val pagerState = rememberPagerState(
        initialPage = basePage,
        pageCount = { 10000 }
    )

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collectLatest { page ->
            val month = baseMonth.plusMonths((page - basePage).toLong())
            viewModel.setVisibleMonth(month)
        }
    }

    LaunchedEffect(visibleMonth) {
        val target = basePage + ChronoUnit.MONTHS.between(baseMonth, visibleMonth).toInt()
        if (target != pagerState.currentPage) {
            pagerState.animateScrollToPage(target)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                DrawerContent(
                    calendars = calendars,
                    selectedCalendarId = selectedCalendar?.id,
                    onSelect = {
                        viewModel.selectCalendar(it)
                        scope.launch { drawerState.close() }
                    },
                    onAdd = { showAddDialog = true },
                    onDelete = { calendarToDelete = it }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopBar(
                    onMenuClick = {
                        scope.launch {
                            if (drawerState.isClosed) drawerState.open() else drawerState.close()
                        }
                    },
                    title = selectedCalendar?.name ?: "",
                    visibleMonth = visibleMonth,
                    onPrev = { viewModel.moveMonth(-1) },
                    onNext = { viewModel.moveMonth(1) }
                )
            }
        ) { padding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) { page ->
                val pageMonth = baseMonth.plusMonths((page - basePage).toLong())
                val calendarId = selectedCalendarId

                if (calendarId == null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        StatsRow(
                            month = pageMonth,
                            monthCompletionCount = 0,
                            yearCompletionCount = 0,
                            yearDayCount = if (Year.isLeap(pageMonth.year.toLong())) 366 else 365
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        WeekdayRow()
                    }
                    return@HorizontalPager
                }

                val grid = remember(pageMonth) { generateMonthGrid(pageMonth) }
                val gridCompletions by viewModel
                    .completionsInRangeFlow(calendarId, grid.first().date, grid.last().date)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val monthCompletions by viewModel
                    .completionsInRangeFlow(calendarId, pageMonth.atDay(1), pageMonth.atEndOfMonth())
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val yearCompletions by viewModel
                    .completionsInRangeFlow(
                        calendarId,
                        LocalDate.of(pageMonth.year, 1, 1),
                        LocalDate.of(pageMonth.year, 12, 31)
                    )
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                val gridCompletionSet = remember(gridCompletions) {
                    gridCompletions.map { LocalDate.parse(it.date) }.toSet()
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    StatsRow(
                        month = pageMonth,
                        monthCompletionCount = monthCompletions.size,
                        yearCompletionCount = yearCompletions.size,
                        yearDayCount = if (Year.isLeap(pageMonth.year.toLong())) 366 else 365
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    WeekdayRow()
                    Spacer(modifier = Modifier.height(4.dp))
                    CalendarGrid(
                        month = pageMonth,
                        completions = gridCompletionSet,
                        onToggle = { viewModel.toggleCompletion(it) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddCalendarDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                viewModel.addCalendar(name)
                showAddDialog = false
            }
        )
    }

    calendarToDelete?.let { calendar ->
        ConfirmDeleteDialog(
            calendarName = calendar.name,
            onDismiss = { calendarToDelete = null },
            onConfirm = {
                viewModel.deleteCalendar(calendar.id)
                calendarToDelete = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(
    onMenuClick: () -> Unit,
    title: String,
    visibleMonth: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(text = title, fontWeight = FontWeight.SemiBold)
                Text(
                    text = String.format("%d-%02d", visibleMonth.year, visibleMonth.monthValue),
                    fontSize = 12.sp
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(imageVector = Icons.Filled.Menu, contentDescription = "Menu")
            }
        },
        actions = {
            IconButton(onClick = onPrev) {
                Icon(imageVector = Icons.Filled.ChevronLeft, contentDescription = "Previous month")
            }
            IconButton(onClick = onNext) {
                Icon(imageVector = Icons.Filled.ChevronRight, contentDescription = "Next month")
            }
        }
    )
}

@Composable
private fun StatsRow(
    month: YearMonth,
    monthCompletionCount: Int,
    yearCompletionCount: Int,
    yearDayCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = "Month: ${monthCompletionCount} / ${month.lengthOfMonth()}")
        Text(text = "Year: ${yearCompletionCount} / ${yearDayCount}")
    }
}

@Composable
private fun WeekdayRow() {
    val labels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    Row(modifier = Modifier.fillMaxWidth()) {
        labels.forEach { label ->
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    month: YearMonth,
    completions: Set<LocalDate>,
    onToggle: (LocalDate) -> Unit
) {
    val cells = remember(month) { generateMonthGrid(month) }
    val weeks = cells.chunked(7)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        weeks.forEach { week ->
            val isHighlighted = week.all { completions.contains(it.date) }
            val rowModifier = if (isHighlighted) {
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentWeekHighlight.copy(alpha = 0.3f))
            } else {
                Modifier
            }

            Row(
                modifier = rowModifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { cell ->
                    CalendarCellView(
                        modifier = Modifier.weight(1f),
                        cell = cell,
                        isCompleted = completions.contains(cell.date),
                        onToggle = onToggle
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarCellView(
    cell: CalendarCell,
    isCompleted: Boolean,
    onToggle: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = if (cell.inMonth) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggle(cell.date) },
        contentAlignment = Alignment.Center
    ) {
        if (isCompleted) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AccentCompletion.copy(alpha = 0.6f))
            )
        }
        Text(
            text = cell.date.dayOfMonth.toString(),
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DrawerContent(
    calendars: List<CalendarEntity>,
    selectedCalendarId: Long?,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit,
    onDelete: (CalendarEntity) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Calendars",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        calendars.forEach { calendar ->
            DrawerRow(
                calendar = calendar,
                isSelected = calendar.id == selectedCalendarId,
                onSelect = { onSelect(calendar.id) },
                onDelete = { onDelete(calendar) }
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(
            onClick = onAdd,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Text(text = "+ Add Calendar")
        }
    }
}

@Composable
private fun DrawerRow(
    calendar: CalendarEntity,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val background = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .clickable { onSelect() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = calendar.name, modifier = Modifier.weight(1f))
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Delete calendar"
            )
        }
    }
}

@Composable
private fun AddCalendarDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "New calendar") },
        text = {
            androidx.compose.material3.OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text("Name") }
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onConfirm(name) },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(text = "Add")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(text = "Cancel")
            }
        }
    )
}

@Composable
private fun ConfirmDeleteDialog(
    calendarName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Delete calendar") },
        text = { Text(text = "Delete \"$calendarName\"?") },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(text = "Delete")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(text = "Cancel")
            }
        }
    )
}
