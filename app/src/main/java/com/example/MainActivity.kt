package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.data.local.AppDatabase
import com.example.data.repository.PublicTransitRepository
import com.example.ui.screens.AppNavigationWrapper
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.TransitViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getInstance(applicationContext)
    val repository = PublicTransitRepository(database)
    val viewModel = TransitViewModel(repository)

    setContent {
      MyApplicationTheme {
        AppNavigationWrapper(viewModel)
      }
    }
  }
}

