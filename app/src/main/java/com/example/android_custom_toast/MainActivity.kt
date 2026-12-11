package com.example.android_custom_toast

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.android_custom_toast.toast.CustomToastHost
import com.example.android_custom_toast.ui.MainScreen
import com.example.android_custom_toast.ui.theme.CustomToastTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CustomToastTheme {
                Box(Modifier.fillMaxSize()) {
                    MainScreen()
                    CustomToastHost(Modifier.align(Alignment.BottomCenter))
                }
            }
        }
    }
}
