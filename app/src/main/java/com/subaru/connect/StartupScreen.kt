package com.subaru.connect

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun StartupScreen() {

    var finished by remember { mutableStateOf(false) }

    val opacity = remember { Animatable(0f) }
    val zoom = remember { Animatable(0.92f) }

    LaunchedEffect(Unit) {

        opacity.animateTo(
            1f,
            animationSpec = tween(700)
        )

        zoom.animateTo(
            1f,
            animationSpec = tween(
                600,
                easing = FastOutSlowInEasing
            )
        )

        delay(700)

        opacity.animateTo(
            0f,
            animationSpec = tween(350)
        )

        finished = true
    }

    if (finished) {
        PremiumDashboard()
    } else {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFF142D48),
                            Color(0xFF03070C),
                            Color.Black
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {

            Column(
                modifier = Modifier
                    .alpha(opacity.value)
                    .scale(zoom.value),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                SubaruEmblem(
                    modifier = Modifier
                        .width(200.dp)
                        .height(105.dp)
                )

                Spacer(Modifier.height(22.dp))

                Text(
                    "SUBARU",
                    color = Color.White,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 8.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "C O N N E C T",
                    color = Color(0xFF83CFFF),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light
                )

                Spacer(Modifier.height(24.dp))

                Box(
                    Modifier
                        .width(240.dp)
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xFF00B7FF),
                                    Color.White,
                                    Color(0xFF00B7FF),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    "SYMMETRICAL ALL-WHEEL DRIVE",
                    color = Color(0xFF8195AE),
                    fontSize = 11.sp,
                    letterSpacing = 3.sp
                )
            }
        }
    }
}

@Composable
fun SubaruEmblem(
    modifier: Modifier = Modifier
) {

    Canvas(modifier = modifier) {

        val w = size.width
        val h = size.height

        // Outer metallic frame

        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFFBFC9D3),
                    Color(0xFF53606D),
                    Color(0xFFEAF1F7),
                    Color(0xFF85919D)
                )
            )
        )

        // Dark inner border

        drawOval(
            color = Color(0xFF14202C),
            topLeft = Offset(w * 0.025f, h * 0.05f),
            size = Size(w * 0.95f, h * 0.90f)
        )

        // Inner chrome trim

        drawOval(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF8295AB),
                    Color.White,
                    Color(0xFF778694)
                )
            ),
            topLeft = Offset(w * 0.034f, h * 0.065f),
            size = Size(w * 0.932f, h * 0.87f)
        )

        // Signature Subaru blue

        drawOval(
            brush = Brush.verticalGradient(
                listOf(
                    Color(0xFF4276B9),
                    Color(0xFF174C91),
                    Color(0xFF06265C),
                    Color(0xFF031630)
                )
            ),
            topLeft = Offset(w * 0.047f, h * 0.09f),
            size = Size(w * 0.906f, h * 0.82f)
        )

        // Upper glass reflection

        drawOval(
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.22f),
                    Color.Transparent
                ),
                startY = h * 0.10f,
                endY = h * 0.45f
            ),
            topLeft = Offset(w * 0.09f, h * 0.12f),
            size = Size(w * 0.82f, h * 0.38f)
        )

        // Four-point metallic star

        fun star(
            x: Float,
            y: Float,
            rx: Float,
            ry: Float
        ) {

            val cx = w * x
            val cy = h * y
            val sx = w * rx
            val sy = h * ry

            val path = Path().apply {

                moveTo(cx, cy - sy)

                lineTo(
                    cx + sx * 0.17f,
                    cy - sy * 0.20f
                )

                lineTo(cx + sx, cy)

                lineTo(
                    cx + sx * 0.17f,
                    cy + sy * 0.20f
                )

                lineTo(cx, cy + sy)

                lineTo(
                    cx - sx * 0.17f,
                    cy + sy * 0.20f
                )

                lineTo(cx - sx, cy)

                lineTo(
                    cx - sx * 0.17f,
                    cy - sy * 0.20f
                )

                close()
            }

            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White,
                        Color(0xFFE7EFF8),
                        Color(0xFFA7B6C7),
                        Color.White
                    ),
                    startY = cy - sy,
                    endY = cy + sy
                )
            )
        }

        // Main star

        star(0.29f, 0.43f, 0.205f, 0.23f)

        // Five smaller stars

        star(0.62f, 0.27f, 0.105f, 0.12f)
        star(0.80f, 0.40f, 0.105f, 0.12f)
        star(0.59f, 0.49f, 0.105f, 0.12f)
        star(0.72f, 0.67f, 0.105f, 0.12f)
        star(0.48f, 0.72f, 0.095f, 0.11f)
    }
}
