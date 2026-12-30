package com.example.pw_05_19

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.pw_05_19.screens.EnergyScreen
import com.example.pw_05_19.ui.theme.PW_05_19Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PW_05_19Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EnergyScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
