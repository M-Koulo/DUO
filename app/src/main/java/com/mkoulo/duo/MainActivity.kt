package com.mkoulo.duo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay

val Orange = Color(0xFFD95F00)
val Vert = Color(0xFF0B8A45)

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()
    override fun onCreate(b: Bundle?) {
        super.onCreate(b); enableEdgeToEdge()
        setContent {
            val sombre by vm.sombre.collectAsState()
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !sombre; isAppearanceLightNavigationBars = !sombre
                }
            }
            val c = if (sombre) darkColorScheme(primary = Orange, onPrimary = Color.White, secondary = Vert)
                else lightColorScheme(primary = Orange, secondary = Vert, background = Color.White, surface = Color.White)
            MaterialTheme(colorScheme = c) {
                var splash by rememberSaveable { mutableStateOf(true) }
                LaunchedEffect(Unit) { delay(1500); splash = false }
                Surface { if (splash) Splash() else App(vm) }
            }
        }
    }
}
