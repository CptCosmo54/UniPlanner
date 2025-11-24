package com.example.uniplanner

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val due: String,
    val priority: Int,
    val subject: String,
    val description: String
)

class TaskViewModel(
    private val store: UniPlannerDataStore,
    private val context: Context
) : ViewModel() {

    val tasks = mutableStateListOf<Task>()

    init {
        viewModelScope.launch {
            store.tasksFlow.collect { saved ->
                tasks.clear()
                tasks.addAll(saved)
            }
        }
    }

    fun addTask(title: String, due: String, priority: Int, subject: String, description: String) {
        val newTask = Task(
            title = title,
            due = due,
            priority = priority,
            subject = subject,
            description = description
        )

        tasks.add(0, newTask)

        viewModelScope.launch {
            store.saveTasks(tasks.toList())

            if (store.getNotificationsEnabledOnce()) {
                NotificationHelper.showTaskCreatedNotification(context, newTask)
            }
        }
    }

    fun deleteTask(taskId: String) {
        val index = tasks.indexOfFirst { it.id == taskId }
        if (index != -1) {
            tasks.removeAt(index)
            viewModelScope.launch { store.saveTasks(tasks.toList()) }
        }
    }
}
