package com.example.todolistwithworkmanager.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.example.todolistwithworkmanager.data.local.ToDoDao
import com.example.todolistwithworkmanager.data.model.ToDoItem
import com.example.todolistwithworkmanager.data.remote.FirebaseRemoteDataSource
import com.example.todolistwithworkmanager.presentation.repository.ToDoRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ToDoRepositoryImpl @Inject constructor(
    private val toDoDao: ToDoDao,
    private val remote: FirebaseRemoteDataSource
) : ToDoRepository {

    override fun getAllToDoItems(): LiveData<List<ToDoItem>> {
        return toDoDao.observeAll().asLiveData()
    }

    override suspend fun addToDoItem(title: String) {
        val item = ToDoItem(
            title = title,
            isCompleted = false,
            needsSync = true,
            isDeleted = false
        )
        toDoDao.upsert(item)
    }

    override suspend fun toggleCompleted(item: ToDoItem) {
        val updated = item.copy(
            isCompleted = !item.isCompleted,
            needsSync = true,
            updatedAt = System.currentTimeMillis()
        )
        toDoDao.upsert(updated)
    }

    override suspend fun softDeleteToDoItem(item: ToDoItem) {
        val updated = item.copy(
            isDeleted = true,
            needsSync = true,
            updatedAt = System.currentTimeMillis()
        )
        toDoDao.upsert(updated)
    }

    override suspend fun syncPendingItems() {
        val pending = toDoDao.getItemsNeedingSync()

        for (item in pending) {
            try {
                if (item.isDeleted) {
                    remote.deleteItem(item.id)
                    toDoDao.hardDeleteById(item.id)
                } else {
                    val synced = item.copy(
                        needsSync = false,
                        updatedAt = System.currentTimeMillis()
                    )
                    remote.upsertItem(synced)
                    toDoDao.upsert(synced)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
