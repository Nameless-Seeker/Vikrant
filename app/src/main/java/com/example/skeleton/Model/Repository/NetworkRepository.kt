package com.example.skeleton.Model.Repository

import com.example.skeleton.Model.Retrofit.RetrofitClient

class NetworkRepository(val retrofit: RetrofitClient) {
    fun api(): Flag{
        return Flag.Loading
    }
}

sealed interface Flag{
    object Loading: Flag
}