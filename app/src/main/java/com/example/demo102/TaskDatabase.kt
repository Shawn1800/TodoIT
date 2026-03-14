package com.example.demo102

import androidx.room.Database
import androidx.room.RoomDatabase
// used to connnect all db class together
@Database(entities = [Task::class], version = 1)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}