package com.example.tasks.data

import kotlinx.coroutines.flow.Flow

class TasksRepository(private val taskDao: TaskDao) {
    fun getTasksForDateStream(date: Long): Flow<List<Task>> = taskDao.getTasksForDate(date)
    fun getTaskStream(id: Int): Flow<Task> = taskDao.getTask(id)
    suspend fun insertTask(task: Task) = taskDao.insert(task)
    suspend fun deleteTask(task: Task) = taskDao.delete(task)
    suspend fun updateTask(task: Task) = taskDao.update(task)
}
