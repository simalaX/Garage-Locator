package com.garagelocator.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingPage(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val accent: Color
)

private val pages = listOf(
    OnboardingPage(
        icon     = Icons.Filled.LocationOn,
        title    = "Find Nearby Garages",
        subtitle = "GPS-powered discovery of certified mechanics near you in real time.",
        accent   = AccentOrange
    ),
    OnboardingPage(
        icon     = Icons.Filled.Shield,
        title    = "Verified & Secure",
        subtitle = "Every mechanic is ID-verified. Your data is encrypted end-to-end.",
        accent   = SuccessGreen
    ),
    OnboardingPage(
        icon     = Icons.Filled.Chat,
        title    = "Book & Communicate",
        subtitle = "Book a slot instantly and chat directly with your mechanic securely.",
        accent   = GoldAccent
    ),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            // FIX: NavyDeep/NavyMid don't exist → use NavyDark/NavyLight from Color.kt
            .background(Brush.verticalGradient(listOf(NavyDark, NavyLight)))
    ) {
        // Background decorative blob
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-60).dp, y = (-60).dp)
                .clip(CircleShape)
                .background(AccentOrange.copy(alpha = 0.07f))
        )

        Column(
            modifier            = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))

            // Pager
            HorizontalPager(
                state    = pager,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardingPageContent(page = pages[page])
            }

            // Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier              = Modifier.padding(16.dp)
            ) {
                pages.indices.forEach { i ->
                    val selected = pager.currentPage == i
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (selected) 28.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) AccentOrange else SlateGray)
                            .animateContentSize()
                    )
                }
            }

            // Buttons
            // FIX: use fully named arguments to avoid mixing positional/named argument errors
            Column(
                modifier            = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GaragePrimaryButton(
                    text    = "Create Account",
                    onClick = onRegister,
                    icon    = Icons.Filled.PersonAdd
                )
                GarageSecondaryButton(
                    text    = "Sign In",
                    onClick = onLogin,
                    icon    = Icons.Filled.Login
                )
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier            = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier         = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(page.accent.copy(alpha = 0.25f), Color.Transparent)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier         = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(page.accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = page.icon,
                    contentDescription = null,
                    tint               = page.accent,
                    modifier           = Modifier.size(52.dp)
                )
            }
        }

        Spacer(Modifier.height(36.dp))

        Text(
            text       = page.title,
            style      = MaterialTheme.typography.displayMedium,
            color      = Color.White,
            fontWeight = FontWeight.Black,
            textAlign  = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text       = page.subtitle,
            style      = MaterialTheme.typography.bodyLarge,
            // FIX: SlateLight doesn't exist → use SlateGray from Color.kt
            color      = SlateGray,
            textAlign  = TextAlign.Center,
            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
        )
    }
}