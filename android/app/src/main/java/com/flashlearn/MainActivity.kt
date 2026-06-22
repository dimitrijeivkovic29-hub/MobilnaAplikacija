package com.flashlearn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.flashlearn.ui.navigation.FlashLearnNavGraph
import com.flashlearn.ui.theme.FlashLearnTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as FlashLearnApplication).container

        setContent {
            FlashLearnTheme {
                FlashLearnNavGraph(container = container)
            }
        }
    }
}
