package com.example.tasks

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.datastore.preferences.preferencesDataStore
import com.example.tasks.data.*
import com.example.tasks.data.NewYearRepository

private val Context.dataStore by preferencesDataStore(name = "user_preferences")

interface AppContainer {
    val tasksRepository: TasksRepository
    val userPreferencesRepository: UserPreferencesRepository
    val newYearRepository: NewYearRepository
    val fortuneRepository: FortuneRepository
}

@RequiresApi(Build.VERSION_CODES.O)
class AppDataContainer(private val context: Context) : AppContainer {
    override val tasksRepository: TasksRepository by lazy {
        TasksRepository(TaskDatabase.getDatabase(context).taskDao())
    }

    override val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    override val fortuneRepository: FortuneRepository by lazy {
        FortuneRepository()
    }

    override val newYearRepository: NewYearRepository by lazy {
        NewYearRepository(
            apiService = RetrofitClient.apiService,
            holidayImageDao = TaskDatabase.getDatabase(context).holidayImageDao(),
            fortuneRepository = fortuneRepository,
            tasksRepository = tasksRepository
        )
    }
}