package com.jia.dida

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jia.dida.ui.screen.MetronomeScreen
import com.jia.dida.ui.theme.DidaTheme

/**
 * 滴答步频器主 Activity
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DidaTheme {
                MetronomeScreen()
            }
        }
    }
}