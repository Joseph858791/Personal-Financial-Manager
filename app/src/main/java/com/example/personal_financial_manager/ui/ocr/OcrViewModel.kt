package com.example.personal_financial_manager.ui.ocr

import android.content.Context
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

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun scanImage(context: Context, uri: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = ocrService.analyzeImage(context.contentResolver, uri)
                _ocrResult.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "OCR error"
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
                    categoryId = null,
                    note = note,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
