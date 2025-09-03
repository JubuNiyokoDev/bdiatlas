package com.example.bdiatlas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.bdiatlas.ui.navigation.AppNav
import com.example.bdiatlas.ui.theme.BdiAtlasTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var dark by rememberSaveable { mutableStateOf(false) }
            BdiAtlasTheme(darkTheme = dark) {
                AppNav(
                    isDark = dark,
                    onToggleTheme = { dark = !dark }
                )
            }
        }
    }
}
