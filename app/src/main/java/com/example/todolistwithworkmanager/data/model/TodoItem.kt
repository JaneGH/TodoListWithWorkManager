package com.example.todolistwithworkmanager.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "todo_items")
data class ToDoItem(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false,
    val needsSync: Boolean = true,
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
