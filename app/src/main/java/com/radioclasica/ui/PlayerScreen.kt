package com.radioclasica.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.radioclasica.R
import com.radioclasica.ui.theme.RadioclasicaTheme

private val PlayButtonGreen = Color(0xFF2E7D32)
private val StopButtonRed = Color(0xFFC62828)

@Composable
fun PlayerScreen(controller: MediaController?) {
    val isPlaying = if (controller != null) rememberPlaybackState(controller) else false
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = if (isPlaying == true) stringResource(R.string.status_playing) else stringResource(R.string.status_stopped),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Column (
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Button(
                onClick = { controller?.play() },
                enabled = controller != null,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPlaying == true) Color.White else PlayButtonGreen,
                    contentColor = if (isPlaying == true) Color.Black else Color.White
                )
            ) {
                Text(stringResource(R.string.button_play))
            }
            Button(
                onClick = { controller?.pause() },
                enabled = controller != null,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                shape = RoundedCornerShape(0.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPlaying != true) Color.White else StopButtonRed,
                    contentColor = if (isPlaying != true) Color.Black else Color.White
                )
            ) {
                Text(stringResource(R.string.button_stop))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PlayerScreenPreview() {
    RadioclasicaTheme {
        PlayerScreen(controller = null)
    }
}

@Composable
private fun rememberPlaybackState(controller: MediaController): Boolean? {
    var isPlaying by remember { mutableStateOf<Boolean?>(controller.playWhenReady) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, controller) {
        val listener = object : Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                isPlaying = playWhenReady
            }
        }
        controller.addListener(listener)
        isPlaying = controller.playWhenReady
        onDispose { controller.removeListener(listener) }
    }
    return isPlaying
}
