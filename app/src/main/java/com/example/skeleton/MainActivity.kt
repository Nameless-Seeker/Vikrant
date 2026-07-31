package com.example.skeleton

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.skeleton.Model.Koin.appModule
import com.example.skeleton.Model.Navigation.UI
import com.example.skeleton.Model.Navigation.recentTripsList
import com.example.skeleton.Model.Repository.DataStoreRepository
import com.example.skeleton.Model.Repository.NetworkRepository
import com.example.skeleton.Model.Repository.RoomRepository
import com.example.skeleton.Model.Repository.TinkCryptoManager
import com.example.skeleton.Model.Retrofit.RetrofitClient
import com.example.skeleton.Model.Room.DAO
import com.example.skeleton.Model.Room.NoteDatabase
import com.example.skeleton.View.HomeScreen
import com.example.skeleton.View.LocationScreen
import com.example.skeleton.View.RootScreen
import com.example.skeleton.View.ViewAllRecentTrips
import com.example.skeleton.ViewModel.MyViewModel
import com.example.skeleton.ui.theme.SkeletonTheme
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.context.GlobalContext.startKoin

class MainActivity : ComponentActivity() {
    val viewModel: MyViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SkeletonTheme {
                Greeting(viewModel = viewModel)
//                LocationScreen(viewModel)
            }
        }
    }
}

@Composable
fun Greeting(viewModel: MyViewModel) {
    val rootBackStack = rememberNavBackStack(UI)

    NavDisplay(
        backStack = rootBackStack,
        onBack = { rootBackStack.removeLastOrNull() }
    ) { key ->
        when (key) {
            UI -> NavEntry(key) {
                RootScreen(viewModel, rootBackStack)
            }

            recentTripsList ->
                NavEntry(key) {
                    ViewAllRecentTrips(viewModel)
                }

            else -> error("Unknown key: $key")
        }
    }
}