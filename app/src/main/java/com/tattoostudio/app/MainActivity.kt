package com.tattoostudio.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.tattoostudio.app.ui.navigation.TattooStudioNavGraph
import com.tattoostudio.app.ui.theme.TattooStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TattooStudioTheme {
                TattooStudioNavGraph()
            }
        }
    }
}
