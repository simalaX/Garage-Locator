package com.garagelocator.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.garagelocator.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2200)
        onFinished()
    }

    val scale by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue  = 0.95f, targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label         = "scale"
    )

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(200); visible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    // FIX: NavyMid → NavyLight, NavyDeep → NavyDark (Theme.kt has no NavyMid/NavyDeep)
                    colors  = listOf(NavyLight, NavyDark),
                    center  = Offset(0.5f, 0.4f),
                    radius  = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative rings
        repeat(3) { i ->
            Box(
                modifier = Modifier
                    .size((160 + i * 80).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.03f - i * 0.005f))
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter   = scaleIn(tween(600)) + fadeIn(tween(600))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(
                            // FIX: AccentOrangeD → AccentOrange (no dark variant in Theme.kt)
                            Brush.linearGradient(listOf(AccentOrange, AccentOrange))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.DirectionsCar,
                        contentDescription = null,
                        tint     = Color.White,
                        modifier = Modifier.size(52.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "GARAGE",
                        style         = MaterialTheme.typography.displayLarge,
                        color         = Color.White,
                        fontWeight    = FontWeight.Black,
                        letterSpacing = 6.sp
                    )
                    Text(
                        "LOCATOR",
                        style         = MaterialTheme.typography.headlineLarge,
                        color         = AccentOrange,
                        fontWeight    = FontWeight.ExtraBold,
                        letterSpacing = 8.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Secure · Fast · Verified",
                        style = MaterialTheme.typography.bodyMedium,
                        // FIX: SlateLight → SlateGray (Theme.kt has no SlateLight variant)
                        color = SlateGray
                    )
                }

                Spacer(Modifier.height(24.dp))

                CircularProgressIndicator(
                    color       = AccentOrange,
                    modifier    = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp
                )
            }
        }
    }
}