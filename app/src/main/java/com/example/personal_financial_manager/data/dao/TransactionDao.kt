package com.example.personal_financial_manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.personal_financial_manager.data.entity.TransactionEntity
import com.example.personal_financial_manager.data.model.DailyPoint
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAll(): Flow<List<TransactionEntity>>

    @Query("SELECT SUM(CASE WHEN type='expense' THEN amount ELSE 0 END) FROM transactions WHERE strftime('%Y-%m', timestamp/1000, 'unixepoch') = :month")
    fun getMonthlyExpense(month: String): Flow<Double?>

    @Query("SELECT SUM(CASE WHEN type='income' THEN amount ELSE 0 END) FROM transactions WHERE strftime('%Y-%m', timestamp/1000, 'unixepoch') = :month")
    fun getMonthlyIncome(month: String): Flow<Double?>

    @Query("SELECT strftime('%Y-%m-%d', timestamp/1000, 'unixepoch') AS day, SUM(amount) AS total FROM transactions WHERE type='expense' AND strftime('%Y-%m', timestamp/1000, 'unixepoch') = :month GROUP BY day ORDER BY day")
    fun getDailyExpenseForMonth(month: String): Flow<List<DailyPoint>>

    @Query("SELECT strftime('%Y-%m-%d', timestamp/1000, 'unixepoch') AS day, SUM(amount) AS total FROM transactions WHERE type='income' AND strftime('%Y-%m', timestamp/1000, 'unixepoch') = :month GROUP BY day ORDER BY day")
    fun getDailyIncomeForMonth(month: String): Flow<List<DailyPoint>>

    @Query("SELECT strftime('%Y-%m-%d', timestamp/1000, 'unixepoch') AS day, SUM(amount) AS total FROM transactions WHERE type='expense' AND timestamp BETWEEN :start AND :end GROUP BY day ORDER BY day")
    fun getDailyExpenseBetween(start: Long, end: Long): Flow<List<DailyPoint>>

    @Query("SELECT strftime('%Y-%m-%d', timestamp/1000, 'unixepoch') AS day, SUM(amount) AS total FROM transactions WHERE type='income' AND timestamp BETWEEN :start AND :end GROUP BY day ORDER BY day")
    fun getDailyIncomeBetween(start: Long, end: Long): Flow<List<DailyPoint>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type='expense' AND timestamp BETWEEN :start AND :end")
    fun getExpenseBetweenSum(start: Long, end: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type='income' AND timestamp BETWEEN :start AND :end")
    fun getIncomeBetweenSum(start: Long, end: Long): Flow<Double?>
}
