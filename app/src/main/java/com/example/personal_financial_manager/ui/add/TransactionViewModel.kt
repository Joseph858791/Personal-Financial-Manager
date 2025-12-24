package com.example.personal_financial_manager.ui.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.data.entity.TransactionEntity
import kotlinx.coroutines.launch

class TransactionViewModel(private val repo: AppRepository) : ViewModel() {
    fun add(amount: Double, type: String, categoryId: Long?, note: String?, timestamp: Long) {
        viewModelScope.launch {
            repo.insertTransaction(
                TransactionEntity(
                    amount = amount,
                    type = type,
                    categoryId = categoryId,
                    note = note,
                    timestamp = timestamp
                )
            )
        }
    }
}
