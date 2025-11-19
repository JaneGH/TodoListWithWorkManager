package com.example.todolistwithworkmanager.domain

import com.example.todolistwithworkmanager.data.model.ToDoItem

sealed class ToDoIntent {
    data class EnterText(val text: String) : ToDoIntent()
    data class Toggle(val item: ToDoItem) : ToDoIntent()
    data class Delete(val item: ToDoItem) : ToDoIntent()

    data class SyncNow(val item: ToDoItem) : ToDoIntent()
    object AddItem : ToDoIntent()
}
