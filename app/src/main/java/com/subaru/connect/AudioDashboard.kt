package com.subaru.connect

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AudioDashboard() {
    val blue = Color(0xFF00B7FF)
    val white = Color(0xFFF5F7FC)
    val muted = Color(0xFFB0BDCF)

    val frequencies = listOf(
        "31", "63", "125", "250", "500",
        "1k", "2k", "4k", "8k", "16k"
    )

    val gains = remember {
        mutableStateListOf(
            0f, 0f, 0f, 0f, 0f,
            0f, 0f, 0f, 0f, 0f
        )
    }

    var preset by remember { mutableStateOf("Flat") }
    var balance by remember { mutableStateOf(0f) }
    var fader by remember { mutableStateOf(0f) }

    Column(
        Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Text(
            "SOUND CONTROL",
            color = white,
            fontSize = 20.sp,
            letterSpacing = 3.sp,
            fontWeight = FontWeight.Light
        )

        Text(
            "DSP interface preview",
            color = muted,
            fontSize = 11.sp
        )

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Flat", "Reference", "Bass", "Vocal", "Custom"
            ).forEach { name ->
                Box(
                    Modifier.weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (preset == name)
                                Color(0xFF124D78)
                            else Color(0xFF101B29)
                        )
                        .border(
                            1.dp,
                            if (preset == name)
                                blue else Color(0xFF30465B),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable {
                            preset = name

                            val values = when (name) {
                                "Bass" -> listOf(
                                    4f, 4f, 3f, 1f, 0f,
                                    0f, 0f, 0f, 0f, 0f
                                )
                                "Vocal" -> listOf(
                                    -2f, -2f, -1f, 0f, 1f,
                                    2f, 3f, 2f, 0f, 0f
                                )
                                "Custom" -> gains.toList()
                                else -> List(10) { 0f }
                            }

                            values.forEachIndexed { i, value ->
                                gains[i] = value
                            }
                        }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        name,
                        color = white,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth()
                .background(
                    Color(0xFF07111C),
                    RoundedCornerShape(12.dp)
                )
                .border(
                    1.dp,
                    Color(0xFF284C69),
                    RoundedCornerShape(12.dp)
                )
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            frequencies.forEachIndexed { index, frequency ->

                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "%+.0f".format(gains[index]),
                        color = blue,
                        fontSize = 12.sp
                    )

                    Box(
                        Modifier.height(110.dp)
                            .width(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier.width(5.dp)
                                .fillMaxHeight()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            blue,
                                            Color(0xFF1A3047),
                                            Color(0xFF0B1520)
                                        )
                                    ),
                                    RoundedCornerShape(3.dp)
                                )
                        )

                        BoxWithConstraints(
                            Modifier.fillMaxSize()
                        ) {
                            val position =
                                (12f - gains[index]) / 24f

                            Box(
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .offset(
                                        y = (maxHeight - 18.dp) *
                                            position
                                    )
                                    .size(30.dp, 18.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFFD7E2ED),
                                                Color(0xFF65798E),
                                                Color(0xFF25374B)
                                            )
                                        ),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .border(
                                        1.dp,
                                        blue,
                                        RoundedCornerShape(4.dp)
                                    )
                            )
                        }
                    }

                    Text(
                        frequency,
                        color = muted,
                        fontSize = 11.sp
                    )

                    Text(
                        "+",
                        color = white,
                        fontSize = 20.sp,
                        modifier = Modifier.clickable {
                            gains[index] =
                                (gains[index] + 1f)
                                    .coerceAtMost(12f)
                            preset = "Custom"
                        }.padding(4.dp)
                    )

                    Text(
                        "−",
                        color = white,
                        fontSize = 20.sp,
                        modifier = Modifier.clickable {
                            gains[index] =
                                (gains[index] - 1f)
                                    .coerceAtLeast(-12f)
                            preset = "Custom"
                        }.padding(4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text("BALANCE", color = white, fontSize = 12.sp)
                Slider(
                    value = balance,
                    onValueChange = { balance = it },
                    valueRange = -10f..10f,
                    colors = SliderDefaults.colors(
                        thumbColor = blue,
                        activeTrackColor = blue
                    )
                )
                Row(Modifier.fillMaxWidth()) {
                    Text("Left", color = muted, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text("Right", color = muted, fontSize = 11.sp)
                }
            }

            Column(Modifier.weight(1f)) {
                Text("FADER", color = white, fontSize = 12.sp)
                Slider(
                    value = fader,
                    onValueChange = { fader = it },
                    valueRange = -10f..10f,
                    colors = SliderDefaults.colors(
                        thumbColor = blue,
                        activeTrackColor = blue
                    )
                )
                Row(Modifier.fillMaxWidth()) {
                    Text("Rear", color = muted, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text("Front", color = muted, fontSize = 11.sp)
                }
            }
        }

        TextButton(
            onClick = {
                gains.indices.forEach { gains[it] = 0f }
                balance = 0f
                fader = 0f
                preset = "Flat"
            }
        ) {
            Text("RESET AUDIO SETTINGS", color = blue)
        }
    }
}
