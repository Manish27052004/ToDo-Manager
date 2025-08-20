package com.example.todo_manager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val taskDao: TaskDao
    val allTasks: LiveData<List<Task>>

    private val _selectedTaskId = MutableStateFlow<String?>(null)
    val selectedTaskId: StateFlow<String?> = _selectedTaskId.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        taskDao = database.taskDao()
        allTasks = taskDao.getAllTasks().asLiveData()
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            taskDao.insertTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskDao.updateTask(task)
            if (_selectedTaskId.value == task.id) {
                clearSelectedTask()
            }
        }
    }

    fun toggleTaskCompleted(taskId: String) {
        viewModelScope.launch {
            if (_selectedTaskId.value == taskId) {
                clearSelectedTask()
            }
            val task = taskDao.getTaskById(taskId)
            task?.let {
                val updatedTask = it.copy(isCompleted = !it.isCompleted)
                taskDao.updateTask(updatedTask)
            }
        }
    }

    fun selectTask(taskId: String) {
        _selectedTaskId.value = taskId
    }

    fun clearSelectedTask() {
        _selectedTaskId.value = null
    }

    fun deleteSelectedTask() {
        _selectedTaskId.value?.let { taskIdToDelete ->
            viewModelScope.launch {
                taskDao.deleteTaskById(taskIdToDelete)
                clearSelectedTask()
            }
        }
    }

    fun deleteTaskById(taskId: String) {
        viewModelScope.launch {
            taskDao.deleteTaskById(taskId)
            if (_selectedTaskId.value == taskId) {
                clearSelectedTask()
            }
        }
    }

    fun deleteAllTasks() {
        viewModelScope.launch {
            taskDao.deleteAllTasks()
            clearSelectedTask()
        }
    }


    fun getTaskByIdFlow(taskId: String): Flow<Task?> {
        return taskDao.getTaskByIdFlow(taskId)
    }
}
