package com.example.demo102

sealed interface TaskEvent {
    data object SaveTask: TaskEvent
    data class SetTask(val text:String):TaskEvent
//    data class EditTask(val task: Task) : TaskEvent

    data class DeleteTask(val task:Task): TaskEvent
}