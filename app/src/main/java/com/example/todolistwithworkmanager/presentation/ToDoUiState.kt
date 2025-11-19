package com.example.todolistwithworkmanager.presentation

import com.example.todolistwithworkmanager.data.model.ToDoItem

data class ToDoUiState(
    val items: List<ToDoItem> = emptyList(),
    val input: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)