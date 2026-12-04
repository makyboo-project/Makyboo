package com.projekt.makyboo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.projekt.makyboo.navigation.AppNavigation
import com.projekt.makyboo.ui.theme.MakybooTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MakybooTheme {
                AppNavigation()
            }
        }

    }

}
