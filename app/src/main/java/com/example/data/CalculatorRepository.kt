package com.example.data

import kotlinx.coroutines.flow.Flow

class CalculatorRepository(private val historyDao: HistoryDao) {
    val allHistory: Flow<List<HistoryItem>> = historyDao.getAllHistory()

    suspend fun insertHistory(item: HistoryItem) {
        historyDao.insertHistory(item)
    }

    suspend fun deleteHistoryItem(id: Int) {
        historyDao.deleteHistoryItem(id)
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }
}
