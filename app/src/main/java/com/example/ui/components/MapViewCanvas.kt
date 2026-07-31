package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MapViewCanvas(
    stageIndex: Int, // 0: Placed, 1: Preparing, 2: On The Way, 3: Delivered
    modifier: Modifier = Modifier
) {
    // Pulse animation for driver pulse ring
    val infiniteTransition = rememberInfiniteTransition(label = "map_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val bikeDriveProgress by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drive"
    )

    // Calculate effective driver position ratio along route
    val driverRatio = when (stageIndex) {
        0 -> 0.05f
        1 -> 0.10f
        2 -> bikeDriveProgress
        3 -> 0.95f
        else -> 0.10f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFEAEFF2))
            .testTag("map_view_canvas")
    ) {
        // Canvas drawing roads, river, route
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Background blocks
            drawRect(color = Color(0xFFE4ECEF))

            // Park green block
            drawPath(
                path = Path().apply {
                    moveTo(w * 0.05f, h * 0.1f)
                    lineTo(w * 0.35f, h * 0.05f)
                    lineTo(w * 0.40f, h * 0.35f)
                    lineTo(w * 0.08f, h * 0.40f)
                    close()
                },
                color = Color(0xFFD4E1D1)
            )

            // Secondary Roads (Light Gray)
            val roadWidth = 14f
            val roadColor = Color.White

            // Grid roads horizontal
            drawLine(roadColor, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = roadWidth)
            drawLine(roadColor, Offset(0f, h * 0.55f), Offset(w, h * 0.55f), strokeWidth = roadWidth)
            drawLine(roadColor, Offset(0f, h * 0.80f), Offset(w, h * 0.80f), strokeWidth = roadWidth)

            // Grid roads vertical
            drawLine(roadColor, Offset(w * 0.20f, 0f), Offset(w * 0.20f, h), strokeWidth = roadWidth)
            drawLine(roadColor, Offset(w * 0.50f, 0f), Offset(w * 0.50f, h), strokeWidth = roadWidth)
            drawLine(roadColor, Offset(w * 0.80f, 0f), Offset(w * 0.80f, h), strokeWidth = roadWidth)

            // Route Points: Restaurant (0.2, 0.75) -> Waypoint 1 (0.5, 0.75) -> Waypoint 2 (0.5, 0.25) -> Home (0.8, 0.25)
            val restPt = Offset(w * 0.20f, h * 0.75f)
            val way1Pt = Offset(w * 0.50f, h * 0.75f)
            val way2Pt = Offset(w * 0.50f, h * 0.25f)
            val homePt = Offset(w * 0.80f, h * 0.25f)

            val routePath = Path().apply {
                moveTo(restPt.x, restPt.y)
                lineTo(way1Pt.x, way1Pt.y)
                lineTo(way2Pt.x, way2Pt.y)
                lineTo(homePt.x, homePt.y)
            }

            // Draw shadow route background line
            drawPath(
                path = routePath,
                color = Color(0xFF37474F).copy(alpha = 0.2f),
                style = Stroke(width = 24f, cap = StrokeCap.Round)
            )

            // Draw active highlighted route line (Orange Gradient)
            drawPath(
                path = routePath,
                color = Color(0xFFFF5722),
                style = Stroke(
                    width = 12f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
                )
            )

            // Compute Driver Position along segments
            val totalSeg1 = way1Pt.x - restPt.x // 0.3w
            val totalSeg2 = restPt.y - way2Pt.y // 0.5h
            val totalSeg3 = homePt.x - way2Pt.x // 0.3w
            val totalDist = totalSeg1 + totalSeg2 + totalSeg3

            val currentDist = driverRatio * totalDist

            val driverPos = when {
                currentDist <= totalSeg1 -> {
                    Offset(restPt.x + currentDist, restPt.y)
                }
                currentDist <= (totalSeg1 + totalSeg2) -> {
                    val rem = currentDist - totalSeg1
                    Offset(way1Pt.x, way1Pt.y - rem)
                }
                else -> {
                    val rem = currentDist - totalSeg1 - totalSeg2
                    Offset(way2Pt.x + rem, way2Pt.y)
                }
            }

            // Draw Pulse Ring around Driver Marker if active
            if (stageIndex == 2) {
                drawCircle(
                    color = Color(0xFFFF5722).copy(alpha = (1f - pulseProgress).coerceAtLeast(0f)),
                    radius = 20f + pulseProgress * 40f,
                    center = driverPos
                )
            }

            // Draw Driver Point Halo
            drawCircle(color = Color.White, radius = 22f, center = driverPos)
            drawCircle(color = Color(0xFFFF5722), radius = 16f, center = driverPos)
        }

        // Overlay Pin UI Elements on Top of Canvas
        // Restaurant Pin at (20%, 75%)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 32.dp, bottom = 28.dp)
        ) {
            Surface(
                color = Color(0xFF1E88E5),
                shape = CircleShape,
                shadowElevation = 6.dp,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "Restaurant Pin",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Delivery Destination Pin at (80%, 25%)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 36.dp, top = 28.dp)
        ) {
            Surface(
                color = Color(0xFF43A047),
                shape = CircleShape,
                shadowElevation = 6.dp,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home Pin",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Live Speed / GPS Badge at Top Left
        Card(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (stageIndex == 2) Color(0xFF4CAF50) else Color(0xFFFF9800))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (stageIndex == 2) "LIVE GPS • 32 km/h" else "GPS CONNECTED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}
