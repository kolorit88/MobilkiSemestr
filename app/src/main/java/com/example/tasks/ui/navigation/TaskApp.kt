package com.example.tasks.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tasks.di.AppViewModelProvider
import com.example.tasks.ui.HomeScreen
import com.example.tasks.ui.HomeViewModel
import com.example.tasks.ui.TaskEntryScreen
import java.time.LocalDate

object TasksDestinations {
    const val HOME_ROUTE = "home"
    const val TASK_ENTRY_ROUTE = "task_entry_route"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TaskApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = TasksDestinations.HOME_ROUTE,
        modifier = modifier
    ) {
        composable(route = TasksDestinations.HOME_ROUTE) {
            val homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
            HomeScreen(
                viewModel = homeViewModel,
                navigateToTaskEntry = {
                    // Блокируем создание задач вручную
                    // Можно показать сообщение или ничего не делать
                },
                navigateToTaskDetail = { taskId ->
                    // Оставляем возможность просмотра существующих задач
                    navController.navigate(
                        "${TasksDestinations.TASK_ENTRY_ROUTE}/$taskId"
                    )
                }
            )
        }

        composable(
            route = "${TasksDestinations.TASK_ENTRY_ROUTE}/{taskId}?date={date}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                    defaultValue = 0
                },
                navArgument("date") {
                    type = NavType.LongType
                    defaultValue = LocalDate.now().toEpochDay()
                }
            )
        ) { entry ->
            val taskId = entry.arguments?.getInt("taskId") ?: 0

            if (taskId > 0) {
                // Разрешаем просмотр существующих задач
                TaskEntryScreen(
                    navigateBack = { navController.popBackStack() },
                    onNavigateUp = { navController.navigateUp() },
                    canNavigateBack = true
                )
            } else {
                // Блокируем создание новых задач
                navController.popBackStack()
            }
        }
    }
}