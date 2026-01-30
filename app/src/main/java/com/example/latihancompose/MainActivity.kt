package com.example.latihancompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.latihancompose.pages.HomeScreen
import com.example.latihancompose.pages.LoginScreen
import com.example.latihancompose.pages.RegisterScreen
import com.example.latihancompose.ui.theme.LatihanComposeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LatihanComposeTheme {
                AppNavigation()
            }
        }
    }
}

enum class AllScreen {
    Login,
    Register,
    Home
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf(AllScreen.Login) }

    when (currentScreen) {
        AllScreen.Login ->  {
            LoginScreen(
                toRegister = {currentScreen = AllScreen.Register},
                toHome = {currentScreen = AllScreen.Home }
            )
        }

        AllScreen.Register -> {
            RegisterScreen(toLogin = {currentScreen = AllScreen.Login})
        }

        AllScreen.Home -> {
            HomeScreen()
        }
    }
}

