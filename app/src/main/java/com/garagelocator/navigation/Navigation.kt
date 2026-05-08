package com.garagelocator.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.garagelocator.MockData
import com.garagelocator.Routes
import com.garagelocator.UserSession
import com.garagelocator.ui.screens.*
import com.garagelocator.ui.theme.*

// ── Bottom Nav Items ───────────────────────────────────────────────────────────

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home     : BottomNavItem(Routes.HOME,            "Home",     Icons.Filled.Home,       Icons.Outlined.Home)
    object Map      : BottomNavItem(Routes.MAP,             "Map",      Icons.Filled.Map,        Icons.Outlined.Map)
    object Search   : BottomNavItem(Routes.SEARCH,          "Search",   Icons.Filled.Search,     Icons.Outlined.Search)
    object Bookings : BottomNavItem(Routes.BOOKING_HISTORY, "Bookings", Icons.Filled.BookOnline, Icons.Outlined.BookOnline)
    object Profile  : BottomNavItem(Routes.PROFILE,         "Profile",  Icons.Filled.Person,     Icons.Outlined.Person)
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Map,
    BottomNavItem.Search,
    BottomNavItem.Bookings,
    BottomNavItem.Profile
)

// ── Nav Host ───────────────────────────────────────────────────────────────────

@Composable
fun GarageNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController      = navController,
        startDestination   = Routes.SPLASH,
        modifier           = modifier,
        enterTransition    = { slideInHorizontally(tween(300)) { it / 2 } + fadeIn(tween(300)) },
        exitTransition     = { slideOutHorizontally(tween(300)) { -it / 2 } + fadeOut(tween(300)) },
        popEnterTransition = { slideInHorizontally(tween(300)) { -it / 2 } + fadeIn(tween(300)) },
        popExitTransition  = { slideOutHorizontally(tween(300)) { it / 2 } + fadeOut(tween(300)) }
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.ONBOARDING) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onLogin    = { navController.navigate(Routes.LOGIN) },
                onRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
                onRegister = { navController.navigate(Routes.REGISTER) },
                onBack     = { navController.popBackStack() }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
                onLogin = { navController.navigate(Routes.LOGIN) },
                onBack  = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onGarageClick       = { navController.navigate(Routes.garageDetail(it)) },
                onSearchClick       = { navController.navigate(Routes.SEARCH) },
                onMapClick          = { navController.navigate(Routes.MAP) },
                onNotificationClick = { navController.navigate(Routes.NOTIFICATIONS) }
            )
        }
        composable(Routes.MAP) {
            MapScreen(
                onGarageClick = { navController.navigate(Routes.garageDetail(it)) },
                onBack        = { navController.popBackStack() }
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onGarageClick = { navController.navigate(Routes.garageDetail(it)) },
                onBack        = { navController.popBackStack() }
            )
        }
        composable(Routes.GARAGE_DETAIL) { back ->
            val garageId = back.arguments?.getString("garageId") ?: ""
            GarageDetailScreen(
                garage = MockData.garages.find { it.id == garageId } ?: MockData.garages[0],
                onBook = { navController.navigate(Routes.booking(garageId)) },
                onChat = { navController.navigate(Routes.chat(garageId)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.BOOKING) { back ->
            val garageId = back.arguments?.getString("garageId") ?: ""
            BookingScreen(
                garage    = MockData.garages.find { it.id == garageId } ?: MockData.garages[0],
                onBack    = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Routes.BOOKING_HISTORY) {
                        popUpTo(Routes.HOME)
                    }
                }
            )
        }
        composable(Routes.CHAT) { back ->
            val chatId = back.arguments?.getString("chatId") ?: ""
            ChatScreen(
                garage = MockData.garages.find { it.id == chatId } ?: MockData.garages[0],
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onLogout         = {
                    UserSession.clear()                          // FIX: clear session on logout
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNotifications  = { navController.navigate(Routes.NOTIFICATIONS) },
                onSettings       = { navController.navigate(Routes.SETTINGS) },
                onBookings       = { navController.navigate(Routes.BOOKING_HISTORY) },
                onRegisterGarage = { navController.navigate(Routes.REGISTER_GARAGE) }
            )
        }
        composable(Routes.BOOKING_HISTORY) {
            BookingHistoryScreen(
                onBack        = { navController.popBackStack() },
                onGarageClick = { navController.navigate(Routes.garageDetail(it)) }
            )
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.REGISTER_GARAGE) {
            RegisterGarageScreen(
                onBack    = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }
        composable(Routes.MECHANIC_DASHBOARD) {
            MechanicDashboardScreen(onBack = { navController.popBackStack() })
        }
    }
}

// ── Register Screen (User Auth) ────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onLogin:           () -> Unit,
    onBack:            () -> Unit
) {
    var fullName        by remember { mutableStateOf("") }
    var email           by remember { mutableStateOf("") }
    var phone           by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible  by remember { mutableStateOf(false) }
    var agreedToTerms   by remember { mutableStateOf(false) }

    val isFormValid = fullName.isNotBlank()
            && email.isNotBlank()
            && phone.isNotBlank()
            && password.length >= 5
            && password == confirmPassword
            && agreedToTerms

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Account", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            Text(
                text       = "Join GarageLocator",
                style      = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color      = AccentOrange
            )
            Text(
                text  = "Find trusted mechanics near you",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateGray
            )

            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value         = fullName,
                onValueChange = { fullName = it },
                label         = { Text("Full Name") },
                leadingIcon   = { Icon(Icons.Filled.Person, null, tint = AccentOrange) },
                modifier      = Modifier.fillMaxWidth(),
                shape         = RoundedCornerShape(12.dp),
                singleLine    = true
            )
            OutlinedTextField(
                value           = email,
                onValueChange   = { email = it },
                label           = { Text("Email Address") },
                leadingIcon     = { Icon(Icons.Filled.Email, null, tint = AccentOrange) },
                modifier        = Modifier.fillMaxWidth(),
                shape           = RoundedCornerShape(12.dp),
                singleLine      = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            OutlinedTextField(
                value           = phone,
                onValueChange   = { phone = it },
                label           = { Text("Phone Number") },
                leadingIcon     = { Icon(Icons.Filled.Phone, null, tint = AccentOrange) },
                modifier        = Modifier.fillMaxWidth(),
                shape           = RoundedCornerShape(12.dp),
                singleLine      = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            OutlinedTextField(
                value         = password,
                onValueChange = { password = it },
                label         = { Text("Password") },
                leadingIcon   = { Icon(Icons.Filled.Lock, null, tint = AccentOrange) },
                trailingIcon  = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            null, tint = SlateGray
                        )
                    }
                },
                isError        = password.isNotBlank() && password.length < 5,
                supportingText = if (password.isNotBlank() && password.length < 5) {
                    { Text("At least 5 characters required", color = ErrorRed) }
                } else null,
                modifier             = Modifier.fillMaxWidth(),
                shape                = RoundedCornerShape(12.dp),
                singleLine           = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None
                else PasswordVisualTransformation()
            )
            OutlinedTextField(
                value         = confirmPassword,
                onValueChange = { confirmPassword = it },
                label         = { Text("Confirm Password") },
                leadingIcon   = { Icon(Icons.Filled.Lock, null, tint = AccentOrange) },
                trailingIcon  = {
                    IconButton(onClick = { confirmVisible = !confirmVisible }) {
                        Icon(
                            if (confirmVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            null, tint = SlateGray
                        )
                    }
                },
                isError        = confirmPassword.isNotBlank() && password != confirmPassword,
                supportingText = if (confirmPassword.isNotBlank() && password != confirmPassword) {
                    { Text("Passwords do not match", color = ErrorRed) }
                } else null,
                modifier             = Modifier.fillMaxWidth(),
                shape                = RoundedCornerShape(12.dp),
                singleLine           = true,
                visualTransformation = if (confirmVisible) VisualTransformation.None
                else PasswordVisualTransformation()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier          = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked         = agreedToTerms,
                    onCheckedChange = { agreedToTerms = it },
                    colors          = CheckboxDefaults.colors(checkedColor = AccentOrange)
                )
                Text(
                    "I agree to the Terms of Service and Privacy Policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateGray
                )
            }

            Button(
                onClick  = {
                    if (isFormValid) {
                        // FIX: save the user's real name/email/phone to session
                        UserSession.fullName = fullName.trim()
                        UserSession.email    = email.trim()
                        UserSession.phone    = phone.trim()
                        onRegisterSuccess()
                    }
                },
                enabled  = isFormValid,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = AccentOrange)
            ) {
                Icon(Icons.Filled.PersonAdd, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Create Account", fontWeight = FontWeight.Bold)
            }

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text("Already have an account? ", style = MaterialTheme.typography.bodySmall, color = SlateGray)
                Text(
                    "Sign In",
                    style      = MaterialTheme.typography.bodySmall,
                    color      = AccentOrange,
                    fontWeight = FontWeight.Bold,
                    modifier   = Modifier.clickable { onLogin() }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ── Bottom Bar ─────────────────────────────────────────────────────────────────

@Composable
fun GarageBottomBar(navController: NavController) {
    val backStack by navController.currentBackStackEntryAsState()
    val current   = backStack?.destination?.route

    val showOnRoutes = setOf(
        Routes.HOME, Routes.MAP, Routes.SEARCH, Routes.BOOKING_HISTORY, Routes.PROFILE
    )
    if (current !in showOnRoutes) return

    Surface(tonalElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { item ->
                val selected = current == item.route
                BottomNavButton(
                    item     = item,
                    selected = selected,
                    onClick  = {
                        if (!selected) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BottomNavButton(item: BottomNavItem, selected: Boolean, onClick: () -> Unit) {
    val icon  = if (selected) item.selectedIcon else item.unselectedIcon
    val color = if (selected) MaterialTheme.colorScheme.primary
    else          MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box {
            Icon(icon, contentDescription = item.label, tint = color, modifier = Modifier.size(24.dp))
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .align(Alignment.TopEnd)
                )
            }
        }
        Text(item.label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}