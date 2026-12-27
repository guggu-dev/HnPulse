package com.aquila.hnpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aquila.hnpulse.ui.DetailScreen
import com.aquila.hnpulse.ui.HomeScreen
import com.aquila.hnpulse.ui.HomeViewModel
import com.aquila.hnpulse.ui.HnTheme

class MainActivity : ComponentActivity() {
    private val vm: HomeViewModel by viewModels {
        val c = (application as HnApp).container
        viewModelFactory { initializer { HomeViewModel(c.repo, c.bookmarks) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { HnTheme { AppNav(vm) } }
    }
}

@Composable
private fun AppNav(vm: HomeViewModel) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "home") {
        composable("home") { HomeScreen(vm, onOpen = { nav.navigate("detail/$it") }) }
        composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { e ->
            DetailScreen(vm, e.arguments?.getInt("id") ?: -1, onBack = { nav.popBackStack() })
        }
    }
}
