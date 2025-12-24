package com.example.personal_financial_manager.data.service

import kotlinx.coroutines.delay

class OcrService {
    data class OcrResult(
        val amount: Double,
        val date: String,
        val merchant: String
    )

    suspend fun analyzeImage(imageUri: String): OcrResult {
        // Mock delay to simulate network/processing
        delay(2000)
        
        // Return dummy data
        return OcrResult(
            amount = 45.50,
            date = "2023-12-24",
            merchant = "Starbucks"
        )
    }
}
