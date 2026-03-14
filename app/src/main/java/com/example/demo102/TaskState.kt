package com.example.demo102

data class TaskState(
    val tasks: List<Task> = emptyList(),
    val CurrentTaskText : String = "",  // For SetTask event
    val isLoading: Boolean = false,
    val errorMessage: String? = null    // ypu dont nned taskId here
)