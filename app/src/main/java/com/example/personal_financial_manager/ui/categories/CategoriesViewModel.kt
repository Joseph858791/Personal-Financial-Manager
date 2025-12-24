package com.example.personal_financial_manager.ui.categories

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.data.entity.CategoryEntity
import kotlinx.coroutines.launch

class CategoriesViewModel(private val repo: AppRepository) : ViewModel() {
    
    val categories: LiveData<List<CategoryEntity>> = repo.getAllCategories()

    fun addCategory(name: String) {
        viewModelScope.launch {
            repo.insertCategory(CategoryEntity(name = name))
        }
    }
}
