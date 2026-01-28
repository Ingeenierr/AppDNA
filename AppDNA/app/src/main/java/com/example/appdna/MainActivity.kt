package com.example.appdna

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appdna.ui.screens.MainScreen
import com.example.appdna.ui.theme.AppDNATheme
import com.example.appdna.viewmodel.AppAnalysisViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppDNATheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppDNAApp()
                }
            }
        }
    }
}

@Composable
fun AppDNAApp(viewModel: AppAnalysisViewModel = viewModel()) {
    MainScreen(viewModel = viewModel)
}

@Preview(showBackground = true)
@Composable
fun AppDNAAppPreview() {
    AppDNATheme {
        AppDNAApp()
    }
}