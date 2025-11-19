package com.example.todolistwithworkmanager.di

import com.example.todolistwithworkmanager.data.repository.ToDoRepositoryImpl
import com.example.todolistwithworkmanager.presentation.repository.ToDoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindToDoRepository(
        impl: ToDoRepositoryImpl
    ): ToDoRepository
}