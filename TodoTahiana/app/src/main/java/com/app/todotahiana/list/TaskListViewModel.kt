package com.app.todotahiana.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.todotahiana.data.Api
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

sealed class TaskListState {
    data object Loading : TaskListState()
    data class Success(val list: List<Task>) : TaskListState()
    data class Error(val message: String) : TaskListState()
}

class TaskListViewModel : ViewModel() {
    private val webService = Api.tasksWebService

    val tasksStateFlow = MutableStateFlow<TaskListState>(TaskListState.Loading)

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            tasksStateFlow.value = TaskListState.Loading
            kotlinx.coroutines.delay(2000)
            try {
                val response = webService.fetchTasks()
                if (!response.isSuccessful) {
                    val message = "Erreur ${response.code()}: ${response.message()}"
                    Log.e("Network", message)
                    tasksStateFlow.value = TaskListState.Error(message)
                    return@launch
                }
                val fetchedTasks = response.body()!!.results
                tasksStateFlow.value = TaskListState.Success(fetchedTasks)
            } catch (e: Exception) {
                val message = e.message ?: "Erreur réseau"
                Log.e("Network", message, e)
                tasksStateFlow.value = TaskListState.Error(message)
            }
        }
    }

    fun create(task: Task) {
        viewModelScope.launch {
            val currentList = (tasksStateFlow.value as? TaskListState.Success)?.list ?: return@launch
            try {
                val response = webService.create(task)
                if (!response.isSuccessful) {
                    val message = "Erreur ${response.code()}: ${response.raw()}"
                    Log.e("Network", message)
                    tasksStateFlow.value = TaskListState.Error(message)
                    return@launch
                }

                val createdTask = response.body()!!
                val currentList = (tasksStateFlow.value as? TaskListState.Success)?.list.orEmpty()
                tasksStateFlow.value = TaskListState.Success(currentList + createdTask)
                tasksStateFlow.value = TaskListState.Success(currentList + createdTask)
            } catch (e: Exception) {
                val message = e.message ?: "Erreur réseau"
                Log.e("Network", message, e)
                tasksStateFlow.value = TaskListState.Error(message)
            }
        }
    }

    fun update(task: Task) {
        viewModelScope.launch {
            val currentList = (tasksStateFlow.value as? TaskListState.Success)?.list ?: return@launch
            try {
                val response = webService.update(task)
                if (!response.isSuccessful) {
                    val message = "Erreur ${response.code()}: ${response.raw()}"
                    Log.e("Network", message)
                    tasksStateFlow.value = TaskListState.Error(message)
                    return@launch
                }

                val updatedTask = response.body()!!
                val currentList = (tasksStateFlow.value as? TaskListState.Success)?.list.orEmpty()
                val updatedList = currentList.map {
                    if (it.id == updatedTask.id) updatedTask else it
                }
                tasksStateFlow.value = TaskListState.Success(updatedList)
            } catch (e: Exception) {
                val message = e.message ?: "Erreur réseau"
                Log.e("Network", message, e)
                tasksStateFlow.value = TaskListState.Error(message)
            }
        }
    }

    fun delete(task: Task) {
        viewModelScope.launch {
            val currentList = (tasksStateFlow.value as? TaskListState.Success)?.list.orEmpty()
            tasksStateFlow.value = TaskListState.Success(currentList - task)
            try {
                val response = webService.delete(task.id)
                if (!response.isSuccessful) {
                    val message = "Erreur ${response.code()}: ${response.raw()}"
                    Log.e("Network", message)
                    tasksStateFlow.value = TaskListState.Error(message)
                    return@launch
                }

                tasksStateFlow.value = TaskListState.Success(currentList - task)
            } catch (e: Exception) {
                val message = e.message ?: "Erreur réseau"
                Log.e("Network", message, e)
                tasksStateFlow.value = TaskListState.Error(message)
            }
        }
    }

    fun toggleComplete(task: Task) {
        viewModelScope.launch {
            try {
                val newCompleted = !task.isCompleted
                val response = if (newCompleted) {
                    webService.close(task.id)
                } else {
                    webService.reopen(task.id)
                }
                if (!response.isSuccessful) {
                    val message = "Erreur ${response.code()}: ${response.raw()}"
                    Log.e("Network", message)
                    tasksStateFlow.value = TaskListState.Error(message)
                    return@launch
                }

                val currentList = (tasksStateFlow.value as? TaskListState.Success)?.list.orEmpty()
                val updatedList = currentList.map {
                    if (it.id == task.id) it.copy(isCompleted = newCompleted) else it
                }
                tasksStateFlow.value = TaskListState.Success(updatedList)
            } catch (e: Exception) {
                val message = e.message ?: "Erreur réseau"
                Log.e("Network", message, e)
                tasksStateFlow.value = TaskListState.Error(message)
            }
        }
    }
}