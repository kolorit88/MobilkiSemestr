package com.example.tasks.di

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tasks.TaskApplication
import com.example.tasks.ui.HomeViewModel
import com.example.tasks.ui.TaskEntryViewModel

object AppViewModelProvider {
    @RequiresApi(Build.VERSION_CODES.O)
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                tasksRepository = taskApplication().container.tasksRepository,
                userPreferencesRepository = taskApplication().container.userPreferencesRepository,
                newYearRepository = taskApplication().container.newYearRepository
            )
        }

        initializer {
            val savedStateHandle = createSavedStateHandle()
            val taskId = savedStateHandle.get<Int>("taskId")
            val initialDate = savedStateHandle.get<Long>("date")

            TaskEntryViewModel(
                tasksRepository = taskApplication().container.tasksRepository,
                taskId = taskId,
                initialDate = initialDate
            )
        }
    }
}

fun CreationExtras.taskApplication(): TaskApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TaskApplication)