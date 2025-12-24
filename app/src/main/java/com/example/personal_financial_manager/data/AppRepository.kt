package com.example.personal_financial_manager.data

import com.example.personal_financial_manager.data.entity.TransactionEntity

class AppRepository(private val db: AppDatabase) {
    suspend fun insertTransaction(entity: TransactionEntity) = db.transactionDao().insert(entity)
    fun allTransactions() = db.transactionDao().getAll()
    fun monthlyExpense(month: String) = db.transactionDao().getMonthlyExpense(month)
    fun monthlyIncome(month: String) = db.transactionDao().getMonthlyIncome(month)
}
