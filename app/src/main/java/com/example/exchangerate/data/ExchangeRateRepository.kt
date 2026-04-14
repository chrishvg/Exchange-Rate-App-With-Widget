package com.example.exchangerate.data

import android.content.Context
import com.example.exchangerate.security.Secrets
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File

class ExchangeRateRepository(private val context: Context) {
    private val api: ExchangeRateApi by lazy {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
            
        val cacheSize = (5 * 1024 * 1024).toLong() // 5 MB
        val cache = Cache(File(context.cacheDir, "http_cache"), cacheSize)
        
        val okHttpClient = OkHttpClient.Builder()
            .cache(cache)
            .build()
            
        Retrofit.Builder()
            .baseUrl("https://v6.exchangerate-api.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ExchangeRateApi::class.java)
    }
    
    suspend fun getRate(base: String, target: String): Result<ExchangeRateResponse> {
        return try {
            val apiKey = Secrets.getApiKey(context) ?: throw Exception("API Key missing")
            val response = api.getPairRate(apiKey, base, target)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
