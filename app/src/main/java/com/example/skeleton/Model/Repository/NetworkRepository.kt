package com.example.skeleton.Model.Repository

class NetworkRepository {
    fun api(): Flag{
        return Flag.Loading
    }
}

sealed interface Flag{
    object Loading: Flag
}