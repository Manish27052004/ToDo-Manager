package com.example.todo_manager

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Add_icon_function(navController: NavController) {
    var taskName by remember { mutableStateOf("") }
    var taskDescription by remember { mutableStateOf("") }
    var taskStartDateMillis by remember { mutableStateOf<Long?>(null) }
    var deadLineDateMillis by remember { mutableStateOf<Long?>(null) }
    var showTaskStartDatePickerDialog by remember { mutableStateOf(false) }
    var showDeadlineDatePickerDialog by remember { mutableStateOf(false) }
    var taskStartHour by remember { mutableStateOf<Int?>(null) }
    var taskStartMinute by remember { mutableStateOf<Int?>(null) }
    var showTaskStartTimePickerDialog by remember { mutableStateOf(false) }
    var deadlineHour by remember { mutableStateOf<Int?>(null) }
    var deadlineMinute by remember { mutableStateOf<Int?>(null) }
    var showDeadlineTimePickerDialog by remember { mutableStateOf(false) }

    val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add New Task") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val newTask = Task(
                                id = UUID.randomUUID().toString(),
                                name = taskName,
                                description = taskDescription,
                                taskStartDateMillis = taskStartDateMillis,
                                taskStartHour = taskStartHour,
                                taskStartMinute = taskStartMinute,
                                deadLineDateMillis = deadLineDateMillis,
                                deadlineHour = deadlineHour,
                                deadlineMinute = deadlineMinute,
                                isCompleted = false
                            )

                            navController.previousBackStackEntry?.savedStateHandle?.set("new_task", newTask)
                            navController.popBackStack()
                        },
                        enabled = taskName.isNotBlank()
                    ) {
                        Text("Save")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(value = taskName, onValueChange = { taskName = it }, label = { Text("Enter Task Name") })
            OutlinedTextField(value = taskDescription, onValueChange = { taskDescription = it }, label = { Text("Enter Task Description") })
            HorizontalDivider()
            Box(modifier = Modifier.border(width = 2.dp, color = Color.Black), contentAlignment = Alignment.Center) {
                Text("Task Starts At", modifier = Modifier.padding(8.dp), fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = "Calendar")
                Text("Date", modifier = Modifier.padding(5.dp), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Box(modifier = Modifier.fillMaxWidth().padding(end = 10.dp), contentAlignment = Alignment.CenterEnd) {
                    OutlinedButton(onClick = { showTaskStartDatePickerDialog = true }) {
                        Text(taskStartDateMillis?.let { dateFormatter.format(Date(it)) } ?: "Select Date")
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTimeFilled, contentDescription = "Clock")
                Text("Time", modifier = Modifier.padding(5.dp), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Box(modifier = Modifier.fillMaxWidth().padding(end = 10.dp), contentAlignment = Alignment.CenterEnd) {
                    OutlinedButton(onClick = { showTaskStartTimePickerDialog = true }) {
                        val formattedTime = if (taskStartHour != null && taskStartMinute != null) {
                            val cal = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, taskStartHour!!); set(Calendar.MINUTE, taskStartMinute!!) }
                            timeFormatter.format(cal.time)
                        } else { "Select Time" }
                        Text(formattedTime)
                    }
                }
            }
            HorizontalDivider()
            Box(modifier = Modifier.border(width = 2.dp, color = Color.Black), contentAlignment = Alignment.Center) {
                Text("Dead Line", modifier = Modifier.padding(8.dp), fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = "Calendar")
                Text("Date", modifier = Modifier.padding(5.dp), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Box(modifier = Modifier.fillMaxWidth().padding(end = 10.dp), contentAlignment = Alignment.CenterEnd) {
                    OutlinedButton(onClick = { showDeadlineDatePickerDialog = true }) {
                        Text(deadLineDateMillis?.let { dateFormatter.format(Date(it)) } ?: "Select Date")
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(start = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTimeFilled, contentDescription = "Clock")
                Text("Time", modifier = Modifier.padding(5.dp), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Box(modifier = Modifier.fillMaxWidth().padding(end = 10.dp), contentAlignment = Alignment.CenterEnd) {
                    OutlinedButton(onClick = { showDeadlineTimePickerDialog = true }) {
                        val formattedTime = if (deadlineHour != null && deadlineMinute != null) {
                            val cal = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, deadlineHour!!); set(Calendar.MINUTE, deadlineMinute!!) }
                            timeFormatter.format(cal.time)
                        } else { "Select Time" }
                        Text(text = formattedTime)
                    }
                }
            }
        }
    }

    if (showTaskStartDatePickerDialog) { DatePickerDialogComposable(onDateSelected = { taskStartDateMillis = it; showTaskStartDatePickerDialog = false }, onDismiss = { showTaskStartDatePickerDialog = false }) }
    if (showDeadlineDatePickerDialog) { DatePickerDialogComposable(onDateSelected = { deadLineDateMillis = it; showDeadlineDatePickerDialog = false }, onDismiss = { showDeadlineDatePickerDialog = false }) }
    if (showTaskStartTimePickerDialog) { TimePickerDialogComposable(initialHour = taskStartHour, initialMinute = taskStartMinute, onTimeSelected = { h, m -> taskStartHour = h; taskStartMinute = m; showTaskStartTimePickerDialog = false }, onDismiss = { showTaskStartTimePickerDialog = false }) }
    if (showDeadlineTimePickerDialog) { TimePickerDialogComposable(initialHour = deadlineHour, initialMinute = deadlineMinute, onTimeSelected = { h, m -> deadlineHour = h; deadlineMinute = m; showDeadlineTimePickerDialog = false }, onDismiss = { showDeadlineTimePickerDialog = false }) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerDialogComposable(onDateSelected: (Long) -> Unit, onDismiss: () -> Unit) {
    val datePickerState = rememberDatePickerState()
    DatePickerDialog(onDismissRequest = onDismiss, confirmButton = { TextButton(onClick = { datePickerState.selectedDateMillis?.let(onDateSelected) }) { Text("OK") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialogComposable(initialHour: Int?, initialMinute: Int?, onTimeSelected: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    val timePickerState = rememberTimePickerState(initialHour = initialHour ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY), initialMinute = initialMinute ?: Calendar.getInstance().get(Calendar.MINUTE), is24Hour = true)
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Select Time") }, text = { Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TimePicker(state = timePickerState) } }, confirmButton = { TextButton(onClick = { onTimeSelected(timePickerState.hour, timePickerState.minute) }) { Text("OK") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

@Preview(showBackground = true)
@Composable
fun AddIconFunctionPreview() { Add_icon_function(navController = rememberNavController()) }
