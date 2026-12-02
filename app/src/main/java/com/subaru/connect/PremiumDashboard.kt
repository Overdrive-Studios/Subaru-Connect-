package com.subaru.connect

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.media.AudioManager
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale

private val Ice = Color(0xFFF5F7FC)
private val Muted = Color(0xFFB0BDCF)
private val Blue = Color(0xFF00B7FF)
private val Black = Color(0xFF03070C)

@Composable
fun PremiumDashboard() {
    var page by remember { mutableStateOf("Home") }
    val context = LocalContext.current
    val liveMedia = rememberLiveMedia()
    val media = liveMedia.state

    val preferences = remember {
        context.getSharedPreferences(
            "subaru_settings",
            Context.MODE_PRIVATE
        )
    }

    var autoCarPlay by remember {
        mutableStateOf(
            preferences.getBoolean("auto_carplay", false)
        )
    }

    var configuringApp by remember {
        mutableStateOf<String?>(null)
    }

    val installedApps: List<ResolveInfo> = remember(configuringApp) {
        if (configuringApp == null) {
            emptyList()
        } else {
            context.packageManager.queryIntentActivities(
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                },
                0
            ).filter {
                it.activityInfo.packageName != context.packageName
            }.sortedBy {
                it.loadLabel(context.packageManager).toString()
            }
        }
    }

    fun launchAssignedApp(key: String): Boolean {
        val pkg = preferences.getString(key, null)
            ?: return false

        val intent = context.packageManager
            .getLaunchIntentForPackage(pkg)
            ?: return false

        context.startActivity(intent)
        return true
    }

    fun openVehicleApp(vararg keywords: String) {
        if (launchAssignedApp(keywords.first())) return

        val pm = context.packageManager

        val apps = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            },
            0
        )

        val app = apps.firstOrNull { info ->
            val label = info.loadLabel(pm).toString()
            val pkg = info.activityInfo.packageName

            pkg != context.packageName &&
                keywords.any { keyword ->
                    label.equals(keyword, ignoreCase = true)
                }
        }

        val intent = app?.let {
            pm.getLaunchIntentForPackage(
                it.activityInfo.packageName
            )
        }

        if (intent != null) {
            context.startActivity(intent)
        } else {
            Toast.makeText(
                context,
                "Application not found",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openCarPlay() {
        if (launchAssignedApp("CarPlay")) return

        val pm = context.packageManager

        val apps = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            },
            0
        )

        val carPlayApp = apps.firstOrNull {
            val name = it.loadLabel(pm).toString()
            val pkg = it.activityInfo.packageName

            name.contains("ZLINK", ignoreCase = true) ||
                pkg.contains("zlink", ignoreCase = true) ||
                pkg.contains("zjinnova", ignoreCase = true)
        }

        val launchIntent = carPlayApp?.let {
            pm.getLaunchIntentForPackage(
                it.activityInfo.packageName
            )
        }

        if (launchIntent != null) {
            context.startActivity(launchIntent)
        } else {
            Toast.makeText(
                context,
                "CarPlay receiver not installed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE)
            as AudioManager
    }

    val maxVolume = audioManager.getStreamMaxVolume(
        AudioManager.STREAM_MUSIC
    ).coerceAtLeast(1)

    var volume by remember {
        mutableStateOf(
            audioManager.getStreamVolume(
                AudioManager.STREAM_MUSIC
            ).toFloat() / maxVolume * 100f
        )
    }

    fun updateVolume(value: Float) {
        volume = value.coerceIn(0f, 100f)

        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            (volume / 100f * maxVolume).toInt(),
            0
        )
    }

    LaunchedEffect(audioManager) {
        while (true) {
            val actualVolume = audioManager.getStreamVolume(
                AudioManager.STREAM_MUSIC
            )

            val actualMax = audioManager.getStreamMaxVolume(
                AudioManager.STREAM_MUSIC
            ).coerceAtLeast(1)

            val actualPercentage =
                actualVolume.toFloat() / actualMax * 100f

            if (kotlin.math.abs(volume - actualPercentage) > 0.5f) {
                volume = actualPercentage
            }

            delay(200)
        }
    }

    val progress = if (media.duration > 0L) {
        (media.position.toFloat() /
            media.duration.toFloat())
            .coerceIn(0f, 1f)
    } else {
        0f
    }
    var clock by remember { mutableStateOf("21:30") }
    var date by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            clock = SimpleDateFormat(
                "HH:mm", Locale.getDefault()
            ).format(Date())
            date = SimpleDateFormat(
                "EEEE, d MMMM", Locale.getDefault()
            ).format(Date())
            delay(1000)
        }
    }

    configuringApp?.let { shortcut ->
        AlertDialog(
            onDismissRequest = { configuringApp = null },
            containerColor = Color(0xFF101C2C),
            title = {
                Text("Select $shortcut application", color = Ice)
            },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    installedApps.forEach { app ->
                        val name = app.loadLabel(
                            context.packageManager
                        ).toString()

                        Text(
                            name,
                            color = Ice,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    preferences.edit()
                                        .putString(
                                            shortcut,
                                            app.activityInfo.packageName
                                        )
                                        .apply()

                                    configuringApp = null
                                }
                                .padding(14.dp)
                        )

                        HorizontalDivider(color = Color(0xFF263D53))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        preferences.edit()
                            .remove(shortcut)
                            .apply()

                        configuringApp = null
                    }
                ) {
                    Text("Reset to automatic")
                }
            },
            dismissButton = {
                TextButton(onClick = { configuringApp = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        if (autoCarPlay) {
            delay(2000)
            openCarPlay()
        }
    }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Black)
    ) {
        val scale = minOf(
            maxWidth.value / 1280f,
            maxHeight.value / 720f
        )

        fun d(value: Int) = (value * scale).dp
        fun s(value: Int) = (value * scale).sp

        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.radialGradient(
                    listOf(Color(0xFF17334D), Black),
                    center = Offset(0f, size.height),
                    radius = size.width * 0.75f
                )
            )
        }

        Column(Modifier.fillMaxSize()) {

            // BRANDING AND STATUS BAR
            Row(
                Modifier.fillMaxWidth()
                    .height(d(78))
                    .padding(start = d(150), end = d(24)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SubaruEmblem(
                    modifier = Modifier
                        .width(d(66))
                        .height(d(35))
                )

                Spacer(Modifier.width(d(18)))

                Text(
                    "SUBARU",
                    color = Ice,
                    fontSize = s(25),
                    fontWeight = FontWeight.Black
                )

                Spacer(Modifier.width(d(20)))

                Text(
                    "C O N N E C T",
                    color = Ice,
                    fontSize = s(22),
                    fontWeight = FontWeight.Light
                )

                Spacer(Modifier.weight(1f))

                Text("ᛒ", color = Blue, fontSize = s(30))
                Spacer(Modifier.width(d(24)))
                Text("▂▄▆█", color = Ice, fontSize = s(19))
                Spacer(Modifier.width(d(32)))
                Text(clock, color = Ice, fontSize = s(36))
            }

            Row(Modifier.weight(1f)) {

                // CURVED NAVIGATION HOUSING
                Column(
                    Modifier.width(d(126))
                        .fillMaxHeight()
                        .clip(
                            RoundedCornerShape(
                                topEnd = d(26),
                                bottomEnd = d(70)
                            )
                        )
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF111C28),
                                    Color(0xFF060C13)
                                )
                            )
                        )
                        .padding(bottom = d(40))
                ) {
                    listOf(
                        "Home", "CarPlay", "Media",
                        "Audio", "Settings"
                    ).forEach { item ->

                        val active = page == item

                        Box(
                            Modifier.weight(1f)
                                .fillMaxWidth()
                                .background(
                                    if (active)
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF12283C),
                                                Color(0xFF005C9B)
                                            )
                                        )
                                    else Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                )
                                .clickable {
                                    if (item == "CarPlay") {
                                        openCarPlay()
                                    } else {
                                        page = item
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Canvas(Modifier.matchParentSize()) {
                                    drawRect(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFF009DFF).copy(alpha = 0.45f),
                                                Color.Transparent
                                            ),
                                            center = Offset(
                                                size.width,
                                                size.height / 2
                                            ),
                                            radius = size.width * 0.85f
                                        )
                                    )

                                    for (i in 10 downTo 1) {
                                        drawLine(
                                            color = Color(0xFF00AFFF)
                                                .copy(alpha = 0.035f),
                                            start = Offset(size.width - 2f, 0f),
                                            end = Offset(size.width - 2f, size.height),
                                            strokeWidth = i * 3f
                                        )
                                    }

                                    drawLine(
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0xFF00BFFF),
                                                Color.White,
                                                Color(0xFF00BFFF),
                                                Color.Transparent
                                            )
                                        ),
                                        start = Offset(size.width - 2f, 0f),
                                        end = Offset(size.width - 2f, size.height),
                                        strokeWidth = 2.5f
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                SubaruIcon(
                                    item,
                                    if (active) Ice else Muted,
                                    Modifier.size(d(39))
                                )
                                Spacer(Modifier.height(d(8)))
                                Text(
                                    item,
                                    color = if (active) Ice else Muted,
                                    fontSize = s(17)
                                )
                            }
                        }
                    }
                }

                Column(
                    Modifier.weight(1f)
                        .fillMaxHeight()
                        .padding(
                            start = d(24),
                            end = d(13),
                            top = d(8),
                            bottom = d(28)
                        )
                ) {
                    if (page == "Home") {

                        // MAIN HERO PANELS
                        Row(
                            Modifier.weight(2.15f),
                            horizontalArrangement = Arrangement.spacedBy(d(15))
                        ) {
                            SubaruGlass(
                                Modifier.weight(1f).fillMaxHeight(),
                                "CarPlay"
                            ) {
                                Column(
                                    Modifier.fillMaxSize()
                                        .clickable { openCarPlay() }
                                        .padding(d(46)),
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        Modifier.size(d(78))
                                            .clip(RoundedCornerShape(d(18)))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color(0xFF00D700),
                                                        Color(0xFF75ED62)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SubaruIcon(
                                            "CarPlay", Color.White,
                                            Modifier.size(d(55))
                                        )
                                    }

                                    Spacer(Modifier.height(d(14)))

                                    Text(
                                        "Apple CarPlay",
                                        color = Ice,
                                        fontSize = s(35),
                                        fontWeight = FontWeight.Medium
                                    )

                                    Text(
                                        "Connect. Drive. Enjoy.",
                                        color = Muted,
                                        fontSize = s(21)
                                    )
                                }

                                Box(
                                    Modifier.align(Alignment.BottomEnd)
                                        .padding(d(25))
                                        .size(d(82), d(54))
                                        .clip(RoundedCornerShape(d(20)))
                                        .background(Color(0xFF26313D))
                                        .clickable { openCarPlay() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("→", color = Ice, fontSize = s(36))
                                }
                            }

                            SubaruGlass(
                                Modifier.weight(1.03f).fillMaxHeight(),
                                "Mountains"
                            ) {
                                Column(
                                    Modifier.padding(d(42))
                                ) {
                                    Text(
                                        "T R I B E C A",
                                        color = Ice,
                                        fontSize = s(22)
                                    )

                                    Spacer(Modifier.height(d(12)))

                                    Box(
                                        Modifier.width(d(140))
                                            .height(d(1))
                                            .background(Muted)
                                    )

                                    Spacer(Modifier.height(d(10)))

                                    Text(
                                        clock,
                                        color = Ice,
                                        fontSize = s(86),
                                        fontWeight = FontWeight.Light
                                    )

                                    Text(
                                        date,
                                        color = Ice,
                                        fontSize = s(21)
                                    )
                                }

                                Column(
                                    Modifier.align(Alignment.TopEnd)
                                        .padding(d(40)),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("☾", color = Ice, fontSize = s(42))
                                    Text("18°C", color = Ice, fontSize = s(28))
                                    Text("Preview", color = Muted, fontSize = s(16))
                                }
                            }
                        }

                        Spacer(Modifier.height(d(18)))

                        // FOUR GRAPHICAL SHORTCUT TILES
                        Row(
                            Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(d(16))
                        ) {
                            listOf(
                                "Radio", "Music", "Bluetooth", "Audio"
                            ).forEach { item ->
                                SubaruGlass(
                                    Modifier.weight(1f).fillMaxHeight(),
                                    item
                                ) {
                                    Column(
                                        Modifier.fillMaxSize()
                                            .clickable {
                                                when (item) {
                                                    "Radio" -> openVehicleApp("Radio", "FM Radio")
                                                    "Bluetooth" -> openVehicleApp("Bluetooth", "BT Music")
                                                    "Music" -> openVehicleApp("Music", "Spotify", "Apple Music")
                                                    "Audio" -> page = "Audio"
                                                    else -> page = item
                                                }
                                            }
                                            .padding(
                                                horizontal = d(44),
                                                vertical = d(22)
                                            )
                                    ) {
                                        SubaruIcon(
                                            item, Ice,
                                            Modifier.size(d(43))
                                        )
                                        Spacer(Modifier.height(d(12)))
                                        Text(
                                            item,
                                            color = Ice,
                                            fontSize = s(22)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        SubaruGlass(
                            Modifier.weight(3.15f).fillMaxWidth(),
                            "CarPlay"
                        ) {
                            Column(
                                Modifier.fillMaxSize()
                                    .padding(d(35))
                                    .then(
                                        when (page) {
                                            "Settings", "Media", "Music" ->
                                                Modifier.verticalScroll(rememberScrollState())
                                            else -> Modifier
                                        }
                                    )
                            ) {
                                Text(
                                    page,
                                    color = Ice,
                                    fontSize = s(38)
                                )

                                Spacer(Modifier.height(d(20)))

                                when (page) {
                                    "Settings" -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    "Automatic CarPlay",
                                                    color = Ice,
                                                    fontSize = s(22)
                                                )

                                                Text(
                                                    "Launch CarPlay when Subaru Connect starts",
                                                    color = Muted,
                                                    fontSize = s(15)
                                                )
                                            }

                                            Switch(
                                                checked = autoCarPlay,
                                                onCheckedChange = {
                                                    autoCarPlay = it

                                                    preferences.edit()
                                                        .putBoolean("auto_carplay", it)
                                                        .apply()
                                                },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = Blue
                                                )
                                            )
                                        }

                                        Text(
                                            "System Settings",
                                            color = Ice,
                                            fontSize = s(26)
                                        )

                                        Spacer(Modifier.height(d(20)))

                                        listOf("CarPlay", "Radio", "Music", "Bluetooth").forEach { app ->
                                            TextButton(
                                                onClick = { configuringApp = app }
                                            ) {
                                                Text(
                                                    "Configure $app",
                                                    color = Ice,
                                                    fontSize = s(20)
                                                )
                                            }
                                        }

                                        Button(onClick = { page = "Software Update" }) {
                                            Text("Software Update")
                                        }

                                        Button(
                                            onClick = { page = "Diagnostics" }
                                        ) {
                                            Text("CarPlay Media Diagnostics")
                                        }

                                        Text(
                                            "Subaru Connect V2",
                                            color = Muted,
                                            fontSize = s(16)
                                        )
                                    }

                                    "Software Update" -> {
                                        SoftwareUpdate()
                                    }

                                    "Diagnostics" -> {
                                        MaterialTheme(
                                            colorScheme = darkColorScheme(
                                                primary = Color(0xFF00B7FF),
                                                background = Color(0xFF07111C),
                                                surface = Color(0xFF07111C),
                                                onBackground = Color.White,
                                                onSurface = Color.White,
                                                onSurfaceVariant = Color(0xFFB0BDCF)
                                            )
                                        ) {
                                            CompositionLocalProvider(
                                                LocalContentColor provides Color.White
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color(0xFF07111C))
                                                        .padding(12.dp)
                                                ) {
                                                    MediaDiagnostics()
                                                }
                                            }
                                        }
                                    }

                                    "Media", "Music" -> {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(d(12))
                                        ) {
                                            Text(
                                                "NOW PLAYING",
                                                color = Blue,
                                                fontSize = s(15),
                                                letterSpacing = s(3)
                                            )

                                            Spacer(Modifier.height(d(20)))

                                            Row(
                                                verticalAlignment =
                                                    Alignment.CenterVertically
                                            ) {
                                                val artwork = media.artwork

                                                if (artwork != null) {
                                                    Image(
                                                        bitmap = artwork.asImageBitmap(),
                                                        contentDescription = "Album artwork",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .size(d(150))
                                                            .clip(RoundedCornerShape(d(12)))
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(d(150))
                                                            .background(
                                                                Color(0xFF101C2C),
                                                                RoundedCornerShape(d(12))
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        SubaruIcon(
                                                            "Music",
                                                            Muted,
                                                            Modifier.size(d(65))
                                                        )
                                                    }
                                                }

                                                Spacer(Modifier.width(d(24)))

                                                Column(Modifier.weight(1f)) {
                                                    Text(
                                                        media.title,
                                                        color = Ice,
                                                        fontSize = s(28),
                                                        fontWeight = FontWeight.Bold
                                                    )

                                                    Text(
                                                        media.artist,
                                                        color = Muted,
                                                        fontSize = s(21)
                                                    )

                                                    Text(
                                                        media.album,
                                                        color = Muted,
                                                        fontSize = s(16)
                                                    )
                                                }
                                            }

                                            Spacer(Modifier.height(d(20)))

                                            Slider(
                                                value = progress,
                                                onValueChange = {
                                                    liveMedia.seekTo(
                                                        (it * media.duration).toLong()
                                                    )
                                                },
                                                enabled = media.duration > 0L,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = Blue,
                                                    activeTrackColor = Blue
                                                )
                                            )

                                            Row(Modifier.fillMaxWidth()) {
                                                Text(
                                                    formatMediaTime(media.position),
                                                    color = Muted
                                                )

                                                Spacer(Modifier.weight(1f))

                                                Text(
                                                    formatMediaTime(media.duration),
                                                    color = Muted
                                                )
                                            }

                                            Row(
                                                Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                SubaruIcon(
                                                    "Previous",
                                                    Ice,
                                                    Modifier
                                                        .size(d(48))
                                                        .clickable { liveMedia.previous() }
                                                )

                                                Spacer(Modifier.width(d(30)))

                                                SubaruIcon(
                                                    if (media.playing) "Pause" else "Play",
                                                    Blue,
                                                    Modifier
                                                        .size(d(65))
                                                        .clickable {
                                                            liveMedia.togglePlayback()
                                                        }
                                                )

                                                Spacer(Modifier.width(d(30)))

                                                SubaruIcon(
                                                    "Next",
                                                    Ice,
                                                    Modifier
                                                        .size(d(48))
                                                        .clickable { liveMedia.next() }
                                                )
                                            }
                                        }
                                    }
                                    "Audio" -> {
                                        AudioDashboard()
                                    }
                                    else -> Text(
                                        "Development preview",
                                        color = Muted,
                                        fontSize = s(20)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(d(20)))

                    // PERSISTENT MEDIA PLAYER
                    SubaruGlass(
                        Modifier.fillMaxWidth().height(d(126)),
                        "Player"
                    ) {
                        Row(
                            Modifier.fillMaxSize().padding(d(16)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val artwork = media.artwork

                            if (artwork != null) {
                                Image(
                                    bitmap = artwork.asImageBitmap(),
                                    contentDescription = "Album artwork",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(d(80))
                                        .clip(RoundedCornerShape(d(8)))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(d(80))
                                        .background(
                                            Color(0xFF101C2C),
                                            RoundedCornerShape(d(8))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SubaruIcon(
                                        "Music",
                                        Muted,
                                        Modifier.size(d(36))
                                    )
                                }
                            }

                            Spacer(Modifier.width(d(30)))

                            Column(Modifier.weight(1.4f)) {
                                Text(
                                    media.artist,
                                    color = Ice,
                                    fontSize = s(23),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    media.title,
                                    color = Muted,
                                    fontSize = s(17),
                                    maxLines = 1
                                )

                                Spacer(Modifier.height(d(10)))

                                Box(
                                    Modifier.fillMaxWidth()
                                        .height(d(5))
                                        .clip(RoundedCornerShape(d(4)))
                                        .background(Color(0xFF303D50))
                                ) {
                                    Box(
                                        Modifier.fillMaxWidth(progress)
                                            .fillMaxHeight()
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Blue, Color(0xFF8DD9FF))
                                                )
                                            )
                                    )
                                }

                                Text(
                                    "${formatMediaTime(media.position)} / " +
                                        formatMediaTime(media.duration),
                                    color = Muted,
                                    fontSize = s(12)
                                )
                            }

                            Spacer(Modifier.width(d(34)))

                            Row(
                                Modifier.weight(1f),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SubaruIcon(
                                    "Previous", Ice,
                                    Modifier.size(d(30)).clickable {
                                        liveMedia.previous()
                                    }
                                )

                                Box(
                                    Modifier.size(d(72))
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    Color(0xFF24374A),
                                                    Color(0xFF081B2D),
                                                    Color(0xFF0089C5)
                                                )
                                            )
                                        )
                                        .border(
                                            d(1), Color(0xFF4786AC),
                                            RoundedCornerShape(50)
                                        )
                                        .clickable { liveMedia.togglePlayback() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    SubaruIcon(
                                        if (media.playing) "Pause" else "Play",
                                        Ice, Modifier.size(d(34))
                                    )
                                }

                                SubaruIcon(
                                    "Next", Ice,
                                    Modifier.size(d(30)).clickable {
                                        liveMedia.next()
                                    }
                                )
                            }

                            Spacer(Modifier.width(d(24)))

                            Box(
                                Modifier.width(d(1))
                                    .height(d(50))
                                    .background(Color(0xFF28323F))
                            )

                            Spacer(Modifier.width(d(24)))

                            Row(
                                Modifier.weight(.85f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("◖))", color = Ice, fontSize = s(24))
                                Spacer(Modifier.width(d(12)))
                                Text(
                                    volume.toInt().toString(),
                                    color = Muted,
                                    fontSize = s(21)
                                )
                                Slider(
                                    value = volume,
                                    onValueChange = { updateVolume(it) },
                                    valueRange = 0f..100f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF81D5FF),
                                        activeTrackColor = Blue,
                                        inactiveTrackColor = Color(0xFF273445)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubaruGlass(
    modifier: Modifier,
    design: String,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier.clip(shape)
            .background(Color(0xFF08121E))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color(0xFF526C86),
                        Color(0xFF007CC1),
                        Color(0xFF152231)
                    )
                ),
                shape
            )
    ) {
        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF152535),
                        Color(0xFF03090F),
                        Color(0xFF0B1828)
                    )
                )
            )

            when (design) {
                "Mountains" -> {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF102D49),
                                Color(0xFF536A86),
                                Color(0xFFC58D79),
                                Color(0xFF122235)
                            )
                        )
                    )

                    val peaks = listOf(
                        0f to .85f, .12f to .76f,
                        .21f to .81f, .32f to .69f,
                        .43f to .77f, .54f to .65f,
                        .62f to .70f, .73f to .38f,
                        .79f to .53f, .84f to .48f,
                        .91f to .66f, 1f to .56f
                    )

                    val mountain = Path().apply {
                        moveTo(0f, h)
                        peaks.forEach { (x, y) ->
                            lineTo(w * x, h * y)
                        }
                        lineTo(w, h)
                        close()
                    }

                    drawPath(
                        mountain,
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFD2D9E7),
                                Color(0xFF627A99),
                                Color(0xFF08182C)
                            ),
                            startY = h * .35f,
                            endY = h
                        )
                    )

                    peaks.forEachIndexed { i, (x, y) ->
                        if (i % 2 == 1) {
                            val face = Path().apply {
                                moveTo(w * x, h * y)
                                lineTo(w * (x + .06f), h * .94f)
                                lineTo(w * (x + .13f), h * .95f)
                                close()
                            }
                            drawPath(face, Color(0xFF10263D))
                        }
                    }

                    val foreground = Path().apply {
                        moveTo(0f, h * .86f)
                        lineTo(w * .19f, h * .92f)
                        lineTo(w * .40f, h * .85f)
                        lineTo(w * .65f, h * .96f)
                        lineTo(w, h * .70f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(foreground, Color(0xFF06111F))
                }

                "CarPlay" -> {
                    repeat(5) { i ->
                        val shift = i * h * .045f
                        val ribbon = Path().apply {
                            moveTo(w * .32f, h + shift)
                            cubicTo(
                                w * .52f, h * .25f + shift,
                                w * .80f, h * .55f + shift,
                                w, -h * .05f + shift
                            )
                            lineTo(w, h * .22f + shift)
                            cubicTo(
                                w * .78f, h * .63f + shift,
                                w * .65f, h * .66f + shift,
                                w * .50f, h + shift
                            )
                            close()
                        }

                        drawPath(
                            ribbon,
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF03101E),
                                    Color(0xFF075587),
                                    Color(0xFF239BDF),
                                    Color(0xFF071727)
                                ),
                                start = Offset(w * .3f, h),
                                end = Offset(w, h * .15f)
                            ),
                            alpha = .65f
                        )
                    }

                    val edge = Path().apply {
                        moveTo(w * .30f, h)
                        cubicTo(
                            w * .53f, h * .15f,
                            w * .80f, h * .65f,
                            w, h * .04f
                        )
                    }

                    repeat(7) { i ->
                        drawPath(
                            edge,
                            Blue.copy(alpha = .07f),
                            style = Stroke((8 - i) * 2f)
                        )
                    }
                    drawPath(
                        edge,
                        Color(0xFF72D5FF),
                        style = Stroke(1.8f)
                    )
                }

                "Radio", "Music", "Bluetooth" -> {
                    val accent = if (design == "Music")
                        Color(0xFFD345E8) else Blue

                    repeat(28) { i ->
                        val offset = i * h * .012f
                        val wave = Path().apply {
                            moveTo(w * .15f, h + offset)
                            cubicTo(
                                w * .55f, h * .18f + offset,
                                w * .72f, h * .95f - offset,
                                w, h * .22f + offset
                            )
                        }

                        drawPath(
                            wave,
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    accent.copy(alpha = .08f),
                                    accent.copy(alpha = .65f)
                                )
                            ),
                            style = Stroke(1.4f)
                        )
                    }
                }

                "Audio" -> {
                    repeat(5) { i ->
                        val x = w * .48f + i * w * .115f

                        drawLine(
                            Color(0xFF263D53),
                            Offset(x + w * .1f, 0f),
                            Offset(x - w * .12f, h),
                            strokeWidth = w * .055f
                        )

                        val y = h * (.30f + i * .09f)

                        drawRoundRect(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFBDD2E5),
                                    Color(0xFF435D75),
                                    Color(0xFF0A1520)
                                ),
                                startY = y,
                                endY = y + h * .19f
                            ),
                            topLeft = Offset(x, y),
                            size = androidx.compose.ui.geometry.Size(
                                w * .09f, h * .19f
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                        )
                    }
                }

                "Player" -> {
                    drawRect(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFF005E9C),
                                Color.Transparent
                            ),
                            center = Offset(w * .5f, h),
                            radius = w * .28f
                        )
                    )
                    drawLine(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0xFF00A9FF),
                                Color(0xFF8DE3FF),
                                Color.Transparent
                            )
                        ),
                        Offset(w * .18f, h - 2f),
                        Offset(w * .82f, h - 2f),
                        strokeWidth = 2f
                    )
                }
            }
        }

        val graphic = when (design) {
            "CarPlay" -> R.drawable.sc_carplay
            "Mountains" -> R.drawable.sc_mountains
            "Radio" -> R.drawable.sc_radio
            "Music" -> R.drawable.sc_music
            "Bluetooth" -> R.drawable.sc_bluetooth
            "Audio" -> R.drawable.sc_audio
            "Player" -> R.drawable.sc_player
            else -> null
        }

        if (graphic != null) {
            Image(
                painter = painterResource(graphic),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize()
            )
        }

        content()
    }
}

@Composable
private fun SubaruIcon(
    name: String,
    color: Color,
    modifier: Modifier
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * .075f

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                color,
                Offset(w * x1, h * y1),
                Offset(w * x2, h * y2),
                stroke,
                StrokeCap.Round
            )
        }

        when (name) {
            "Home" -> {
                line(.08f,.43f,.5f,.08f)
                line(.5f,.08f,.92f,.43f)
                line(.2f,.36f,.2f,.9f)
                line(.8f,.36f,.8f,.9f)
                line(.2f,.9f,.42f,.9f)
                line(.58f,.9f,.8f,.9f)
                line(.42f,.9f,.42f,.61f)
                line(.58f,.9f,.58f,.61f)
                line(.42f,.61f,.58f,.61f)
            }

            "CarPlay", "Play", "Next", "Previous" -> {
                if (name == "CarPlay") {
                    drawArc(
                        color, 42f, 278f, false,
                        style = Stroke(stroke)
                    )
                }

                val reverse = name == "Previous"
                val triangle = Path().apply {
                    moveTo(w * if (reverse) .75f else .32f, h * .18f)
                    lineTo(w * if (reverse) .18f else .82f, h * .5f)
                    lineTo(w * if (reverse) .75f else .32f, h * .82f)
                    close()
                }
                drawPath(triangle, color)

                if (name == "Next")
                    line(.92f,.18f,.92f,.82f)

                if (name == "Previous")
                    line(.08f,.18f,.08f,.82f)
            }

            "Pause" -> {
                line(.32f,.12f,.32f,.88f)
                line(.68f,.12f,.68f,.88f)
            }

            "Media", "Music" -> {
                line(.37f,.78f,.37f,.19f)
                line(.37f,.19f,.88f,.07f)
                line(.88f,.07f,.88f,.65f)
                drawCircle(color,w*.16f,Offset(w*.22f,h*.8f))
                drawCircle(color,w*.16f,Offset(w*.73f,h*.67f))
            }

            "Bluetooth" -> {
                line(.5f,.04f,.5f,.96f)
                line(.5f,.04f,.83f,.29f)
                line(.83f,.29f,.16f,.81f)
                line(.16f,.19f,.83f,.71f)
                line(.83f,.71f,.5f,.96f)
            }

            "Radio" -> {
                drawCircle(color,w*.10f,Offset(w*.5f,h*.42f))
                line(.5f,.45f,.3f,.94f)
                line(.5f,.45f,.7f,.94f)

                repeat(2) { i ->
                    val r = w * (.26f + i * .15f)
                    drawArc(
                        color, -55f, 110f, false,
                        topLeft = Offset(w*.5f-r,h*.42f-r),
                        size = androidx.compose.ui.geometry.Size(r*2,r*2),
                        style = Stroke(stroke)
                    )
                    drawArc(
                        color, 125f, 110f, false,
                        topLeft = Offset(w*.5f-r,h*.42f-r),
                        size = androidx.compose.ui.geometry.Size(r*2,r*2),
                        style = Stroke(stroke)
                    )
                }
            }

            "Audio" -> {
                listOf(.45f,.73f,.95f,.58f).forEachIndexed { i, level ->
                    val x = w * (.15f + i * .23f)
                    drawLine(
                        color,
                        Offset(x,h*(1f-level)),
                        Offset(x,h*.95f),
                        strokeWidth = w*.13f
                    )
                }
            }

            "Settings" -> {
                drawCircle(color,w*.31f,style=Stroke(stroke))
                drawCircle(color,w*.13f,style=Stroke(stroke))

                repeat(8) { i ->
                    val angle = i * Math.PI / 4
                    val x = kotlin.math.cos(angle).toFloat()
                    val y = kotlin.math.sin(angle).toFloat()
                    line(
                        .5f+x*.31f,.5f+y*.31f,
                        .5f+x*.46f,.5f+y*.46f
                    )
                }
            }
        }
    }
}
