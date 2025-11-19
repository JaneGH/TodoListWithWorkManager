package com.example.todolistwithworkmanager.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

import androidx.room.*
import com.example.todolistwithworkmanager.data.model.ToDoItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ToDoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(toDoItem: ToDoItem)

    @Update
    suspend fun update(toDoItem: ToDoItem)

    @Delete
    suspend fun delete(toDoItem: ToDoItem)

    @Query("SELECT * FROM todo_items WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ToDoItem>>

    @Query("SELECT * FROM todo_items WHERE needsSync = 1")
    suspend fun getItemsNeedingSync(): List<ToDoItem>

    @Query("DELETE FROM todo_items WHERE id = :id")
    suspend fun hardDeleteById(id: String)
}
