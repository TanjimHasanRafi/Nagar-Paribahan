package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LightGreenBg
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TransitViewModel

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationWrapper(viewModel: TransitViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    // Determine if we should show the shared passenger bottom navbar shell
    val isPassengerWorkspace = currentScreen in listOf(
        Screen.HomeDashboard,
        Screen.RouteSearch,
        Screen.Favorites,
        Screen.AccountMenu,
        Screen.MoreMenu,
        Screen.SearchResults,
        Screen.BusDetails,
        Screen.MapTracking,
        Screen.TicketPurchase,
        Screen.DigitalPayment,
        Screen.TransitPassManagement,
        Screen.Notifications,
        Screen.Feedback,
        Screen.UserProfile
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            if (isPassengerWorkspace) {
                PassengerBottomNavBar(viewModel = viewModel, activeScreen = currentScreen)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Smooth fade crossfade screen animations
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() with fadeOut() }
            ) { screenState ->
                when (screenState) {
                    Screen.Splash -> SplashScreen(viewModel)
                    Screen.Onboarding1 -> OnboardingScreen1(viewModel)
                    Screen.Onboarding2 -> OnboardingScreen2(viewModel)
                    Screen.GetStarted -> GetStartedScreen(viewModel)
                    
                    // Authentication Suite
                    Screen.Login -> LoginScreen(viewModel)
                    Screen.Register -> RegisterScreen(viewModel)
                    Screen.ForgotPassword -> ForgotPasswordScreen(viewModel)
                    Screen.CheckEmail -> CheckEmailScreen(viewModel)
                    
                    // Admin Workspace Suite
                    Screen.AdminLogin -> AdminLoginScreen(viewModel)
                    Screen.AdminDashboard -> AdminDashboardScreen(viewModel)
                    
                    // Passenger Modules
                    Screen.HomeDashboard -> HomeDashboardScreen(viewModel)
                    Screen.RouteSearch -> RouteSearchScreen(viewModel)
                    Screen.SearchResults -> SearchResultsScreen(viewModel)
                    Screen.BusDetails -> BusDetailsScreen(viewModel)
                    Screen.TicketPurchase -> TicketPurchaseScreen(viewModel)
                    Screen.DigitalPayment -> DigitalPaymentScreen(viewModel)
                    Screen.TransitPassManagement -> TransitPassManagementScreen(viewModel)
                    Screen.Favorites -> FavoritesScreen(viewModel)
                    Screen.Notifications -> NotificationsScreen(viewModel)
                    Screen.Feedback -> FeedbackScreen(viewModel)
                    Screen.UserProfile -> UserProfileScreen(viewModel)
                    Screen.AccountMenu -> UserProfileScreen(viewModel) // Maps profile content
                    
                    // Route nested sub screens directly to Admin Control shell
                    Screen.AdminUserManagement -> AdminDashboardScreen(viewModel)
                    Screen.AdminBusManagement -> AdminDashboardScreen(viewModel)
                    Screen.AdminRouteMonitoring -> AdminDashboardScreen(viewModel)
                    Screen.AdminFeedbackManagement -> AdminDashboardScreen(viewModel)
                    Screen.AdminRechargeManagement -> AdminDashboardScreen(viewModel)

                    // Live GPS Tracking locator screen
                    Screen.MapTracking -> Box(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Top Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ForestGreen)
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { viewModel.popBack() }) {
                                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text("Map Locator & Pin Selector", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                MockInteractiveMap("Real-time Transit Tracker")
                                
                                // Floating target marker for pin selection
                                val isSelectingInput by viewModel.isMapPinSelecting.collectAsState()
                                if (isSelectingInput) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(bottom = 24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationSearching,
                                            contentDescription = "Target",
                                            tint = Color.Red,
                                            modifier = Modifier.size(48.dp)
                                        )
                                    }
                                    
                                    Button(
                                        onClick = {
                                            viewModel.isMapPinSelecting.value = false
                                            viewModel.popBack()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 32.dp)
                                            .testTag("confirm_map_pin_btn"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Select This Stop Position", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Screen.MoreMenu -> MoreMenuScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun PassengerBottomNavBar(viewModel: TransitViewModel, activeScreen: Screen) {
    val items = listOf(
        NavigationItem("Favorites", Icons.Rounded.Favorite, Screen.Favorites),
        NavigationItem("Find Route", Icons.Rounded.Search, Screen.RouteSearch),
        NavigationItem("Commute", Icons.Rounded.Home, Screen.HomeDashboard),
        NavigationItem("Account", Icons.Rounded.AccountCircle, Screen.AccountMenu),
        NavigationItem("More Menu", Icons.Rounded.Menu, Screen.MoreMenu)
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shadowElevation = 8.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (item in items) {
                val isSelected = activeScreen == item.screen
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { viewModel.navigateTo(item.screen) }
                        .testTag("nav_btn_${item.label.replace(" ", "_").lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) LightGreenBg else Color.Transparent)
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isSelected) ForestGreen else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)
