package com.subaru.connect

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val background = Color(0xFF10151C)
    private val panel = Color(0xFF1B2430)
    private val accent = Color(0xFF76A9E3)
    private val secondary = Color(0xFF9CAABC)

    data class InstalledApp(
        val name: String,
        val intent: Intent
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowInsetsControllerCompat(
            window, window.decorView
        ).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat
                    .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = accent,
                    background = background,
                    surface = panel
                )
            ) {
                StartupScreen()
            }
        }
    }

    private fun installedApps(): List<InstalledApp> {
        val query = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager.queryIntentActivities(query, 0)
            .filter {
                it.activityInfo.packageName != packageName
            }
            .map {
                InstalledApp(
                    it.loadLabel(packageManager).toString(),
                    Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        setClassName(
                            it.activityInfo.packageName,
                            it.activityInfo.name
                        )
                    }
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    private fun launch(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open application",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Composable
    fun Dashboard() {

        var now by remember { mutableStateOf(Date()) }
        var picker by remember { mutableStateOf<String?>(null) }

        val apps = remember { installedApps() }

        val prefs = remember {
            getSharedPreferences("subaru_connect", MODE_PRIVATE)
        }

        var autoCarPlay by remember {
            mutableStateOf(
                prefs.getBoolean("auto_carplay", false)
            )
        }

        fun openShortcut(name: String) {
            val saved = prefs.getString(name, null)

            val app = apps.firstOrNull {
                it.intent.component?.flattenToString() == saved
            }

            if (app != null) {
                launch(app.intent)
            } else {
                picker = name
            }
        }

        LaunchedEffect(Unit) {
            if (autoCarPlay) {
                delay(500)

                val saved = prefs.getString("CarPlay", null)

                apps.firstOrNull {
                    it.intent.component?.flattenToString() == saved
                }?.let {
                    launch(it.intent)
                }
            }

            while (true) {
                now = Date()
                delay(1000)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "S U B A R U   /   C O N N E C T",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    SimpleDateFormat(
                        "HH:mm", Locale.getDefault()
                    ).format(now),
                    color = Color.White,
                    fontSize = 22.sp
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                        .background(
                            panel,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable {
                            openShortcut("CarPlay")
                        }
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "CONNECTIVITY",
                        color = secondary,
                        fontSize = 12.sp,
                        letterSpacing = 3.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Apple CarPlay",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Open your connected experience",
                        color = secondary,
                        fontSize = 15.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = {
                            openShortcut("CarPlay")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = background
                        )
                    ) {
                        Text("Launch CarPlay")
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            panel,
                            RoundedCornerShape(18.dp)
                        )
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "TRIBECA",
                        color = accent,
                        fontSize = 14.sp,
                        letterSpacing = 5.sp
                    )

                    Text(
                        SimpleDateFormat(
                            "HH:mm", Locale.getDefault()
                        ).format(now),
                        color = Color.White,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light
                    )

                    Text(
                        SimpleDateFormat(
                            "EEEE, d MMMM",
                            Locale.getDefault()
                        ).format(now),
                        color = secondary,
                        fontSize = 16.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
                        Text(
                            "Auto-launch CarPlay",
                            modifier = Modifier.weight(1f),
                            color = Color.White,
                            fontSize = 13.sp
                        )

                        Switch(
                            checked = autoCarPlay,
                            onCheckedChange = {
                                autoCarPlay = it
                                prefs.edit()
                                    .putBoolean("auto_carplay", it)
                                    .apply()
                            }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "Radio",
                    "Music",
                    "Bluetooth",
                    "Audio",
                    "Navigation",
                    "Apps"
                ).forEach { name ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(64.dp)
                            .background(
                                panel,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                if (name == "Apps") {
                                    picker = "Apps"
                                } else {
                                    openShortcut(name)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            name,
                            color = Color.White,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "SUBARU CONNECT  /  V1.0",
                    color = secondary,
                    fontSize = 10.sp
                )

                Text(
                    "Configure shortcuts",
                    color = accent,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        picker = "Configure"
                    }
                )

                Text(
                    "System settings",
                    color = accent,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        launch(Intent(Settings.ACTION_SETTINGS))
                    }
                )
            }
        }

        picker?.let { selected ->

            AlertDialog(
                onDismissRequest = { picker = null },

                title = {
                    Text(
                        when (selected) {
                            "Apps" -> "Applications"
                            "Configure" -> "Configure shortcuts"
                            else -> "Select app for $selected"
                        }
                    )
                },

                text = {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 300.dp)
                    ) {
                        if (selected == "Configure") {
                            items(
                                listOf(
                                    "CarPlay",
                                    "Radio",
                                    "Music",
                                    "Bluetooth",
                                    "Audio",
                                    "Navigation"
                                )
                            ) { shortcut ->
                                Text(
                                    shortcut,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            picker = shortcut
                                        }
                                        .padding(16.dp)
                                )
                            }
                        } else {
                            items(apps) { app ->
                                Text(
                                    app.name,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (selected != "Apps") {
                                                prefs.edit()
                                                    .putString(
                                                        selected,
                                                        app.intent.component
                                                            ?.flattenToString()
                                                    )
                                                    .apply()
                                            }

                                            picker = null
                                            launch(app.intent)
                                        }
                                        .padding(16.dp)
                                )
                            }
                        }
                    }
                },

                confirmButton = {
                    TextButton(
                        onClick = { picker = null }
                    ) {
                        Text("Close")
                    }
                }
            )
        }
    }
}
