package com.example.guiaapirest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.guiaapirest.screens.PostScreen
import com.example.guiaapirest.ui.theme.GuiaApiRestTheme
import com.example.guiaapirest.viewmodel.PostViewModel

class MainActivity : ComponentActivity() {
    // Inyectamos el ViewModel
    private val postViewModel: PostViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permite que la app dibuje debajo de las barras del sistema (edge-to-edge)
        enableEdgeToEdge()

        // Aquí inicia Jetpack Compose
        setContent {
            // Aplicamos el tema Material 3
            GuiaApiRestTheme {
                // Llamamos a la pantalla principal y pasamos el ViewModel
                PostScreen(viewModel = postViewModel)
            }
        }
    }
}
