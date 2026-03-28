package com.example.skeleton.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.skeleton.Model.Repository.DataStoreRepository
import com.example.skeleton.Model.Repository.NetworkRepository
import com.example.skeleton.Model.Repository.RoomRepository

class MyViewModel(
    val roomRepo: RoomRepository,
    val networkRepo: NetworkRepository,
    val dataStoreRepo: DataStoreRepository
): ViewModel() {
    var text by mutableStateOf("")

    fun updateText(text: String){
        this.text = text
    }
}