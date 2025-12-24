package com.example.personal_financial_manager.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.data.AppDatabase
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.ui.add.TransactionViewModel

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = AppDatabase.getInstance(context)
        val repo = AppRepository(db)
        return when {
            modelClass.isAssignableFrom(TransactionViewModel::class.java) ->
                TransactionViewModel(repo) as T
            else -> throw IllegalArgumentException("Unknown ViewModel")
        }
    }
}
