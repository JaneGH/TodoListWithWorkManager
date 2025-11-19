package com.example.todolistwithworkmanager.presentation.repository

import androidx.lifecycle.LiveData
import com.example.todolistwithworkmanager.data.model.ToDoItem

interface ToDoRepository {
    fun getAllToDoItems(): LiveData<List<ToDoItem>>
    suspend fun addToDoItem(title: String)
    suspend fun toggleCompleted(item: ToDoItem)
    suspend fun softDeleteToDoItem(item: ToDoItem)
    suspend fun syncPendingItems()
}
