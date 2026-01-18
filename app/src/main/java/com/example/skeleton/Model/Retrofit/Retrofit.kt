package com.example.skeleton.Model.Retrofit

import android.util.Log
import com.example.skeleton.Model.Retrofit.TokenHandlers.AuthInterceptor
import com.example.skeleton.Model.Retrofit.TokenHandlers.RefreshRetrofit
import com.example.skeleton.Model.Retrofit.TokenHandlers.TokenAuthenticator
import com.example.skeleton.Model.Retrofit.TokenHandlers.TokenStoreClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object Retrofit {
    //HTTPLoggingInterceptor
    val loggingInterceptor = HttpLoggingInterceptor { mess ->
        Log.d("HTTP", mess)
    }
        .apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    val tokens = TokenStoreClass()
    val mainOkHttpClient = OkHttpClient.Builder()
//        .addInterceptor(AuthInterceptor(tokens))
//        .authenticator(
//            TokenAuthenticator(tokens, RefreshRetrofit.authApi)
//        )
        .addInterceptor(loggingInterceptor)             //` ← The LoggingInterceptor
        .build()


    private const val BASE_URL = "https://official-joke-api.appspot.com/"

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(mainOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: APIs by lazy {
        retrofit.create(APIs::class.java)
    }
}
