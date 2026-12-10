package com.example.tallybook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.tallybook.ui.screen.auth.AuthNavigation
import com.example.tallybook.ui.theme.TallyBookTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TallyBookTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AuthNavigation()
                }
            }
        }
    }
}
