package com.example.personal_financial_manager.data.service

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import com.example.personal_financial_manager.BuildConfig
import com.example.personal_financial_manager.data.network.BaiduAuthApi
import com.example.personal_financial_manager.data.network.BaiduOcrApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.ByteArrayOutputStream
import java.io.InputStream

class OcrService {
    data class OcrResult(
        val amount: Double?,
        val date: String?,
        val merchant: String?
    )

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }
    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://aip.baidubce.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()
    private val authApi = retrofit.create(BaiduAuthApi::class.java)
    private val ocrApi = retrofit.create(BaiduOcrApi::class.java)

    @Volatile
    private var accessToken: String? = null
    @Volatile
    private var tokenExpireAt: Long = 0

    private suspend fun ensureToken(): String {
        val now = System.currentTimeMillis()
        val current = accessToken
        if (current != null && now < tokenExpireAt) return current
        val resp = authApi.token(apiKey = BuildConfig.BAIDU_OCR_API_KEY, secretKey = BuildConfig.BAIDU_OCR_SECRET_KEY)
        val token = resp.access_token ?: ""
        val expiresSec = resp.expires_in ?: 0
        accessToken = token
        tokenExpireAt = now + expiresSec * 1000L - 60_000L
        return token
    }

    private suspend fun uriToBase64(contentResolver: ContentResolver, uri: String): String {
        return withContext(Dispatchers.IO) {
            val input: InputStream? = contentResolver.openInputStream(Uri.parse(uri))
            val buffer = ByteArrayOutputStream()
            val data = ByteArray(4096)
            if (input != null) {
                var n: Int
                while (true) {
                    n = input.read(data)
                    if (n <= 0) break
                    buffer.write(data, 0, n)
                }
                input.close()
            }
            val bytes = buffer.toByteArray()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        }
    }

    suspend fun analyzeImage(contentResolver: ContentResolver, imageUri: String): OcrResult {
        val token = ensureToken()
        val base64 = uriToBase64(contentResolver, imageUri)
        val resp = ocrApi.generalBasic(token, base64)
        val lines = resp.words_result?.mapNotNull { it.words } ?: emptyList()
        val merchant = lines.firstOrNull()
        val amount = lines.mapNotNull {
            val m = Regex("([\\d]+[\\.]?[\\d]{0,2})").find(it)
            m?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        }.maxOrNull()
        val date = lines.mapNotNull {
            val m = Regex("(\\d{4}[\\-/]\\d{1,2}[\\-/]\\d{1,2})").find(it)
            m?.groupValues?.getOrNull(1)
        }.firstOrNull()
        return OcrResult(amount = amount, date = date, merchant = merchant)
    }
}
