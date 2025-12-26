package com.example.personal_financial_manager.data.network

import retrofit2.http.POST
import retrofit2.http.Query

data class BaiduAuthResp(
    val access_token: String?,
    val expires_in: Int?
)

interface BaiduAuthApi {
    @POST("oauth/2.0/token")
    suspend fun token(
        @Query("grant_type") grantType: String = "client_credentials",
        @Query("client_id") apiKey: String,
        @Query("client_secret") secretKey: String
    ): BaiduAuthResp
}
