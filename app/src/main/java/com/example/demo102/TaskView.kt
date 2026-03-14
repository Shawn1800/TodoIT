package com.example.demo102

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TaskView (
    private val dao:TaskDao
): ViewModel() {

    private val _state = MutableStateFlow(TaskState())
    val state: StateFlow<TaskState> = _state.asStateFlow()


    init {
        viewModelScope.launch {
            dao.getAllTasks().collect { taskList ->
                _state.update { it.copy(tasks = taskList) }
            }
        }
    }
    fun onEvent(event:TaskEvent){
        when(event){
            is TaskEvent.DeleteTask -> {
        viewModelScope.launch (Dispatchers.Default){
        dao.deleteTask(event.task)
                }
            }

            TaskEvent.SaveTask -> {
                val taskText = _state.value.CurrentTaskText

                if (taskText.isBlank()) return

                val task = Task(text = taskText) // Adjust based on your Task entity
                viewModelScope.launch {
                    dao.upsertTask(task)
                }
                // 3. Clear text after saving
                _state.update { it.copy(CurrentTaskText = "") }
            }
            is TaskEvent.SetTask -> {
               _state.update { it.copy(CurrentTaskText = event.text) }
            }

                 }
            }
        }

