package com.example.todolistwithworkmanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.todolistwithworkmanager.data.model.ToDoItem

@Database(
    entities = [ToDoItem::class],
    version = 1,
    exportSchema = false
)
abstract class ToDoDatabase : RoomDatabase() {
    abstract fun toDoDao(): ToDoDao
}