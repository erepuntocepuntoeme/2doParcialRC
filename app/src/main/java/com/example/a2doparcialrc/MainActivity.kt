package com.example.a2doparcialrc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.a2doparcialrc.ui.theme.MercadoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MercadoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingInterno ->
                    Box(
                        modifier = Modifier.fillMaxSize().padding(paddingInterno),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Mercado UPB: estructura base lista")
                    }
                }
            }
        }
    }
}
