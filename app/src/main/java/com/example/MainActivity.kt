package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainControlCenterScreen
import com.example.ui.MainViewModel
import com.example.ui.SplashScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val isDarkTheme by mainViewModel.isDarkTheme.collectAsState()
            val isSplashActive by mainViewModel.isSplashScreenActive.collectAsState()

            MyApplicationTheme(darkTheme = isDarkTheme) {
                AnimatedContent(
                    targetState = isSplashActive,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "AppScreenTransition",
                    modifier = Modifier.fillMaxSize()
                ) { isSplash ->
                    if (isSplash) {
                        SplashScreen(
                            onDismiss = { mainViewModel.dismissSplashScreen() }
                        )
                    } else {
                        MainControlCenterScreen(
                            viewModel = mainViewModel
                        )
                    }
                }
            }
        }
    }
}
