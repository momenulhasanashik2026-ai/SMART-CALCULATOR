package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorRepository
import com.example.data.HistoryItem
import com.example.util.ExpressionEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalculatorViewModel(private val repository: CalculatorRepository) : ViewModel() {

    private val evaluator = ExpressionEvaluator()

    private val _expression = MutableStateFlow("")
    val expression: StateFlow<String> = _expression.asStateFlow()

    private val _result = MutableStateFlow("")
    val result: StateFlow<String> = _result.asStateFlow()

    private val _previousExpression = MutableStateFlow("")
    val previousExpression: StateFlow<String> = _previousExpression.asStateFlow()

    val history = repository.allHistory

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    val filteredHistory = kotlinx.coroutines.flow.combine(history, _historySearchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter {
                it.expression.contains(query, ignoreCase = true) ||
                it.result.contains(query, ignoreCase = true)
            }
        }
    }

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun onButtonPress(symbol: String) {
        when (symbol) {
            "C" -> {
                _expression.value = ""
                _result.value = ""
                _previousExpression.value = ""
            }
            "⌫" -> {
                val current = _expression.value
                if (current.isNotEmpty()) {
                    _expression.value = current.dropLast(1)
                    updateLiveResult()
                }
            }
            "=" -> {
                val expr = _expression.value
                if (expr.isNotEmpty()) {
                    try {
                        val computed = evaluator.evaluate(expr)
                        val formatted = evaluator.formatResult(computed)
                        _previousExpression.value = expr
                        _expression.value = formatted
                        _result.value = ""

                        // Save to history database
                        viewModelScope.launch {
                            repository.insertHistory(HistoryItem(expression = expr, result = formatted))
                        }
                    } catch (e: Exception) {
                        _result.value = "Error"
                    }
                }
            }
            else -> {
                val current = _expression.value
                val isOperator = symbol in listOf("+", "-", "×", "÷")
                if (isOperator && current.isNotEmpty() && current.last().toString() in listOf("+", "-", "×", "÷")) {
                    _expression.value = current.dropLast(1) + symbol
                } else {
                    _expression.value += symbol
                }
                updateLiveResult()
            }
        }
    }

    private fun updateLiveResult() {
        val expr = _expression.value
        if (expr.isEmpty()) {
            _result.value = ""
            return
        }
        try {
            var parseExpr = expr
            while (parseExpr.isNotEmpty() && parseExpr.last().toString() in listOf("+", "-", "×", "÷", "(", ".")) {
                parseExpr = parseExpr.dropLast(1)
            }
            
            val openCount = parseExpr.count { it == '(' }
            val closeCount = parseExpr.count { it == ')' }
            if (openCount > closeCount) {
                parseExpr += ")".repeat(openCount - closeCount)
            }

            if (parseExpr.isEmpty()) {
                _result.value = ""
                return
            }

            val computed = evaluator.evaluate(parseExpr)
            _result.value = evaluator.formatResult(computed)
        } catch (e: Exception) {
            _result.value = ""
        }
    }

    fun selectHistoryItem(item: HistoryItem) {
        _expression.value = item.expression
        _result.value = item.result
        _previousExpression.value = ""
    }

    fun deleteHistoryItem(id: Int) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

class CalculatorViewModelFactory(private val repository: CalculatorRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CalculatorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
