package com.ezanvakti.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ezanvakti.app.ui.theme.EmeraldBorder
import com.ezanvakti.app.ui.theme.EmeraldCard
import com.ezanvakti.app.ui.theme.EmeraldDeep
import com.ezanvakti.app.ui.theme.EmeraldSurface
import com.ezanvakti.app.ui.theme.GoldRich
import com.ezanvakti.app.ui.theme.GoldSoft
import com.ezanvakti.app.ui.theme.IvoryWhite
import com.ezanvakti.app.ui.theme.MutedSage
import com.ezanvakti.app.ui.theme.SuccessGreen
import com.ezanvakti.app.util.CompassSensorTracker
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    province: String,
    district: String,
    qiblaBearing: Float
) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }

    val tracker = remember(context) {
        CompassSensorTracker(context) { newAzimuth ->
            azimuth = newAzimuth
        }
    }

    DisposableEffect(tracker) {
        tracker.start()
        onDispose { tracker.stop() }
    }

    val diff = ((qiblaBearing - azimuth + 540f) % 360f) - 180f
    val isAligned = abs(diff) <= 6f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldDeep)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "Kıble Pusulası",
            style = MaterialTheme.typography.headlineLarge,
            color = GoldSoft
        )
        Text(
            text = "$province · $district için Kıble açısı: ${qiblaBearing.roundToInt()}°",
            style = MaterialTheme.typography.bodyLarge,
            color = MutedSage,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(290.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 12.dp.toPx()

                // Outer dial ring
                drawCircle(
                    color = EmeraldSurface,
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = if (isAligned) SuccessGreen else GoldRich,
                    radius = radius,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Rotate dial opposite to phone heading
                rotate(degrees = -azimuth, pivot = center) {
                    for (deg in 0 until 360 step 15) {
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val inner = if (deg % 90 == 0) radius - 22.dp.toPx() else radius - 12.dp.toPx()
                        val start = Offset(
                            center.x + (inner * cos(rad)).toFloat(),
                            center.y + (inner * sin(rad)).toFloat()
                        )
                        val end = Offset(
                            center.x + (radius * cos(rad)).toFloat(),
                            center.y + (radius * sin(rad)).toFloat()
                        )
                        drawLine(
                            color = if (deg == 0) GoldRich else MutedSage.copy(alpha = 0.55f),
                            start = start,
                            end = end,
                            strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Qibla needle rotated relative to phone heading
                rotate(degrees = qiblaBearing - azimuth, pivot = center) {
                    val needlePath = Path().apply {
                        moveTo(center.x, center.y - radius + 24.dp.toPx())
                        lineTo(center.x - 16.dp.toPx(), center.y + 18.dp.toPx())
                        lineTo(center.x, center.y + 4.dp.toPx())
                        lineTo(center.x + 16.dp.toPx(), center.y + 18.dp.toPx())
                        close()
                    }
                    drawPath(
                        path = needlePath,
                        color = if (isAligned) SuccessGreen else GoldRich
                    )
                }

                drawCircle(
                    color = IvoryWhite,
                    radius = 8.dp.toPx(),
                    center = center
                )
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isAligned) SuccessGreen.copy(alpha = 0.22f) else EmeraldCard
            ),
            border = BorderStroke(1.5.dp, if (isAligned) SuccessGreen else EmeraldBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isAligned) "Kıble Yönündesiniz" else "Telefonu Yavaşça Çevirin",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isAligned) IvoryWhite else GoldSoft,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (!tracker.hasHardwareCompass)
                        "Cihazda pusula sensörü bulunamadı. Kıble açısı kuzeyden saat yönünde ${qiblaBearing.roundToInt()}° dir."
                    else
                        "Mevcut yön: ${azimuth.roundToInt()}° · Altın ok Kâbe yönünü gösterir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryWhite,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
