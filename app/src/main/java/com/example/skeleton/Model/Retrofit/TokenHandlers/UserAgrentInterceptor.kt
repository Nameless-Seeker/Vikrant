package com.example.skeleton.Model.Retrofit.TokenHandlers

import okhttp3.Interceptor
import okhttp3.Response

class UserAgentInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        val request = chain.request()
            .newBuilder()
            .header(
                "User-Agent",
                "Vikrant/1.0 (srijansarkar1414@email.com)"
            )
            .build()

        return chain.proceed(request)
    }
}