package com.example.personal_financial_manager.data

import com.example.personal_financial_manager.data.entity.TransactionEntity
import com.example.personal_financial_manager.data.entity.BudgetEntity
import com.example.personal_financial_manager.data.entity.CategoryEntity

class AppRepository(private val db: AppDatabase) {
    suspend fun insertTransaction(entity: TransactionEntity) = db.transactionDao().insert(entity)
    fun allTransactions() = db.transactionDao().getAll()
    fun monthlyExpense(month: String) = db.transactionDao().getMonthlyExpense(month)
    fun monthlyIncome(month: String) = db.transactionDao().getMonthlyIncome(month)

    suspend fun insertBudget(budget: BudgetEntity) = db.budgetDao().insert(budget)
    fun getBudgetByMonth(month: String) = db.budgetDao().getBudgetByMonth(month)

    suspend fun insertCategory(category: CategoryEntity) = db.categoryDao().insert(category)
    fun getAllCategories() = db.categoryDao().getAllCategories()
}
