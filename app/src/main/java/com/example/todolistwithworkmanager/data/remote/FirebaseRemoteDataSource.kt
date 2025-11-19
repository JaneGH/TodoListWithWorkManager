package com.example.todolistwithworkmanager.data.remote

import com.example.todolistwithworkmanager.data.model.ToDoItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val collection = firestore.collection("todos")

    suspend fun upsertItem(item: ToDoItem) {
        collection
            .document(item.id)
            .set(item)
            .await()
    }

    suspend fun deleteItem(id: String) {
        collection
            .document(id)
            .delete()
            .await()
    }
}