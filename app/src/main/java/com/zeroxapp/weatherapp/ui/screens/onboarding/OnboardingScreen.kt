package com.zeroxapp.weatherapp.ui.screens.onboarding

import android.Manifest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.zeroxapp.weatherapp.ui.components.GlassCard
import kotlinx.coroutines.delay

private data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val scene: OnboardingScene,
    val colors: List<Color>
)

private enum class OnboardingScene {
    Sunrise, WeatherCards, SmartLocation, MorphingSky
}

private val onboardingPages = listOf(
    OnboardingPage(
        title = "Welcome to SkyCast",
        subtitle = "Experience weather like never before with immersive animations and accurate forecasts.",
        scene = OnboardingScene.Sunrise,
        colors = listOf(Color(0xFFFFA94D), Color(0xFFFDE68A), Color(0xFF38BDF8))
    ),
    OnboardingPage(
        title = "Real-Time Weather",
        subtitle = "Get live weather updates, hourly forecasts, and 7-day predictions.",
        scene = OnboardingScene.WeatherCards,
        colors = listOf(Color(0xFF0EA5E9), Color(0xFF475569), Color(0xFFE0F2FE))
    ),
    OnboardingPage(
        title = "Smart Location",
        subtitle = "Automatically detect your location or search any city in the world.",
        scene = OnboardingScene.SmartLocation,
        colors = listOf(Color(0xFF0F172A), Color(0xFF2563EB), Color(0xFF22D3EE))
    ),
    OnboardingPage(
        title = "Ready to Explore",
        subtitle = "Enjoy a premium weather experience with dynamic backgrounds and glassmorphism UI.",
        scene = OnboardingScene.MorphingSky,
        colors = listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF020617))
    )
)

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun OnboardingScreen(
    onFinished: (loadCurrentLocation: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val permissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    var pageIndex by remember { mutableIntStateOf(0) }
    var requestedPermission by remember { mutableStateOf(false) }
    var permissionMessageVisible by remember { mutableStateOf(false) }
    val page = onboardingPages[pageIndex]

    LaunchedEffect(requestedPermission, permissionState.status) {
        if (requestedPermission && permissionState.status.isGranted) {
            requestedPermission = false
            onFinished(true)
        } else if (permissionState.status is PermissionStatus.Denied) {
            permissionMessageVisible = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(page.colors))
    ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                (fadeIn(tween(450)) + scaleIn(initialScale = 0.96f)) togetherWith
                    (fadeOut(tween(280)) + scaleOut(targetScale = 1.03f)) using
                    SizeTransform(clip = false)
            },
            label = "onboarding-page"
        ) { currentPage ->
            OnboardingPageContent(
                page = currentPage,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            DotIndicators(
                selectedIndex = pageIndex,
                count = onboardingPages.size
            )
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = page.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    if (pageIndex < onboardingPages.lastIndex) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onFinished(false)
                                }
                            ) {
                                Text("Skip", color = Color.White)
                            }
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    pageIndex = (pageIndex + 1).coerceAtMost(onboardingPages.lastIndex)
                                }
                            ) {
                                Text("Next")
                                Spacer(Modifier.size(8.dp))
                                Icon(Icons.Rounded.ArrowForward, contentDescription = null)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (permissionState.status.isGranted) {
                                        onFinished(true)
                                    } else {
                                        requestedPermission = true
                                        permissionMessageVisible = false
                                        permissionState.launchPermissionRequest()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Get Started")
                                Spacer(Modifier.size(8.dp))
                                Icon(Icons.Rounded.Check, contentDescription = null)
                            }
                            AnimatedVisibility(visible = permissionMessageVisible) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Location permission is required so SkyCast can show weather for your current place.",
                                        color = Color.White.copy(alpha = 0.76f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                    TextButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onFinished(false)
                                        }
                                    ) {
                                        Text(
                                            text = "Continue without Location",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.padding(horizontal = 20.dp, vertical = 56.dp)) {
        val animationHeight = if (maxHeight < 680.dp) 250.dp else 360.dp
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "SkyCast",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(Modifier.height(28.dp))
            OnboardingAnimation(
                scene = page.scene,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(animationHeight)
            )
        }
    }
}

@Composable
private fun DotIndicators(selectedIndex: Int, count: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { index ->
            val width = if (index == selectedIndex) 28.dp else 9.dp
            Box(
                modifier = Modifier
                    .height(9.dp)
                    .size(width = width, height = 9.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (index == selectedIndex) 0.95f else 0.35f))
            )
        }
    }
}

@Composable
private fun OnboardingAnimation(scene: OnboardingScene, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "onboarding-animation")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "phase"
    )

    Canvas(modifier) {
        val width = size.width
        val height = size.height
        when (scene) {
            OnboardingScene.Sunrise -> {
                drawCircle(Color(0xFFFDE68A), height * 0.13f, Offset(width * 0.5f, height * (0.62f - phase * 0.28f)))
                val mountain = Path().apply {
                    moveTo(0f, height * 0.78f)
                    lineTo(width * 0.25f, height * 0.42f)
                    lineTo(width * 0.48f, height * 0.76f)
                    lineTo(width * 0.68f, height * 0.36f)
                    lineTo(width, height * 0.78f)
                    close()
                }
                drawPath(mountain, Color.White.copy(alpha = 0.28f))
                repeat(3) { index ->
                    drawOval(
                        color = Color.White.copy(alpha = 0.46f),
                        topLeft = Offset(width * ((phase + index * 0.22f) % 1f) - 90f, height * (0.18f + index * 0.14f)),
                        size = Size(width * 0.42f, height * 0.12f)
                    )
                }
            }
            OnboardingScene.WeatherCards -> {
                repeat(3) { index ->
                    val x = width * (0.12f + index * 0.26f)
                    val y = height * (0.18f + index * 0.08f) + phase * 24f
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.24f),
                        topLeft = Offset(x, y),
                        size = Size(width * 0.24f, height * 0.38f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(26f, 26f)
                    )
                    drawCircle(Color(0xFFFDE68A).copy(alpha = 0.88f), 22f, Offset(x + 54f, y + 58f))
                    repeat(8) { drop ->
                        drawLine(
                            Color.White.copy(alpha = 0.5f),
                            Offset(x + 24f + drop * 14f, y + 110f),
                            Offset(x + 12f + drop * 14f, y + 148f + phase * 28f),
                            strokeWidth = 3f
                        )
                    }
                }
            }
            OnboardingScene.SmartLocation -> {
                val center = Offset(width * 0.5f, height * 0.48f)
                repeat(4) { index ->
                    drawCircle(
                        color = Color.White.copy(alpha = 0.18f - index * 0.03f),
                        radius = height * (0.12f + index * 0.08f + phase * 0.05f),
                        center = center
                    )
                }
                drawCircle(Color(0xFF22D3EE), height * 0.11f, center)
                drawCircle(Color.White, height * 0.038f, center)
                repeat(5) { index ->
                    drawCircle(
                        Color(0xFFFDE68A).copy(alpha = 0.85f),
                        8f,
                        Offset(width * (0.16f + index * 0.17f), height * (0.26f + ((index % 2) * 0.34f)) + phase * 14f)
                    )
                }
            }
            OnboardingScene.MorphingSky -> {
                drawRect(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF38BDF8).copy(alpha = 1f - phase * 0.25f),
                            Color(0xFFA855F7).copy(alpha = 0.68f),
                            Color(0xFF020617).copy(alpha = 0.9f)
                        )
                    )
                )
                drawCircle(Color(0xFFFDE68A).copy(alpha = 1f - phase * 0.4f), height * 0.09f, Offset(width * 0.25f, height * 0.25f))
                drawCircle(Color(0xFFE0F2FE).copy(alpha = phase), height * 0.07f, Offset(width * 0.74f, height * 0.23f))
                repeat(18) { index ->
                    drawCircle(
                        color = Color.White.copy(alpha = phase * 0.7f),
                        radius = (index % 3 + 2).toFloat(),
                        center = Offset((index * 71 % width.toInt()).toFloat(), (index * 47 % height.toInt()).toFloat())
                    )
                }
                repeat(24) { index ->
                    val x = (index * 53 % width.toInt()).toFloat()
                    val y = height * 0.42f + (index * 29 % (height * 0.45f).toInt()).toFloat()
                    drawLine(Color.White.copy(alpha = phase * 0.3f), Offset(x, y), Offset(x - 14f, y + 46f), strokeWidth = 2f)
                }
            }
        }
    }
}
