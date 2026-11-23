package com.example.burgermini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { App() } }
    }
}

@Composable
fun App() {
    val context = LocalContext.current
    val state = remember { AppState(Store(context.applicationContext)) }
    val scope = rememberCoroutineScope()
    var onOrderScreen by rememberSaveable { mutableStateOf(false) }
    var pending by rememberSaveable { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val target = pending
        pending = null
        if (uri != null && target != null) {
            scope.launch {
                val name = withContext(Dispatchers.IO) { state.store.importImage(context.contentResolver, uri) }
                if (name != null) state.applyImage(target, name)
            }
        }
    }
    val pick: (String) -> Unit = { target ->
        pending = target
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    if (onOrderScreen) {
        BackHandler { onOrderScreen = false }
        TrackingScreen(state, onBack = { onOrderScreen = false }, onPick = pick)
    } else {
        HomeScreen(state, onOpenOrder = { onOrderScreen = true }, onPick = pick)
    }
}
