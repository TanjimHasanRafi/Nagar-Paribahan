package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.LightGreenBg
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.TransitViewModel

@Composable
fun SplashScreen(viewModel: TransitViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ForestGreen, Color(0xFF072416))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Drawn Logo representing Bus and Smart Commuting structures
            LogoVisual()

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Nagar Paribahan",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Text(
                text = "Smart Public Transportation",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }

        // Action Trigger
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .clickable { viewModel.navigateTo(Screen.Onboarding1) }
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .testTag("splash_continue")
        ) {
            Text(
                text = "Enter App",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun OnboardingScreen1(viewModel: TransitViewModel) {
    OnboardBaseLayout(
        title = "Effortless & Reliable",
        subtitle = "Bus Tracking",
        description = "Welcome to our dedicated bus tracking app! Experience the convenience of real-time bus tracking at your fingertips.",
        step = 1,
        onNext = { viewModel.navigateTo(Screen.Onboarding2) },
        onSkip = { viewModel.navigateTo(Screen.GetStarted) }
    )
}

@Composable
fun OnboardingScreen2(viewModel: TransitViewModel) {
    OnboardBaseLayout(
        title = "Digital Wallet System",
        subtitle = "Within The App",
        description = "Our integrated digital wallet system will make your bus ride easier. No more scrambling to find proper paper changes.",
        step = 2,
        onNext = { viewModel.navigateTo(Screen.GetStarted) },
        onSkip = { viewModel.navigateTo(Screen.GetStarted) }
    )
}

@Composable
fun GetStartedScreen(viewModel: TransitViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 48.dp)
        ) {
            // Header back
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Nagar Paribahan",
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            // Main Brand Display
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LogoVisual(tintColor = ForestGreen)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Nagar Paribahan",
                    color = Color.Black,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Move with Safety",
                    color = ForestGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Bottom CTA
            Button(
                onClick = { viewModel.navigateTo(Screen.Login) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("get_started_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Get Started",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun OnboardBaseLayout(
    title: String,
    subtitle: String,
    description: String,
    step: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top skips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nagar Paribahan",
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Skip",
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable { onSkip() }
                        .padding(8.dp)
                        .testTag("skip_onboarding")
                )
            }

            // Middle Artwork
            OnboardingArtwork(step)

            // Text Info
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    fontSize = 24.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = subtitle,
                    fontSize = 24.sp,
                    color = ForestGreen,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Step Indicator & Circle Progress Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Step Dots
                Row {
                    repeat(3) { dIdx ->
                        val isActive = (dIdx + 1) == step
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(width = if (isActive) 24.dp else 8.dp, height = 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isActive) ForestGreen else Color.LightGray)
                        )
                    }
                }

                // Next Circular Icon FAB
                FilledIconButton(
                    onClick = onNext,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = ForestGreen),
                    modifier = Modifier
                        .size(56.dp)
                        .testTag("onboarding_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Next",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun LogoVisual(tintColor: Color = Color.White) {
    Canvas(modifier = Modifier.size(100.dp)) {
        // Draw some building silhouettes represent metro commute
        drawRect(
            color = tintColor.copy(alpha = 0.4f),
            topLeft = androidx.compose.ui.geometry.Offset(x = size.width * 0.45f, y = size.height * 0.3f),
            size = androidx.compose.ui.geometry.Size(width = size.width * 0.25f, height = size.height * 0.5f)
        )
        drawRect(
            color = tintColor,
            topLeft = androidx.compose.ui.geometry.Offset(x = size.width * 0.60f, y = size.height * 0.2f),
            size = androidx.compose.ui.geometry.Size(width = size.width * 0.22f, height = size.height * 0.6f)
        )
        // Some small windows on the logo building
        drawCircle(
            color = Color.White,
            radius = 3.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x = size.width * 0.71f, y = size.height * 0.35f)
        )
        drawCircle(
            color = Color.White,
            radius = 3.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x = size.width * 0.71f, y = size.height * 0.55f)
        )

        // Draw a highway loop road
        drawArc(
            color = tintColor,
            startAngle = 180f,
            sweepAngle = -180f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(x = size.width * 0.1f, y = size.height * 0.65f),
            size = androidx.compose.ui.geometry.Size(width = size.width * 0.8f, height = size.height * 0.25f),
            style = Stroke(width = 4.dp.toPx())
        )

        // Draw a small bus outline inside the road area
        drawRoundRect(
            color = tintColor,
            topLeft = androidx.compose.ui.geometry.Offset(x = size.width * 0.2f, y = size.height * 0.5f),
            size = androidx.compose.ui.geometry.Size(width = size.width * 0.25f, height = size.height * 0.18f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )
        // Bus tires
        drawCircle(
            color = tintColor,
            radius = 4.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x = size.width * 0.26f, y = size.height * 0.69f)
        )
        drawCircle(
            color = tintColor,
            radius = 4.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x = size.width * 0.39f, y = size.height * 0.69f)
        )
    }
}

@Composable
fun OnboardingArtwork(step: Int) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(16.dp)
    ) {
        val w = size.width
        val h = size.height

        // Circle background accent
        drawCircle(
            color = LightGreenBg,
            radius = h * 0.45f,
            center = androidx.compose.ui.geometry.Offset(w / 2f, h / 2f)
        )

        if (step == 1) {
            // Draw a styled bus stand structure
            // Pillar
            drawRect(
                color = ForestGreen,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.2f),
                size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.08f)
            )
            // Bench
            drawRect(
                color = Color.DarkGray,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.58f),
                size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.05f)
            )
            // Two passengers waiting (abstract stick figures or nice geometries)
            drawCircle(
                color = ForestGreen,
                radius = 12.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(w * 0.42f, h * 0.42f)
            )
            drawRect(
                color = ForestGreen,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.39f, h * 0.49f),
                size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 16.dp.toPx())
            )

            drawCircle(
                color = Color(0xFF268D5D),
                radius = 12.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(w * 0.55f, h * 0.42f)
            )
            drawRect(
                color = Color(0xFF268D5D),
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.52f, h * 0.49f),
                size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 16.dp.toPx())
            )

            // Bus stop sign
            drawRect(
                color = Color.Black,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.3f),
                size = androidx.compose.ui.geometry.Size(4.dp.toPx(), h * 0.5f)
            )
            drawCircle(
                color = ForestGreen,
                radius = 16.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.3f)
            )
        } else {
            // Draw a digital smartphone outline and cards floating around
            drawRoundRect(
                color = Color.DarkGray,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.15f),
                size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.7f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )

            // Draw transit card floating
            drawRoundRect(
                color = ForestGreen,
                topLeft = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.38f),
                size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.22f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Coin or money icons floating
            drawCircle(
                color = Color(0xFFFFB03A),
                radius = 14.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.35f)
            )
            drawCircle(
                color = Color(0xFFFFB03A),
                radius = 10.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(w * 0.68f, h * 0.55f)
            )
        }
    }
}
