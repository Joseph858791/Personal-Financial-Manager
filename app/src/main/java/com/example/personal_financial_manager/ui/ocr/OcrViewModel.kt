package com.example.personal_financial_manager.ui.ocr

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.personal_financial_manager.data.AppRepository
import com.example.personal_financial_manager.data.entity.TransactionEntity
import com.example.personal_financial_manager.data.service.OcrService
import kotlinx.coroutines.launch

class OcrViewModel(private val repo: AppRepository) : ViewModel() {
    
    private val ocrService = OcrService()

    private val _ocrResult = MutableLiveData<OcrService.OcrResult?>()
    val ocrResult: LiveData<OcrService.OcrResult?> = _ocrResult

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    fun scanImage(uri: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = ocrService.analyzeImage(uri)
                _ocrResult.value = result
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveTransaction(amount: Double, type: String, note: String) {
        viewModelScope.launch {
            repo.insertTransaction(
                TransactionEntity(
                    amount = amount,
                    type = type,
                    categoryId = null, // Default or prompt user
                    note = note,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
