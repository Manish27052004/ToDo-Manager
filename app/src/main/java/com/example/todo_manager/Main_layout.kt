package com.example.todo_manager

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScaffoldMainLayout(
    navController: NavController,
    tasks: List<Task>,
    onToggleTaskCompleted: (String) -> Unit,
    // Parameters for selection mode
    selectedTaskId: String?,
    onTaskSelect: (String) -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelectedTask: () -> Unit,
    onEditTask: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf("tasks") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showFilterDropdown by remember { mutableStateOf(false) }

    val isSelectionActive = selectedTaskId != null

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    "ToDo Manager Menu",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
                Divider(modifier = Modifier.padding(bottom = 8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.Checklist, contentDescription = "Tasks") },
                    label = { Text("Tasks") },
                    selected = selectedTab == "tasks",
                    onClick = { selectedTab = "tasks"; scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = "Calendar") },
                    label = { Text("Calendar") },
                    selected = selectedTab == "calendar",
                    onClick = { selectedTab = "calendar"; scope.launch { drawerState.close() } },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (isSelectionActive) "1 Selected" else "ToDo Manager") },
                    navigationIcon = {
                        if (isSelectionActive) {
                            IconButton(onClick = onClearSelection) { // CANCEL action
                                Icon(Icons.Filled.Close, contentDescription = "Cancel Selection")
                            }
                        } else {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Filled.Menu, contentDescription = "Open Menu")
                            }
                        }
                    },
                    actions = {
                        if (isSelectionActive && selectedTaskId != null) {
                            IconButton(onClick = { onEditTask(selectedTaskId) }) { // EDIT action
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Task")
                            }
                            IconButton(onClick = onDeleteSelectedTask) { // DELETE action
                                Icon(Icons.Filled.Delete, contentDescription = "Delete Task")
                            }
                        } else if (selectedTab == "tasks") {
                            Box {
                                IconButton(onClick = { showFilterDropdown = true }) {
                                    Icon(Icons.Filled.FilterList, contentDescription = "Filter tasks")
                                }
                                DropdownMenu(
                                    expanded = showFilterDropdown,
                                    onDismissRequest = { showFilterDropdown = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("All Tasks") },
                                        onClick = { selectedFilter = "All"; showFilterDropdown = false },
                                        leadingIcon = { Icon(if (selectedFilter == "All") Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Completed Tasks") },
                                        onClick = { selectedFilter = "Completed"; showFilterDropdown = false },
                                        leadingIcon = { Icon(if (selectedFilter == "Completed") Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank, contentDescription = null) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Not Completed Tasks") },
                                        onClick = { selectedFilter = "Not Completed"; showFilterDropdown = false },
                                        leadingIcon = { Icon(if (selectedFilter == "Not Completed") Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank, contentDescription = null) }
                                    )
                                }
                            }
                        }
                    },
                    colors = if (isSelectionActive) TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.secondaryContainer) else TopAppBarDefaults.topAppBarColors()
                )
            },
            floatingActionButton = {
                if (selectedTab == "tasks" && !isSelectionActive) {
                    FloatingActionButton(onClick = { navController.navigate("add_task_screen") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add New Task")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                val currentTasksToShow = if (selectedTab == "tasks") {
                    when (selectedFilter) {
                        "Completed" -> tasks.filter { it.isCompleted }
                        "Not Completed" -> tasks.filter { !it.isCompleted }
                        else -> tasks
                    }
                } else {
                    emptyList()
                }

                when (selectedTab) {
                    "tasks" -> TaskScreen(
                        tasks = currentTasksToShow,
                        onToggleTaskCompleted = onToggleTaskCompleted,
                        selectedTaskId = selectedTaskId,
                        onTaskSelect = onTaskSelect,
                        onClearSelection = onClearSelection
                    )
                    "calendar" -> CalenderMainLayout()
                }
            }
        }
    }
}

@Composable
fun TaskScreen(
    tasks: List<Task>,
    onToggleTaskCompleted: (taskId: String) -> Unit,
    selectedTaskId: String?,
    onTaskSelect: (String) -> Unit,
    onClearSelection: () -> Unit
) {
    if (tasks.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
            Text(
                "No tasks here for the current filter. \nTap the '+' button to add a new one!",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks, key = { task -> task.id }) { task ->
                elevated_card(
                    task = task,
                    isCompleted = task.isCompleted,
                    onToggleComplete = {
                        if (task.id == selectedTaskId) {
                            onClearSelection()
                        }
                        onToggleTaskCompleted(task.id)
                    },
                    isSelected = task.id == selectedTaskId,
                    onLongPress = { onTaskSelect(task.id) },
                    onClick = {
                        if (selectedTaskId != null) {
                            if (task.id == selectedTaskId) {
                                onClearSelection()
                            } else {
                                onTaskSelect(task.id)
                            }
                        } else {
                            onToggleTaskCompleted(task.id)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun elevated_card(
    task: Task,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit,
    isSelected: Boolean,
    onLongPress: () -> Unit,
    onClick: () -> Unit
) {
    val cardContainerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    } else {
        Color(0xFFE3F2FD)
    }
    val cardContentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(task.id, isSelected) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { onLongPress() }
                )
            },
        colors = CardDefaults.elevatedCardColors(
            containerColor = cardContainerColor,
            contentColor = cardContentColor
        )
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, top = 12.dp, bottom = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { onToggleComplete() },
                modifier = Modifier.padding(top = 0.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = cardContentColor
                )
                if (task.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        color = cardContentColor.copy(alpha = 0.8f)
                    )
                }

                val hasStartDateInfo = task.taskStartDateMillis != null || task.taskStartHour != null
                val hasDeadlineInfo = task.deadLineDateMillis != null || task.deadlineHour != null

                if (hasStartDateInfo || hasDeadlineInfo) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }

                if (hasStartDateInfo) {
                    Text("Starts:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = cardContentColor)
                    task.taskStartDateMillis?.let {
                        Text("Date: ${dateFormat.format(Date(it))}", style = MaterialTheme.typography.bodySmall, color = cardContentColor.copy(alpha = 0.8f))
                    }
                    if (task.taskStartHour != null && task.taskStartMinute != null) {
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, task.taskStartHour)
                            set(Calendar.MINUTE, task.taskStartMinute)
                        }
                        Text("Time: ${timeFormat.format(cal.time)}", style = MaterialTheme.typography.bodySmall, color = cardContentColor.copy(alpha = 0.8f))
                    }
                    if (hasDeadlineInfo) Spacer(modifier = Modifier.height(6.dp))
                }

                if (hasDeadlineInfo) {
                    Text("Deadline:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = cardContentColor)
                    task.deadLineDateMillis?.let {
                        Text("Date: ${dateFormat.format(Date(it))}", style = MaterialTheme.typography.bodySmall, color = cardContentColor.copy(alpha = 0.8f))
                    }
                    if (task.deadlineHour != null && task.deadlineMinute != null) {
                        val cal = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, task.deadlineHour)
                            set(Calendar.MINUTE, task.deadlineMinute)
                        }
                        Text("Time: ${timeFormat.format(cal.time)}", style = MaterialTheme.typography.bodySmall, color = cardContentColor.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }
}

@Composable
fun CalenderMainLayout() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Calendar View Placeholder")
    }
}

