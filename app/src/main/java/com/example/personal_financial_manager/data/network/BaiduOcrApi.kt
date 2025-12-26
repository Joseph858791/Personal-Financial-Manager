package com.example.personal_financial_manager.data.network

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Query

data class BaiduOcrWord(val words: String?)
data class BaiduOcrResp(val words_result: List<BaiduOcrWord>?)

interface BaiduOcrApi {
    @FormUrlEncoded
    @POST("rest/2.0/ocr/v1/general_basic")
    suspend fun generalBasic(
        @Query("access_token") accessToken: String,
        @Field("image") imageBase64: String,
        @Field("language_type") languageType: String = "CHN_ENG",
        @Field("detect_direction") detectDirection: String = "true"
    ): BaiduOcrResp
}
