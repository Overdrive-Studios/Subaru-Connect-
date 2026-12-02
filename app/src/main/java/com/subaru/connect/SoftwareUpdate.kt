package com.subaru.connect

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

@Composable
@Suppress("DEPRECATION")
fun SoftwareUpdate() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember {
        context.getSharedPreferences("subaru_settings", Context.MODE_PRIVATE)
    }
    val installed = remember {
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    val installedCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        installed.longVersionCode
    } else {
        installed.versionCode.toLong()
    }

    var server by remember { mutableStateOf(prefs.getString("update_server", "") ?: "") }
    var status by remember { mutableStateOf("Ready to check for updates") }
    var availableVersion by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var apkUrl by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf<Float?>(null) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF00B7FF),
            surface = Color(0xFF101F30),
            background = Color(0xFF07111C),
            onSurface = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF07111C))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Software Update", color = Color.White, fontSize = 26.sp)
            Text("Installed version: ${installed.versionName}", color = Color.White)

            OutlinedTextField(
                value = server,
                onValueChange = {
                    server = it
                    prefs.edit().putString("update_server", it).apply()
                    apkUrl = ""
                    availableVersion = ""
                    notes = ""
                    status = "Ready to check for updates"
                },
                enabled = !busy,
                label = { Text("Update server address") },
                placeholder = { Text("http://192.168.1.100:8080") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = !busy && server.isNotBlank(),
                onClick = {
                    val baseUrl = server.trim().trimEnd('/')
                    busy = true
                    apkUrl = ""
                    availableVersion = ""
                    notes = ""
                    progress = null
                    status = "Checking for updates..."
                    scope.launch {
                        try {
                            val json = withContext(Dispatchers.IO) {
                                val url = URL("$baseUrl/version.json")
                                require(url.protocol == "http" || url.protocol == "https") {
                                    "Enter an HTTP or HTTPS address"
                                }
                                val connection = url.openConnection()
                                connection.connectTimeout = 5000
                                connection.readTimeout = 5000
                                JSONObject(connection.getInputStream().bufferedReader().use {
                                    it.readText()
                                })
                            }
                            val versionCode = json.getLong("versionCode")
                            availableVersion = json.getString("versionName")
                            notes = json.optString("notes")
                            if (versionCode > installedCode) {
                                apkUrl = "$baseUrl/update.apk"
                                status = "Update available"
                            } else {
                                status = "Software is up to date"
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            status = "Connection failed: ${e.message}"
                        } finally {
                            busy = false
                        }
                    }
                }
            ) {
                Text("Check for updates")
            }

            Text(status, color = Color(0xFF00B7FF))
            if (availableVersion.isNotEmpty()) {
                Text("Available version: $availableVersion", color = Color.White)
                Text(notes, color = Color(0xFFB0BDCF))
            }

            if (busy) {
                val fraction = progress
                if (fraction == null) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                } else {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (apkUrl.isNotEmpty()) {
                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        progress = null
                        status = "Downloading update..."
                        scope.launch {
                            try {
                                val manager = context.getSystemService(
                                    Context.DOWNLOAD_SERVICE
                                ) as DownloadManager
                                val request = DownloadManager.Request(Uri.parse(apkUrl))
                                    .setTitle("Subaru Connect Update")
                                    .setMimeType("application/vnd.android.package-archive")
                                    .setDestinationInExternalFilesDir(
                                        context,
                                        Environment.DIRECTORY_DOWNLOADS,
                                        "Subaru-${System.currentTimeMillis()}.apk"
                                    )
                                    .setNotificationVisibility(
                                        DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                                    )
                                val id = withContext(Dispatchers.IO) { manager.enqueue(request) }
                                val query = DownloadManager.Query().setFilterById(id)

                                while (true) {
                                    val (downloadStatus, downloaded, total) =
                                        withContext(Dispatchers.IO) {
                                            manager.query(query).use { cursor ->
                                                check(cursor != null && cursor.moveToFirst()) {
                                                    "Download unavailable"
                                                }
                                                Triple(
                                                    cursor.getInt(cursor.getColumnIndexOrThrow(
                                                        DownloadManager.COLUMN_STATUS
                                                    )),
                                                    cursor.getLong(cursor.getColumnIndexOrThrow(
                                                        DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR
                                                    )),
                                                    cursor.getLong(cursor.getColumnIndexOrThrow(
                                                        DownloadManager.COLUMN_TOTAL_SIZE_BYTES
                                                    ))
                                                )
                                            }
                                        }
                                    if (total > 0L) {
                                        progress = (downloaded.toFloat() / total).coerceIn(0f, 1f)
                                    }
                                    if (downloadStatus == DownloadManager.STATUS_FAILED) {
                                        status = "Download failed"
                                        break
                                    }
                                    if (downloadStatus == DownloadManager.STATUS_SUCCESSFUL) {
                                        val uri = manager.getUriForDownloadedFile(id)
                                            ?: error("APK unavailable")
                                        progress = 1f
                                        status = "Update downloaded"
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW)
                                                .setDataAndType(
                                                    uri,
                                                    "application/vnd.android.package-archive"
                                                )
                                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        )
                                        break
                                    }
                                    delay(500)
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                status = "Update error: ${e.message}"
                            } finally {
                                busy = false
                            }
                        }
                    }
                ) {
                    Text("Download & Install Update")
                }
            }
        }
    }
}
