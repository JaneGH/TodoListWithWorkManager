package com.example.todolistwithworkmanager.di

import android.app.Application
import androidx.room.Room
import com.example.todolistwithworkmanager.data.local.ToDoDao
import com.example.todolistwithworkmanager.data.local.ToDoDatabase
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Singleton
    @Provides
    fun provideDatabase(app: Application): ToDoDatabase =
        Room.databaseBuilder(
            app,
            ToDoDatabase::class.java,
            "todo_db"
        ).build()

    @Provides
    fun provideToDoDao(db: ToDoDatabase): ToDoDao = db.toDoDao()

    @Singleton
    @Provides
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

//    @Provides
//    @Singleton
//    fun provideWorkManager(@ApplicationContext context: Context): WorkManager {
//        return WorkManager.getInstance(context)
//    }
}
