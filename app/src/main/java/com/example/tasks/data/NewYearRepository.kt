// NewYearRepository.kt
package com.example.tasks.data

import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.*
import java.util.concurrent.TimeUnit

@RequiresApi(Build.VERSION_CODES.O)
class NewYearRepository(
    private val apiService: NewYearApiService,
    private val holidayImageDao: HolidayImageDao,
    private val fortuneRepository: FortuneRepository,
    private val tasksRepository: TasksRepository
) {


    suspend fun getDailyPokemonAndTask(date: Long): Pair<HolidayImage, Task?> {
        val localDate = java.time.LocalDate.ofEpochDay(date)
        val dayOfMonth = localDate.dayOfMonth

        // Получаем покемона для этой даты (детерминированно)
        val pokemonId = (dayOfMonth % 150) + 1  // 1-150 покемонов

        // Проверяем, есть ли уже задача на эту дату
        val existingTasks = tasksRepository.getTasksForDateStream(date).first()

        // Если сегодняшний день или прошедший, но без задачи - создаем
        val shouldCreateTask = existingTasks.isEmpty() &&
                (date <= java.time.LocalDate.now().toEpochDay())

        var task: Task? = null

        if (shouldCreateTask) {
            // Создаем автоматическую задачу с предсказанием
            task = Task(
                title = "Предсказание на ${localDate.dayOfMonth} декабря",
                description = fortuneRepository.getFortuneForDay(dayOfMonth),
                date = date,
                time = "09:00", // Задачи создаются на утро
                holidayImageUrl = null,
                isCompleted = false
            )

            // Сохраняем задачу в БД
            tasksRepository.insertTask(task)
        }

        // Получаем или кэшируем покемона для этой даты
        val holidayImage = getPokemonForDate(pokemonId, date)

        return Pair(holidayImage, task)
    }

    private suspend fun getPokemonForDate(pokemonId: Int, date: Long): HolidayImage {
        // Проверяем кэш для этой конкретной даты
        val cachedImage = holidayImageDao.getHolidayImageByDate(date).first()

        if (cachedImage != null) {
            return cachedImage
        }

        // Если нет в кэше - загружаем из API
        return try {
            val response = apiService.getPokemonById(pokemonId)

            if (response.isSuccessful) {
                response.body()?.let { pokemonData ->
                    val holidayImage = HolidayImage(
                        id = "${pokemonData.id}_${date}",
                        url = pokemonData.sprites.front_default,
                        title = "Покемон дня: ${pokemonData.name.replaceFirstChar { it.titlecase() }}",
                        description = "Ваш покемон на ${java.time.LocalDate.ofEpochDay(date)}",
                        category = "pokemon",
                        cachedDate = date  // Используем поле для хранения даты
                    )

                    holidayImageDao.insert(holidayImage)
                    holidayImage
                } ?: throw Exception("Данные покемона не получены")
            } else {
                throw Exception("Ошибка сети: ${response.code()}")
            }
        } catch (e: Exception) {
            // В случае ошибки возвращаем заглушку
            HolidayImage(
                id = "error_${date}",
                url = "",
                title = "Покемон загружается...",
                description = "Попробуйте позже",
                category = "pokemon",
                cachedDate = date
            )
        }
    }


    suspend fun getHolidayImage(forceRefresh: Boolean = false): Result<HolidayImage> {
        return try {
            // Проверяем кэш (логика остается прежней)
            val cachedImage = holidayImageDao.getLatestHolidayImage().first()
            if (cachedImage != null && !forceRefresh) {
                return Result.Cached(cachedImage)
            }

            // Генерируем случайный ID покемона (например, от 1 до 151 для первых покемонов)
            val randomPokemonId = (1..151).random()

            // Запрос к PokeAPI для получения покемона[citation:1]
            val response = apiService.getPokemonById(randomPokemonId)

            if (response.isSuccessful) {
                response.body()?.let { pokemonData ->
                    // Создаем нашу модель HolidayImage из данных покемона
                    val holidayImage = HolidayImage(
                        id = pokemonData.id.toString(),
                        url = pokemonData.sprites.front_default,
                        title = "Покемон: ${pokemonData.name.replaceFirstChar { it.titlecase() }}",
                        description = "Случайный покемон из PokeAPI для вашего календаря!",
                        category = "pokemon"
                    )

                    // Сохраняем в кэш и чистим старые записи
                    holidayImageDao.insert(holidayImage)
                    holidayImageDao.deleteOldImages(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30))

                    Result.Success(holidayImage)
                } ?: Result.Error("Данные покемона не получены")
            } else {
                // В случае ошибки сети возвращаем кэшированные данные, если они есть
                cachedImage?.let {
                    Result.Cached(it)
                } ?: Result.Error("Ошибка сети: ${response.code()}")
            }
        } catch (e: Exception) {
            // При исключении возвращаем кэш
            val cachedImage = holidayImageDao.getLatestHolidayImage().first()
            cachedImage?.let {
                Result.Cached(it)
            } ?: Result.Error("Ошибка: ${e.message ?: "Неизвестная ошибка"}")
        }
    }

    fun getCachedHolidayImage(): Flow<HolidayImage?> {
        return holidayImageDao.getLatestHolidayImage()
    }
}