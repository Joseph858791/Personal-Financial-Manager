package com.example.personal_financial_manager.data

import com.example.personal_financial_manager.data.entity.TransactionEntity
import com.example.personal_financial_manager.data.entity.BudgetEntity
import com.example.personal_financial_manager.data.entity.CategoryEntity
import com.example.personal_financial_manager.data.model.DailyPoint

class AppRepository(private val db: AppDatabase) {
    suspend fun insertTransaction(entity: TransactionEntity) = db.transactionDao().insert(entity)
    fun allTransactions() = db.transactionDao().getAll()
    fun monthlyExpense(month: String) = db.transactionDao().getMonthlyExpense(month)
    fun monthlyIncome(month: String) = db.transactionDao().getMonthlyIncome(month)
    fun dailyExpenseForMonth(month: String) = db.transactionDao().getDailyExpenseForMonth(month)
    fun dailyIncomeForMonth(month: String) = db.transactionDao().getDailyIncomeForMonth(month)
    fun dailyExpenseBetween(start: Long, end: Long) = db.transactionDao().getDailyExpenseBetween(start, end)
    fun dailyIncomeBetween(start: Long, end: Long) = db.transactionDao().getDailyIncomeBetween(start, end)
    fun expenseBetweenSum(start: Long, end: Long) = db.transactionDao().getExpenseBetweenSum(start, end)
    fun incomeBetweenSum(start: Long, end: Long) = db.transactionDao().getIncomeBetweenSum(start, end)

    suspend fun insertBudget(budget: BudgetEntity) = db.budgetDao().insert(budget)
    fun getBudgetByMonth(month: String) = db.budgetDao().getBudgetByMonth(month)

    suspend fun insertCategory(category: CategoryEntity) = db.categoryDao().insert(category)
    fun getAllCategories() = db.categoryDao().getAllCategories()
}
