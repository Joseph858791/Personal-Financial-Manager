package com.example.personal_financial_manager.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.personal_financial_manager.data.entity.TransactionEntity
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
}
