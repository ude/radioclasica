package com.radioclasica

import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.radioclasica.playback.PlaybackService
import com.radioclasica.ui.PlayerScreen
import com.radioclasica.ui.theme.RadioclasicaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RadioclasicaTheme {
                val context = LocalContext.current
                var controller by remember { mutableStateOf<MediaController?>(null) }
                LaunchedEffect(Unit) {
                    val ctx = context.applicationContext
                    val token = SessionToken(ctx, ComponentName(ctx, PlaybackService::class.java))
                    val c = withContext(Dispatchers.IO) {
                        MediaController.Builder(ctx, token).buildAsync().get()
                    }
                    controller = c
                }
                Surface(modifier = Modifier.fillMaxSize()) {
                    when (val c = controller) {
                        null -> CircularProgressIndicator()
                        else -> PlayerScreen(controller = c)
                    }
                }
            }
        }
    }
}
