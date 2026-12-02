package com.subaru.connect

import android.content.ComponentName
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun MediaDiagnostics() {
    val context = LocalContext.current
    var result by remember {
        mutableStateOf("Ready to scan")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Media Diagnostics",
            style = MaterialTheme.typography.headlineSmall
        )

        Button(onClick = {
            context.startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            )
        }) {
            Text("Enable media access")
        }

        Button(onClick = {
            try {
                val manager = context.getSystemService(
                    MediaSessionManager::class.java
                )

                val component = ComponentName(
                    context,
                    MediaMonitor::class.java
                )

                val sessions = manager.getActiveSessions(component)

                result = if (sessions.isEmpty()) {
                    "No active media sessions found."
                } else {
                    sessions.joinToString("\n\n") { session ->
                        val metadata = session.metadata

                        """
                        Package: ${session.packageName}
                        Title: ${metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)}
                        Artist: ${metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)}
                        Album: ${metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM)}
                        Artwork: ${metadata?.description?.iconBitmap != null || metadata?.description?.iconUri != null}
                        Duration: ${metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)}
                        Position: ${session.playbackState?.position}
                        State: ${session.playbackState?.state}
                        Supported actions: ${session.playbackState?.actions}
                        """.trimIndent()
                    }
                }
            } catch (e: Exception) {
                result = "Access unavailable: ${e.message}"
            }
        }) {
            Text("Scan active media")
        }

        Text(result)
    }
}