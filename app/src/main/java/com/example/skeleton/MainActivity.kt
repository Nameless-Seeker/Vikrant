package com.example.skeleton

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.skeleton.Model.Repository.NetworkRepository
import com.example.skeleton.Model.Repository.RoomRepository
import com.example.skeleton.Model.Room.DAO
import com.example.skeleton.Model.Room.NoteDatabase
import com.example.skeleton.ViewModel.MyViewModel
import com.example.skeleton.ui.theme.SkeletonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        //Factory viewmodel
        val database = NoteDatabase.getDatabase(this)

        //Initiating repositories
        val roomRepo = RoomRepository(database.dao())
        val networkRepo = NetworkRepository()

        val viewModel: MyViewModel by viewModels {
            ViewModelCopyFactory(
                database.dao(),
                roomRepo,
                networkRepo
            )
        }

        setContent {
            SkeletonTheme {
                Greeting(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun Greeting(viewModel: MyViewModel) {
    Scaffold() {

    }
}

//Factory
class ViewModelCopyFactory(
    private val dao: DAO,
    private val roomRepo: RoomRepository,
    private val networkRepo: NetworkRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MyViewModel(roomRepo, networkRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

