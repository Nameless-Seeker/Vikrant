package com.example.skeleton.Model.Retrofit.TokenHandlers

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenStore: TokenStore)         //` ← Using the TokenStore interface
: Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {    //`Brings the request on board and returns the response for going to the server
            val accessToken = tokenStore.getAccessToken()   //`←Fetching the access token
        val requestBuilder = chain.request().newBuilder()   //`← The original request

        Log.d("ACCESS_TOKEN", accessToken.toString())

        if (!accessToken.isNullOrEmpty()) {
            requestBuilder.header("Authorization", "Bearer $accessToken")   //`← Adding the accessToken as a header
            }

        return chain.proceed(requestBuilder.build())    //`←Returning the same updated request
        }
}