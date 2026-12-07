package com.example.wim_100

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.wim_100.pantallas.AppNavigation
import com.example.wim_100.ui.theme.WIM100Theme
import com.example.wim_100.datos.Almacen
import com.example.wim_100.red.Sesion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Almacen.iniciar(this)
        Sesion.iniciar(this)
        enableEdgeToEdge()
        setContent {
            WIM100Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavigation()
                }
            }
        }
    }
}