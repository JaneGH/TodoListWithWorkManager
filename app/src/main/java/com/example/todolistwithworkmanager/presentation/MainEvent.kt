package com.example.todolistwithworkmanager.presentation

sealed interface MainEvent {
    object SyncOnce : MainEvent
}