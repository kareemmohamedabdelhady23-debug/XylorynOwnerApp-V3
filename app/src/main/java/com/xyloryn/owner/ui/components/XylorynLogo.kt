package com.xyloryn.owner.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xyloryn.owner.ui.theme.BloodRed
import com.xyloryn.owner.ui.theme.DarkCrimson
import com.xyloryn.owner.ui.theme.TitaniumSilver
import com.xyloryn.owner.ui.theme.TitaniumWhite

/**
 * Brand-new V3 XYLORYN Tri-Rotor Precision Crest & Monolithic X-Blade logo.
 * Expresses 3-Rotor Wankel engineering precision, calm control, and power.
 */
@Composable
fun XylorynEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    redIllumination: Float = 0.35f,
    lightSweep: Float = -1f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Calm radial Blood Red aura behind crest
        if (redIllumination > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BloodRed.copy(alpha = 0.38f * redIllumination),
                        DarkCrimson.copy(alpha = 0.16f * redIllumination),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.52f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
        }

        // Reuleaux-inspired Tri-Rotor Precision Crest
        val crestPath = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            quadraticTo(w * 0.86f, h * 0.28f, w * 0.88f, h * 0.72f)
            quadraticTo(w * 0.50f, h * 0.94f, w * 0.12f, h * 0.72f)
            quadraticTo(w * 0.14f, h * 0.28f, w * 0.50f, h * 0.08f)
            close()
        }

        val crestBrush = Brush.linearGradient(
            colors = listOf(
                TitaniumWhite.copy(alpha = 0.85f),
                TitaniumSilver,
                Color(0xFF565C64),
                TitaniumSilver.copy(alpha = 0.9f)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        drawPath(
            path = crestPath,
            brush = crestBrush,
            style = Stroke(
                width = w * 0.042f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Precision Monolithic X-Blades
        val xBlades = Path().apply {
            moveTo(w * 0.26f, h * 0.32f)
            lineTo(w * 0.41f, h * 0.32f)
            lineTo(w * 0.50f, h * 0.45f)
            lineTo(w * 0.59f, h * 0.32f)
            lineTo(w * 0.74f, h * 0.32f)
            lineTo(w * 0.56f, h * 0.52f)
            lineTo(w * 0.74f, h * 0.72f)
            lineTo(w * 0.59f, h * 0.72f)
            lineTo(w * 0.50f, h * 0.59f)
            lineTo(w * 0.41f, h * 0.72f)
            lineTo(w * 0.26f, h * 0.72f)
            lineTo(w * 0.44f, h * 0.52f)
            close()
        }

        val bladeBrush = Brush.linearGradient(
            colors = listOf(
                TitaniumWhite,
                Color(0xFFC4CAD1),
                TitaniumSilver,
                Color(0xFF646B73),
                TitaniumWhite.copy(alpha = 0.9f)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
        drawPath(path = xBlades, brush = bladeBrush)

        // Subtle red light sweep during splash reveal
        if (lightSweep in 0f..1f) {
            val sweepX = w * lightSweep
            val sweepBrush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    BloodRed.copy(alpha = 0.65f),
                    TitaniumWhite.copy(alpha = 0.45f),
                    BloodRed.copy(alpha = 0.65f),
                    Color.Transparent
                ),
                start = Offset(sweepX - w * 0.20f, 0f),
                end = Offset(sweepX + w * 0.20f, h)
            )
            drawPath(path = xBlades, brush = sweepBrush)
        }

        // Blood Red Rotary Apex Core
        val corePath = Path().apply {
            moveTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.55f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.60f)
            lineTo(w * 0.45f, h * 0.52f)
            close()
        }
        drawPath(
            path = corePath,
            color = BloodRed.copy(alpha = (0.45f + 0.55f * redIllumination).coerceIn(0f, 1f))
        )
    }
}

@Composable
fun XylorynWordmark(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 28.dp,
    fontSize: TextUnit = 15.sp,
    redIllumination: Float = 0.35f
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        XylorynEmblem(size = emblemSize, redIllumination = redIllumination)
        Text(
            text = "XYLORYN",
            color = TitaniumWhite,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 4.5.sp
        )
    }
}
