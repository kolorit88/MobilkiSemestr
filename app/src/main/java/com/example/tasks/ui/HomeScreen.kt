package com.example.tasks.ui

import android.app.DatePickerDialog
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tasks.data.*
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// HomeScreen.kt (частичные изменения)
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    navigateToTaskEntry: () -> Unit,
    navigateToTaskDetail: (Int) -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val currentPokemon by viewModel.currentPokemon.collectAsState()
    val isDateBlocked by viewModel.isDateBlocked.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "🎄 Покемон-Адвент-Календарь 🎄",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                // Показываем покемона дня (сверху, но компактнее)
                currentPokemon?.let { pokemon ->
                    CompactPokemonOfTheDay(pokemon = pokemon, isDateBlocked = isDateBlocked)
                }

                // ПУСТОЕ ПРОСТРАНСТВО - ОПУСКАЕМ КОНТЕНТ ВНИЗ
                Spacer(modifier = Modifier.height(40.dp))

                // ОГРОМНЫЙ СКРОЛЛ ДАТ
                MegaDateScroller(
                    selectedDate = selectedDate,
                    onDateSelected = { date ->
                        if (date <= LocalDate.now().toEpochDay()) {
                            viewModel.selectDate(date)
                        }
                    }
                )

                // ДОПОЛНИТЕЛЬНОЕ ПРОСТРАНСТВО МЕЖДУ СКРОЛЛОМ И ЗАДАЧАМИ
                Spacer(modifier = Modifier.height(60.dp))

                // ЗАДАЧИ (ПРЕДСКАЗАНИЯ) - ТЕПЕРЬ ОЧЕНЬ НИЗКО
                if (tasks.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        // Заголовок для задач
                        Text(
                            text = "ПРЕДСКАЗАНИЕ ДНЯ",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Карточка с предсказанием
                        DailyPredictionCard(tasks = tasks, onTaskClick = { taskId ->
                            navigateToTaskDetail(taskId)
                        })
                    }
                } else if (!isDateBlocked) {
                    // Если нет задач, но дата не заблокирована
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.HourglassEmpty,
                            contentDescription = "Ожидание",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Предсказание появится сегодня!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // ДОПОЛНИТЕЛЬНОЕ ПРОСТРАНСТВО ВНИЗУ ДЛЯ ПРОКРУТКИ
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

// КАРТОЧКА ПОКЕМОНА
@Composable
fun CompactPokemonOfTheDay(pokemon: HolidayImage, isDateBlocked: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Изображение покемона (маленькое)
            if (pokemon.url.isNotEmpty()) {
                AsyncImage(
                    model = pokemon.url,
                    contentDescription = pokemon.title,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Информация о покемоне
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = pokemon.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Индикатор блокировки
            if (isDateBlocked) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Заблокировано",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// СКРОЛЛ ДАТ
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MegaDateScroller(selectedDate: Long, onDateSelected: (Long) -> Unit) {
    val today = LocalDate.now().toEpochDay()
    val currentDate = LocalDate.ofEpochDay(selectedDate)

    // Генерируем даты для текущего месяца + соседние
    val dates = remember(currentDate) {
        val startOfMonth = currentDate.withDayOfMonth(1)
        val daysInMonth = currentDate.lengthOfMonth()
        (0 until daysInMonth).map { startOfMonth.plusDays(it.toLong()) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.1f)
                    )
                )
            )
    ) {
        // Заголовок месяца
        Text(
            text = currentDate.month.getDisplayName(
                java.time.format.TextStyle.FULL,
                java.util.Locale.getDefault()
            ).uppercase(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
                .background(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 20.dp, vertical = 8.dp)
        )

        LazyRow(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 60.dp), // Отступ от заголовка
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
        ) {
            items(dates) { date ->
                val isSelected = date.toEpochDay() == selectedDate
                val isToday = date == LocalDate.now()
                val isFuture = date.toEpochDay() > today
                val isPast = date.toEpochDay() < today

                MegaDateCard(
                    date = date,
                    isSelected = isSelected,
                    isToday = isToday,
                    isFuture = isFuture,
                    isPast = isPast,
                    onClick = {
                        if (date.toEpochDay() <= today) {
                            onDateSelected(date.toEpochDay())
                        }
                    }
                )
            }
        }
    }
}

// КАРТОЧКА ДАТЫ
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MegaDateCard(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isFuture: Boolean,
    isPast: Boolean,
    onClick: () -> Unit
) {
    val dayOfMonth = date.dayOfMonth
    val dayOfWeek = date.dayOfWeek.getDisplayName(
        java.time.format.TextStyle.SHORT_STANDALONE,
        java.util.Locale.getDefault()
    )

    val holidayEmoji = when {
        date.monthValue == 12 && dayOfMonth in 20..31 -> when (dayOfMonth) {
            20, 21 -> "🎁"
            22, 23 -> "⛄"
            24 -> "🎄"
            25 -> "🎅"
            26, 27 -> "🌟"
            28, 29 -> "✨"
            30 -> "🕯️"
            31 -> "🎆"
            else -> "❄️"
        }
        else -> ""
    }

    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer
        isFuture -> MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
        else -> MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .width(130.dp)
            .height(230.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = when {
                isSelected -> 16.dp
                isToday -> 8.dp
                isFuture -> 0.dp
                else -> 4.dp
            }
        ),
        onClick = onClick,
        enabled = !isFuture
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isFuture) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Заблокировано",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Center)
                )
            }

            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // День недели
                Text(
                    text = dayOfWeek,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        isFuture -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        else -> MaterialTheme.colorScheme.primary
                    }
                )

                // Эмодзи
                if (holidayEmoji.isNotEmpty()) {
                    Text(
                        text = holidayEmoji,
                        fontSize = 32.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // ЧИСЛО - ОЧЕНЬ БОЛЬШОЕ
                Text(
                    text = dayOfMonth.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = when {
                            isSelected -> FontWeight.ExtraBold
                            isToday -> FontWeight.Bold
                            else -> FontWeight.SemiBold
                        },
                        fontSize = when {
                            isSelected -> 56.sp
                            dayOfMonth > 9 -> 48.sp
                            else -> 64.sp
                        }
                    ),
                    color = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        isFuture -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )

                // Индикатор состояния
                when {
                    isToday -> {
                        Text(
                            text = "СЕГОДНЯ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    isPast && !isSelected -> {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Пройдено",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DailyPredictionCard(tasks: List<Task>, onTaskClick: (Int) -> Unit) {
    val task = tasks.firstOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            // Декоративный элемент сверху
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = "Предсказание",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(28.dp)
                )

                Text(
                    text = "ДЕНЬ ${LocalDate.now().dayOfMonth}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Текст предсказания
            task?.let {
                Text(
                    text = it.description,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 18.sp,
                        lineHeight = 28.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Подпись
                Text(
                    text = "— Ваше предсказание на сегодня —",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}


