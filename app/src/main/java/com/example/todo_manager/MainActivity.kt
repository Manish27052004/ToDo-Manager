package com.example.todo_manager

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todo_manager.ui.theme.ToDoManagerTheme

class MainActivity : ComponentActivity() {

    private val taskViewModel: TaskViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToDoManagerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        navController = rememberNavController(),
                        taskViewModel = taskViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController, taskViewModel: TaskViewModel) {
    val tasks by taskViewModel.allTasks.observeAsState(initial = emptyList())
    val selectedTaskId by taskViewModel.selectedTaskId.collectAsState()
    val context = LocalContext.current // Get context for Toast

    NavHost(navController = navController, startDestination = "main_screen") {
        composable("main_screen") { navBackStackEntry ->

            val newTask = navBackStackEntry.savedStateHandle.get<Task>("new_task")
            if (newTask != null) {
                taskViewModel.addTask(newTask)
                navBackStackEntry.savedStateHandle.remove<Task>("new_task")
            }

            ScaffoldMainLayout(
                navController = navController,
                tasks = tasks,
                onToggleTaskCompleted = { taskId ->
                    taskViewModel.toggleTaskCompleted(taskId)
                },
                selectedTaskId = selectedTaskId,
                onTaskSelect = { taskId -> taskViewModel.selectTask(taskId) },
                onClearSelection = { taskViewModel.clearSelectedTask() },
                onDeleteSelectedTask = { taskViewModel.deleteSelectedTask() },
                onEditTask = { taskIdToEdit ->

                    navController.navigate("edit_task_screen/$taskIdToEdit")
                }
            )
        }
        composable("add_task_screen") {
            Add_icon_function(navController = navController)
        }

        composable("edit_task_screen/{taskId}") { backStackEntry ->
            val taskIdToEdit = backStackEntry.arguments?.getString("taskId")
            if (taskIdToEdit != null) {

                EditTaskScreen(
                    navController = navController,
                    taskViewModel = taskViewModel,
                    taskId = taskIdToEdit
                )
            } else {

                Toast.makeText(context, "Error: Task ID missing for edit.", Toast.LENGTH_LONG).show()
                navController.popBackStack()
            }
        }
    }
}

