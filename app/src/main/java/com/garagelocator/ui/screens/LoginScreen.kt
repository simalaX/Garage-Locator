package com.garagelocator.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import com.garagelocator.ui.components.*
import com.garagelocator.ui.theme.*

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegister:     () -> Unit,
    onBack:         () -> Unit
) {
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var loading  by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDark, NavyLight)))
    ) {
        // Decorative circle top-right
        Box(
            modifier = Modifier
                .size(220.dp)
                .offset(x = 120.dp, y = (-50).dp)
                .clip(CircleShape)
                .background(AccentOrange.copy(alpha = 0.08f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBackIosNew, "Back", tint = Color.White)
            }

            Spacer(Modifier.height(32.dp))

            // Header icon
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(AccentOrange, AccentOrange.copy(alpha = 0.7f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.DirectionsCar,
                    null,
                    tint     = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Welcome Back",
                style      = MaterialTheme.typography.displayMedium,
                color      = Color.White,
                fontWeight = FontWeight.Black
            )
            Text(
                "Sign in to your account",
                style = MaterialTheme.typography.bodyLarge,
                color = SlateGray
            )

            Spacer(Modifier.height(40.dp))

            // Form card
            Surface(
                shape          = RoundedCornerShape(24.dp),
                color          = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                Column(
                    modifier            = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    GarageTextField(
                        value           = email,
                        onValueChange   = { email = it },
                        label           = "Email Address",
                        leadingIcon     = Icons.Filled.Email,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    GarageTextField(
                        value                = password,
                        onValueChange        = { password = it },
                        label                = "Password",
                        leadingIcon          = Icons.Filled.Lock,
                        visualTransformation = if (showPass) VisualTransformation.None
                        else PasswordVisualTransformation(),
                        trailingIcon         = {
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    if (showPass) Icons.Filled.VisibilityOff
                                    else          Icons.Filled.Visibility,
                                    null,
                                    tint = SlateGray
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {}) {
                            Text(
                                "Forgot Password?",
                                color = AccentOrange,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    GaragePrimaryButton(
                        text    = if (loading) "Signing in..." else "Sign In",
                        onClick = { loading = true; onLoginSuccess() },
                        enabled = email.isNotEmpty() && password.isNotEmpty() && !loading,
                        icon    = Icons.Filled.Login
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Divider
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
                Text(
                    "  or continue with  ",
                    color = SlateGray,
                    style = MaterialTheme.typography.labelSmall
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
            }

            Spacer(Modifier.height(16.dp))

            // Social buttons
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SocialButton("G", modifier = Modifier.weight(1f)) {}
                SocialButton("f", modifier = Modifier.weight(1f)) {}
            }

            Spacer(Modifier.height(32.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    "Don't have an account? ",
                    color = SlateGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = onRegister) {
                    Text(
                        "Register",
                        color      = AccentOrange,
                        fontWeight = FontWeight.Bold,
                        style      = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// FIX: removed the `fun OutlinedButton(...)` stub that shadowed Material3's OutlinedButton.
//      It accepted `border: Any` and an incompatible content lambda, causing the compiler
//      to route SocialButton's OutlinedButton call through it — hitting TODO() at runtime.
//      With the stub gone, Material3's OutlinedButton resolves correctly.
@Composable
fun SocialButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick  = onClick,
        modifier = modifier.height(48.dp),
        shape    = RoundedCornerShape(12.dp),
        border   = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors   = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
    ) {
        Text(label, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium)
    }
}