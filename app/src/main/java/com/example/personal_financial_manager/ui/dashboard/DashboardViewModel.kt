package com.example.personal_financial_manager.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.data.entity.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardViewModel(private val repo: AppRepository) : ViewModel() {

    private val _currentMonth = MutableLiveData<String>()
    val currentMonth: LiveData<String> = _currentMonth

    private val _exportResult = MutableLiveData<List<TransactionEntity>?>()
    val exportResult: LiveData<List<TransactionEntity>?> = _exportResult

    init {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        _currentMonth.value = sdf.format(Date())
    }

    fun getMonthlyIncome(month: String): LiveData<Double?> {
        return repo.monthlyIncome(month).asLiveData()
    }

    fun getMonthlyExpense(month: String): LiveData<Double?> {
        return repo.monthlyExpense(month).asLiveData()
    }
    
    fun requestExportData() {
        viewModelScope.launch {
            // Get all transactions (snapshot)
            val transactions = repo.allTransactions().first()
            _exportResult.value = transactions
        }
    }
    
    fun clearExportResult() {
        _exportResult.value = null
    }
}
