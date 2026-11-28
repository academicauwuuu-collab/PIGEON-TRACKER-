package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.IPigeonAppRoot
import com.example.ui.IPigeonViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as IPigeonApp).container
        setContent {
            val viewModel: IPigeonViewModel = viewModel(
                factory = IPigeonViewModel.Factory(
                    repository = container.loftRepository,
                    prefsRepository = container.preferencesRepository
                )
            )
            IPigeonAppRoot(viewModel = viewModel)
        }
    }
}
