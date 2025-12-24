package com.example.tasks.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class SortOrder {
    DATE_ASC, DATE_DESC, ALPHABETICAL
}

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    private val LAST_DATE = longPreferencesKey("last_date")
    private val SORT_ORDER = stringPreferencesKey("sort_order")

    val lastDate: Flow<Long?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { preferences -> preferences[LAST_DATE] }

    val sortOrder: Flow<SortOrder> = dataStore.data
        .map { preferences ->
            val orderName = preferences[SORT_ORDER] ?: SortOrder.DATE_ASC.name
            SortOrder.valueOf(orderName)
        }

    suspend fun saveLastDate(date: Long) {
        dataStore.edit { preferences -> preferences[LAST_DATE] = date }
    }

    suspend fun saveSortOrder(order: SortOrder) {
        dataStore.edit { preferences -> preferences[SORT_ORDER] = order.name }
    }
}
