package com.cuentasclaras.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.cuentasclaras.app.ui.theme.CuentasClarasTheme
import com.cuentasclaras.app.ui.theme.MuestraColores

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CuentasClarasTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MuestraColores(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}