package com.example.personal_financial_manager.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.personal_financial_manager.data.entity.BudgetEntity

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity)

    @Update
    suspend fun update(budget: BudgetEntity)

    @Query("SELECT * FROM budgets WHERE month = :month LIMIT 1")
    fun getBudgetByMonth(month: String): LiveData<BudgetEntity?>

    @Query("SELECT * FROM budgets")
    fun getAllBudgets(): LiveData<List<BudgetEntity>>
}
