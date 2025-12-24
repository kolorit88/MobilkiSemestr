package com.example.tasks.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
class HomeViewModel(
    private val tasksRepository: TasksRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val newYearRepository: NewYearRepository
) : ViewModel() {
    private val _holidayImageState = MutableStateFlow<Result<HolidayImage>?>(null)
    val holidayImageState: StateFlow<Result<HolidayImage>?> = _holidayImageState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _showError = MutableStateFlow<String?>(null)
    val showError: StateFlow<String?> = _showError.asStateFlow()


    private val _selectedDate = MutableStateFlow(LocalDate.now().toEpochDay())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    private val _currentPokemon = MutableStateFlow<HolidayImage?>(null)
    val currentPokemon: StateFlow<HolidayImage?> = _currentPokemon.asStateFlow()

    private val _isDateBlocked = MutableStateFlow(false)
    val isDateBlocked: StateFlow<Boolean> = _isDateBlocked.asStateFlow()

    val sortOrder: StateFlow<SortOrder> = userPreferencesRepository.sortOrder
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SortOrder.DATE_ASC)

    @OptIn(ExperimentalCoroutinesApi::class)
    val tasks: StateFlow<List<Task>> = combine(_selectedDate, sortOrder) { date, sort ->
        Pair(date, sort)
    }.flatMapLatest { (date, sort) ->
        tasksRepository.getTasksForDateStream(date).map { list ->
            when (sort) {
                SortOrder.DATE_ASC -> list.sortedBy { it.time }
                SortOrder.DATE_DESC -> list.sortedByDescending { it.time }
                SortOrder.ALPHABETICAL -> list.sortedBy { it.title }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            loadDataForDate(LocalDate.now().toEpochDay())
        }

        _selectedDate.onEach { date ->
            loadDataForDate(date)
        }.launchIn(viewModelScope)
    }

    private suspend fun loadDataForDate(date: Long) {
        val today = LocalDate.now().toEpochDay()

        _isDateBlocked.value = date > today

        if (date <= today) {
            val (pokemon, task) = newYearRepository.getDailyPokemonAndTask(date)
            _currentPokemon.value = pokemon

            if (task != null) {
                // Триггерим обновление списка задач
                _selectedDate.update { it }
            }
        }

        fun selectDate(date: Long) {
            val today = LocalDate.now().toEpochDay()

            if (date <= today) {
                _selectedDate.value = date
                viewModelScope.launch {
                    userPreferencesRepository.saveLastDate(date)
                }
            }
        }
    }

    fun loadHolidayImage(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _isLoading.value = true
            _holidayImageState.value = Result.Loading
            _showError.value = null

            try {
                val result = newYearRepository.getHolidayImage(forceRefresh)
                _holidayImageState.value = result

                if (result is Result.Error) {
                    _showError.value = result.message
                }
            } catch (e: Exception) {
                _holidayImageState.value = Result.Error("Ошибка: ${e.message}")
                _showError.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _showError.value = null
    }

    fun selectDate(date: Long) {
        _selectedDate.value = date
        viewModelScope.launch {
            userPreferencesRepository.saveLastDate(date)
        }
    }

    fun changeSortOrder(order: SortOrder) {
        viewModelScope.launch {
            userPreferencesRepository.saveSortOrder(order)
        }
    }
}