package com.example.personal_financial_manager.ui.budget

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.asLiveData
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.data.entity.BudgetEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BudgetViewModel(private val repo: AppRepository) : ViewModel() {

    private val _currentMonth = MutableLiveData<String>()
    val currentMonth: LiveData<String> = _currentMonth

    init {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        _currentMonth.value = sdf.format(Date())
    }

    fun getBudget(month: String): LiveData<BudgetEntity?> {
        return repo.getBudgetByMonth(month)
    }

    fun getMonthlyExpense(month: String): LiveData<Double?> {
        return repo.monthlyExpense(month).asLiveData()
    }

    fun saveBudget(amount: Double) {
        val month = _currentMonth.value ?: return
        viewModelScope.launch {
            // Check if budget exists, if so update, else insert.
            // Since we used OnConflictStrategy.REPLACE in Dao, insert handles both.
            // However, we need to handle the ID if it's an update vs insert, or just rely on month if we enforce uniqueness there.
            // The Entity has id as PrimaryKey. If we just insert new object with id=0, it will create new row.
            // We should first fetch the existing budget to get its ID if we want to update it,
            // OR we can make (month) a unique index in the Entity to use REPLACE correctly.
            // For now, let's just insert/update.
            // A better way for REPLACE to work is if the conflict is on a unique index.
            // Let's assume the user logic handles "finding existing one then updating".
            // But wait, getBudgetByMonth returns LiveData. We can't synchronously get it here easily without observing.
            // So we'll trust the user UI to provide the ID or we'll do a check in a coroutine.
            // Actually, simpler approach: The UI observes the budget. When saving, if the observed budget is not null,
            // we use its ID. If null, we use 0.
            
            // For simplicity in this step, let's assume we pass the id from the fragment or handle it there.
            // Or better, let's add a `getBudgetSync` in Dao/Repo if needed, but we don't have it.
            // Let's modify the signature of saveBudget to accept an optional ID or existing entity.
        }
    }
    
    fun saveBudget(id: Long = 0, amount: Double) {
        val month = _currentMonth.value ?: return
        viewModelScope.launch {
            repo.insertBudget(BudgetEntity(id = id, month = month, amount = amount))
        }
    }
}
