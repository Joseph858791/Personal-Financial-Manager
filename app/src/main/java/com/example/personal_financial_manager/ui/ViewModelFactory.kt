package com.example.personal_financial_manager.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.data.AppDatabase
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.ui.add.TransactionViewModel
import com.example.personal_financial_manager.ui.budget.BudgetViewModel
import com.example.personal_financial_manager.ui.categories.CategoriesViewModel
import com.example.personal_financial_manager.ui.dashboard.DashboardViewModel
import com.example.personal_financial_manager.ui.ocr.OcrViewModel

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = AppDatabase.getInstance(context)
        val repo = AppRepository(db)
        return when {
            modelClass.isAssignableFrom(TransactionViewModel::class.java) ->
                TransactionViewModel(repo) as T
            modelClass.isAssignableFrom(BudgetViewModel::class.java) ->
                BudgetViewModel(repo) as T
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(repo) as T
            modelClass.isAssignableFrom(OcrViewModel::class.java) ->
                OcrViewModel(repo) as T
            modelClass.isAssignableFrom(CategoriesViewModel::class.java) ->
                CategoriesViewModel(repo) as T
            else -> throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}
