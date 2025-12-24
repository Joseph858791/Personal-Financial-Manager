package com.example.personal_financial_manager.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.data.entity.TransactionEntity
import com.example.personal_financial_manager.data.model.DailyPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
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
            val transactions = repo.allTransactions().first()
            _exportResult.value = transactions
        }
    }
    
    fun clearExportResult() {
        _exportResult.value = null
    }

    fun getDailyExpenseForMonth(month: String): LiveData<List<DailyPoint>> {
        return repo.dailyExpenseForMonth(month).asLiveData()
    }

    fun getDailyIncomeForMonth(month: String): LiveData<List<DailyPoint>> {
        return repo.dailyIncomeForMonth(month).asLiveData()
    }

    fun getDailyExpenseForWeek(start: Long, end: Long): LiveData<List<DailyPoint>> {
        return repo.dailyExpenseBetween(start, end).asLiveData()
    }

    fun getDailyIncomeForWeek(start: Long, end: Long): LiveData<List<DailyPoint>> {
        return repo.dailyIncomeBetween(start, end).asLiveData()
    }

    fun currentWeekRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_MONTH, 7)
        val end = cal.timeInMillis - 1
        return start to end
    }

    fun getWeeklyIncomeTotal(start: Long, end: Long): LiveData<Double?> {
        return repo.incomeBetweenSum(start, end).asLiveData()
    }

    fun getWeeklyExpenseTotal(start: Long, end: Long): LiveData<Double?> {
        return repo.expenseBetweenSum(start, end).asLiveData()
    }
}
