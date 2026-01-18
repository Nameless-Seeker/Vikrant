package com.example.skeleton.ViewModel

import androidx.lifecycle.ViewModel
import com.example.skeleton.Model.Repository.NetworkRepository
import com.example.skeleton.Model.Repository.RoomRepository

class MyViewModel(
    val roomRepo: RoomRepository,
    val networkRepo: NetworkRepository
): ViewModel() {

}