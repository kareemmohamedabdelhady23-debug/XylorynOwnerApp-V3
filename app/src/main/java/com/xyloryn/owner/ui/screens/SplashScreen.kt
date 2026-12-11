package com.xyloryn.owner.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.R
import com.xyloryn.owner.ui.components.XylorynEmblem
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.DarkCrimson
import com.xyloryn.owner.ui.theme.ObsidianBlack
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Calm, cinematic V3 Splash Screen:
 * 1. Obsidian Black background
 * 2. Gradual new XYLORYN logo reveal
 * 3. Soft Blood Red illumination
 * 4. XYLORYN SUPER EDITION SP appearance
 * 5. Smooth transition
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.92f) }
    val redIllumination = remember { Animatable(0f) }
    var showModelName by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(900, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, animationSpec = tween(1200, easing = FastOutSlowInEasing))
        }
        delay(450L)
        redIllumination.animateTo(0.85f, animationSpec = tween(1000, easing = FastOutSlowInEasing))
        showModelName = true
        delay(1150L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glow = redIllumination.value
            if (glow > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BloodRed.copy(alpha = 0.18f * glow),
                            DarkCrimson.copy(alpha = 0.08f * glow),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.44f),
                        radius = size.minDimension * 0.60f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.44f),
                    radius = size.minDimension * 0.60f
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    alpha = logoAlpha.value
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                }
        ) {
            XylorynEmblem(
                size = 108.dp,
                redIllumination = redIllumination.value
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = stringResource(R.string.brand_name),
                color = TitaniumWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 9.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(
                visible = showModelName,
                enter = fadeIn(tween(800, easing = FastOutSlowInEasing))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.vehicle_model),
                        color = TitaniumSilver,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.brand_slogan),
                        color = TitaniumSilver.copy(alpha = 0.68f),
                        fontSize = 10.sp,
                        letterSpacing = 2.4.sp
                    )
                }
            }
        }
    }
}
