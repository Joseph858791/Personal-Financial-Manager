package com.example.personal_financial_manager.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.personal_financial_manager.data.dao.TransactionDao
import com.example.personal_financial_manager.data.dao.BudgetDao
import com.example.personal_financial_manager.data.dao.CategoryDao
import com.example.personal_financial_manager.data.entity.BudgetEntity
import com.example.personal_financial_manager.data.entity.CategoryEntity
import com.example.personal_financial_manager.data.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class, CategoryEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pfm.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
