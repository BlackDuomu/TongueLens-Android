package com.example.tonguediagnosisfrontend.net

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitProvider {
    @Volatile private var retrofit: Retrofit? = null

    fun get(context: Context): Retrofit {
        val existing = retrofit
        if (existing != null) return existing
        synchronized(this) {
            val again = retrofit
            if (again != null) return again
            val tokenPrefs = TokenPrefs(context.applicationContext)
            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor { tokenPrefs.getToken() })
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
                .build()
            val rf = Retrofit.Builder()
                .baseUrl(Apis.BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            retrofit = rf
            return rf
        }
    }
}

