package com.example.todolistwithworkmanager.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.example.todolistwithworkmanager.data.repository.ToDoRepositoryImpl
import com.example.todolistwithworkmanager.domain.ToDoIntent
import com.example.todolistwithworkmanager.presentation.repository.ToDoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: ToDoRepository
) : ViewModel(){

    private val _state = MutableStateFlow(ToDoUiState())
    val state: StateFlow<ToDoUiState> = _state

    private val _events = MutableStateFlow<MainEvent?>(null)
    val events = _events


    init {
        observeFromDb()
    }


    private fun observeFromDb() {
        viewModelScope.launch {
            repository.getAllToDoItems().asFlow().collect { list ->
                reduce { it.copy(items = list) }
            }
        }
    }

    fun dispatch(intent: ToDoIntent) {
        when (intent) {

            is ToDoIntent.EnterText -> reduce {
                it.copy(input = intent.text)
            }

            is ToDoIntent.AddItem -> {
                viewModelScope.launch {
                    val text = _state.value.input.trim()
                    if (text.isNotEmpty()) {
                        repository.addToDoItem(text)
                        reduce { it.copy(input = "") }
                    }
                }
            }

            is ToDoIntent.Toggle -> {
                viewModelScope.launch {
                    repository.toggleCompleted(intent.item)
                }
            }

            is ToDoIntent.Delete -> {
                viewModelScope.launch {
                    repository.softDeleteToDoItem(intent.item)
                }
            }

            is ToDoIntent.SyncNow -> {
                _events.value = MainEvent.SyncOnce
            }

        }
    }

    private fun reduce(transform: (ToDoUiState) -> ToDoUiState) {
        _state.value = transform(_state.value)
    }
}