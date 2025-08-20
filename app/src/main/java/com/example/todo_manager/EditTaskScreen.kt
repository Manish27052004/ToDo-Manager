package com.example.todo_manager

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    navController: NavController,
    taskViewModel: TaskViewModel,
    taskId: String
) {
    val context = LocalContext.current

    var taskName by rememberSaveable { mutableStateOf("") }
    var taskDescription by rememberSaveable { mutableStateOf("") }
    var startDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var startHour by rememberSaveable { mutableStateOf<Int?>(null) }
    var startMinute by rememberSaveable { mutableStateOf<Int?>(null) }
    var deadlineDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    var deadlineHour by rememberSaveable { mutableStateOf<Int?>(null) }
    var deadlineMinute by rememberSaveable { mutableStateOf<Int?>(null) }
    var originalIsCompleted by rememberSaveable { mutableStateOf(false) }
    var isDataPopulated by rememberSaveable(key = taskId) { mutableStateOf(false) }


    var showStartDatePicker by rememberSaveable { mutableStateOf(false) }
    var showStartTimePicker by rememberSaveable { mutableStateOf(false) }
    var showDeadlineDatePicker by rememberSaveable { mutableStateOf(false) }
    var showDeadlineTimePicker by rememberSaveable { mutableStateOf(false) }

    val currentCalendar = Calendar.getInstance()
    val yearRange = IntRange(currentCalendar.get(Calendar.YEAR) - 100, currentCalendar.get(Calendar.YEAR) + 100)

    LaunchedEffect(key1 = taskId) {
        taskViewModel.getTaskByIdFlow(taskId).collectLatest { task ->
            if (task != null) {
                if (!isDataPopulated) {
                    taskName = task.name
                    taskDescription = task.description
                    startDateMillis = task.taskStartDateMillis
                    startHour = task.taskStartHour
                    startMinute = task.taskStartMinute
                    deadlineDateMillis = task.deadLineDateMillis
                    deadlineHour = task.deadlineHour
                    deadlineMinute = task.deadlineMinute
                    originalIsCompleted = task.isCompleted
                    isDataPopulated = true
                }
            } else {
                Toast.makeText(context, "Task not found (ID: $taskId). Might have been deleted.", Toast.LENGTH_LONG).show()
                navController.popBackStack()
            }
        }
    }

    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Task") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (!isDataPopulated) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
                Text("Loading task...", modifier = Modifier.padding(top = 70.dp))
            }
        } else {
            // --- Material 3 DatePickerStates ---
            val startDatePickerState = rememberDatePickerState(
                initialSelectedDateMillis = startDateMillis,
                yearRange = yearRange,
                selectableDates = object : SelectableDates { override fun isSelectableDate(utcTimeMillis: Long): Boolean = true }
            )
            val deadlineDatePickerState = rememberDatePickerState(
                initialSelectedDateMillis = deadlineDateMillis,
                yearRange = yearRange,
                selectableDates = object : SelectableDates { override fun isSelectableDate(utcTimeMillis: Long): Boolean = true }
            )


            val startTimePickerState = rememberTimePickerState(
                initialHour = startHour ?: currentCalendar.get(Calendar.HOUR_OF_DAY),
                initialMinute = startMinute ?: currentCalendar.get(Calendar.MINUTE),
                is24Hour = true // Or use LocalConfiguration.current.is24HourFormat
            )
            val deadlineTimePickerState = rememberTimePickerState(
                initialHour = deadlineHour ?: currentCalendar.get(Calendar.HOUR_OF_DAY),
                initialMinute = deadlineMinute ?: currentCalendar.get(Calendar.MINUTE),
                is24Hour = true
            )

            // --- Start Date Picker Dialog ---
            if (showStartDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showStartDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            startDatePickerState.selectedDateMillis?.let {
                                startDateMillis = it

                            }
                            showStartDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = startDatePickerState)
                }
            }

            // --- Start Time Picker Dialog (Custom using Dialog) ---
            if (showStartTimePicker) {
                Dialog(onDismissRequest = { showStartTimePicker = false }) {
                    Surface(
                        modifier = Modifier.padding(16.dp),
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 8.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Text("Select Start Time", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 16.dp))
                            TimePicker(state = startTimePickerState)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showStartTimePicker = false }) { Text("Cancel") }
                                Spacer(Modifier.width(8.dp))
                                TextButton(onClick = {
                                    startHour = startTimePickerState.hour
                                    startMinute = startTimePickerState.minute

                                    showStartTimePicker = false
                                }) { Text("OK") }
                            }
                        }
                    }
                }
            }


            if (showDeadlineDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDeadlineDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            deadlineDatePickerState.selectedDateMillis?.let {
                                deadlineDateMillis = it

                            }
                            showDeadlineDatePicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeadlineDatePicker = false }) { Text("Cancel") }
                    }
                ) {
                    DatePicker(state = deadlineDatePickerState)
                }
            }

            // --- Deadline Time Picker Dialog (Custom using Dialog) ---
            if (showDeadlineTimePicker) {
                Dialog(onDismissRequest = { showDeadlineTimePicker = false }) {
                    Surface(
                        modifier = Modifier.padding(16.dp),
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 8.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Text("Select Deadline Time", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 16.dp))
                            TimePicker(state = deadlineTimePickerState)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showDeadlineTimePicker = false }) { Text("Cancel") }
                                Spacer(Modifier.width(8.dp))
                                TextButton(onClick = {
                                    deadlineHour = deadlineTimePickerState.hour
                                    deadlineMinute = deadlineTimePickerState.minute

                                    showDeadlineTimePicker = false
                                }) { Text("OK") }
                            }
                        }
                    }
                }
            }


            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = taskName,
                    onValueChange = { taskName = it },
                    label = { Text("Task Name*") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = taskName.isBlank()
                )
                OutlinedTextField(
                    value = taskDescription,
                    onValueChange = { taskDescription = it },
                    label = { Text("Task Description") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 200.dp)
                )

                Text("Start Date & Time", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { showStartDatePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(startDateMillis?.let { dateFormat.format(Date(it)) } ?: "Select Start Date")
                            Icon(Icons.Filled.DateRange, contentDescription = "Select Start Date")
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = {
                            if (startDateMillis != null) {
                                showStartTimePicker = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = startDateMillis != null
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (startHour != null && startMinute != null) timeFormat.format(Calendar.getInstance().apply{set(Calendar.HOUR_OF_DAY, startHour!!); set(Calendar.MINUTE, startMinute!!)}.time) else "Select Start Time")
                            Icon(Icons.Filled.DateRange, contentDescription = "Select Start Time")
                        }
                    }
                }
                TextButton(onClick = {
                    startDateMillis = null; startHour = null; startMinute = null

                    Toast.makeText(context, "Cleared Start Date/Time", Toast.LENGTH_SHORT).show()
                }) { Text("Clear Start Date/Time") }


                Text("Deadline Date & Time", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { showDeadlineDatePicker = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(deadlineDateMillis?.let { dateFormat.format(Date(it)) } ?: "Select Deadline Date")
                            Icon(Icons.Filled.DateRange, contentDescription = "Select Deadline Date")
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = {
                            if (deadlineDateMillis != null) {
                                showDeadlineTimePicker = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = deadlineDateMillis != null
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (deadlineHour != null && deadlineMinute != null) timeFormat.format(Calendar.getInstance().apply{set(Calendar.HOUR_OF_DAY, deadlineHour!!); set(Calendar.MINUTE, deadlineMinute!!)}.time) else "Select Deadline Time")
                            Icon(Icons.Filled.DateRange, contentDescription = "Select Deadline Time")
                        }
                    }
                }
                TextButton(onClick = {
                    deadlineDateMillis = null; deadlineHour = null; deadlineMinute = null
                    Toast.makeText(context, "Cleared Deadline Date/Time", Toast.LENGTH_SHORT).show()
                }) { Text("Clear Deadline Date/Time") }

                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (taskName.isNotBlank()) {
                            val updatedTask = Task(
                                id = taskId, name = taskName.trim(), description = taskDescription.trim(),
                                taskStartDateMillis = startDateMillis, taskStartHour = startHour, taskStartMinute = startMinute,
                                deadLineDateMillis = deadlineDateMillis, deadlineHour = deadlineHour, deadlineMinute = deadlineMinute,
                                isCompleted = originalIsCompleted
                            )
                            taskViewModel.updateTask(updatedTask)
                            Toast.makeText(context, "Task Updated Successfully", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        } else {
                            Toast.makeText(context, "Task name cannot be empty.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = isDataPopulated
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}
