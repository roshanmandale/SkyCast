package com.zeroxapp.weatherapp.ui.screens.home

import android.Manifest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.EaseInOutCirc
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.gson.Gson
import com.zeroxapp.weatherapp.domain.model.DailyForecast
import com.zeroxapp.weatherapp.domain.model.HourlyForecast
import com.zeroxapp.weatherapp.domain.model.Weather
import com.zeroxapp.weatherapp.ui.components.AnimatedWeatherBackground
import com.zeroxapp.weatherapp.ui.components.FloatingSearchBar
import com.zeroxapp.weatherapp.ui.components.GlassCard
import com.zeroxapp.weatherapp.ui.components.LoadingView
import com.zeroxapp.weatherapp.ui.components.MetricTile
import com.zeroxapp.weatherapp.ui.viewmodel.WeatherUiState
import com.zeroxapp.weatherapp.utils.formatOneDecimal
import com.zeroxapp.weatherapp.utils.formatWeatherTime
import com.zeroxapp.weatherapp.utils.weatherBackgroundFor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: WeatherUiState,
    onSearchChange: (String) -> Unit,
    onSearch: () -> Unit,
    onCityClick: (String) -> Unit,
    onRefresh: () -> Unit,
    onLocationWeather: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    LaunchedEffect(locationPermission.status.isGranted, state.weather, state.isLoading) {
        if (state.settings.onboardingCompleted && locationPermission.status.isGranted && state.weather == null && !state.isLoading) {
            onLocationWeather()
        }
    }

    AnimatedWeatherBackground(background = weatherBackgroundFor(state.weather), modifier = modifier) {
        Box(Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                AnimatedContent(targetState = state.isLoading to state.weather, label = "home-content") { (loading, weather) ->
                    when {
                        loading -> LoadingView(Modifier.fillMaxSize())
                        weather == null -> LocationRequiredView(
                            message = state.errorMessage,
                            onEnableLocation = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (locationPermission.status.isGranted) onLocationWeather() else locationPermission.launchPermissionRequest()
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp)
                        )
                        else -> WeatherFeed(
                            weather = weather,
                            state = state,
                            onSearchChange = onSearchChange,
                            onSearch = onSearch,
                            onCityClick = onCityClick,
                            onRefresh = onRefresh,
                            onLocationClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (locationPermission.status.isGranted) onLocationWeather() else locationPermission.launchPermissionRequest()
                            },
                            onSettingsClick = onSettingsClick
                        )
                    }
                }
            }
            SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

@Composable
private fun LocationRequiredView(
    message: String?,
    onEnableLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                Text("Use Location Services", style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                Text(
                    text = message ?: "SkyCast requires your coordinates to provide a local and immersive weather dashboard.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onEnableLocation,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f), contentColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Enable Location", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun WeatherFeed(
    weather: Weather,
    state: WeatherUiState,
    onSearchChange: (String) -> Unit,
    onSearch: () -> Unit,
    onCityClick: (String) -> Unit,
    onRefresh: () -> Unit,
    onLocationClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            HeroSection(
                weather = weather,
                unit = state.settings.temperatureUnit.symbol,
                onSettingsClick = onSettingsClick,
                onSearchClick = onSearch
            )
        }

        item {
            WeatherAlertCard(weather)
        }

        item {
            HourlyForecastCard(hourly = weather.hourly, unit = state.settings.temperatureUnit.symbol)
        }

        item {
            PrecipitationCard(hourly = weather.hourly)
        }

        item {
            SevenDayForecastCard(daily = weather.daily, unit = state.settings.temperatureUnit.symbol)
        }

        item {
            RadarCard(weather)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                AqiCard(weather.airQualityIndex, Modifier.weight(1f))
                UvCard(weather.uvIndex, Modifier.weight(1f))
            }
        }

        item {
            MetricsGrid(weather = weather, unit = state.settings.temperatureUnit.symbol, windUnit = state.settings.temperatureUnit.windUnit)
        }

        item {
            SunMoonSection(weather)
        }

        item {
            ActivitySuggestionCard(weather)
        }

        item {
            FloatingSearchBar(
                query = state.searchQuery,
                recentSearches = state.settings.recentSearches,
                onQueryChange = onSearchChange,
                onSearch = onSearch,
                onRecentClick = onCityClick,
                onLocationClick = onLocationClick,
                onRefreshClick = onRefresh
            )
        }

        item {
            QuickSettingsCard(
                unit = state.settings.temperatureUnit.symbol,
                theme = state.settings.themeMode.name,
                onSettingsClick = onSettingsClick,
                onRefresh = onRefresh
            )
        }

        item {
            AnimatedVisibility(visible = state.isOffline) {
                GlassCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFFFD54F))
                        Text("Offline mode: showing last saved forecast", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSection(
    weather: Weather,
    unit: String,
    onSettingsClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "hero-float")
    val float by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(3500), RepeatMode.Reverse),
        label = "float"
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(24.dp))
                    Text("${weather.city}, ${weather.country}", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text(formatWeatherDate(weather.measuredAt), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.72f), fontWeight = FontWeight.Medium)
            }
            Row {
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            HeroLandscape(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "${weather.temperature}\u00B0",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 98.sp,
                        lineHeight = 90.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White
                )
                Text(weather.description, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text("Feels like ${weather.feelsLike}\u00B0$unit", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.82f))
                Text(
                    text = "H: ${weather.daily.firstOrNull()?.high ?: weather.temperature}\u00B0  L: ${weather.daily.firstOrNull()?.low ?: weather.temperature}\u00B0",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.75f),
                    fontWeight = FontWeight.SemiBold
                )
            }
            AsyncImage(
                model = weather.iconUrl,
                contentDescription = weather.description,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = (20 + float).dp)
                    .size(150.dp)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Capsule("AQI ${weather.airQualityIndex ?: "--"}", aqiLabel(weather.airQualityIndex))
            Capsule("${weather.chanceOfRain}% rain", "${weather.precipitationMm.formatOneDecimal()} mm")
        }
    }
}

@Composable
private fun HeroLandscape(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "landscape")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(6000), RepeatMode.Reverse),
        label = "shimmer"
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color.White.copy(alpha = 0.15f), Color.Transparent),
                center = Offset(w * 0.75f, h * 0.20f),
                radius = h * 0.95f
            ),
            topLeft = Offset(w * 0.05f, -h * 0.10f),
            size = Size(w * 1.05f, h * 0.90f)
        )
        val farHills = Path().apply {
            moveTo(0f, h * 0.58f)
            cubicTo(w * 0.18f, h * 0.40f, w * 0.36f, h * 0.64f, w * 0.54f, h * 0.46f)
            cubicTo(w * 0.72f, h * 0.30f, w * 0.86f, h * 0.56f, w, h * 0.42f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farHills, Color.White.copy(alpha = 0.10f))
        val meadow = Path().apply {
            moveTo(0f, h * 0.76f)
            cubicTo(w * 0.28f, h * 0.68f, w * 0.44f, h * 0.84f, w * 0.66f, h * 0.70f)
            cubicTo(w * 0.84f, h * 0.58f, w * 0.94f, h * 0.70f, w, h * 0.62f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(meadow, Brush.verticalGradient(listOf(Color(0xFF82D989).copy(alpha = 0.35f), Color(0xFF2E9B8E).copy(alpha = 0.30f))))
        drawOval(
            color = Color.White.copy(alpha = 0.12f + shimmer * 0.04f),
            topLeft = Offset(w * 0.12f, h * 0.76f),
            size = Size(w * 0.76f, h * 0.12f)
        )

        val personX = w * 0.70f
        val personY = h * 0.62f
        drawCircle(Color(0xFF17405F), 7f, Offset(personX, personY - 42f))
        drawLine(Color(0xFFFFD166), Offset(personX, personY - 32f), Offset(personX + 24f, personY + 14f), strokeWidth = 12f, cap = StrokeCap.Round)
        drawLine(Color(0xFF2B6D8A), Offset(personX + 10f, personY + 15f), Offset(personX - 6f, personY + 58f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(Color(0xFF2B6D8A), Offset(personX + 14f, personY + 15f), Offset(personX + 34f, personY + 58f), strokeWidth = 7f, cap = StrokeCap.Round)
    }
}

@Composable
private fun WeatherAlertCard(weather: Weather) {
    val level = weatherTipTitle(weather)
    val color = when {
        "Storm" in level || "warning" in level.lowercase() -> Color(0xFFEF4444)
        "Grab" in level || "High" in level -> Color(0xFFFFB020)
        else -> Color(0xFF3B82F6)
    }
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.2f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if ("Storm" in level) Icons.Rounded.Warning else if ("umbrella" in level.lowercase()) Icons.Rounded.Umbrella else Icons.Rounded.Info,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(26.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(level, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(weatherTipBody(weather), color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HourlyForecastCard(hourly: List<HourlyForecast>, unit: String) {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SectionTitle("Hourly Forecast")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(hourly.take(12)) { hour ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Text(formatWeatherTime(hour.epochSeconds), color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        AsyncImage(model = hour.iconUrl, contentDescription = null, modifier = Modifier.size(42.dp))
                        Text("${hour.temperature}\u00B0$unit", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(12.dp))
                            Spacer(Modifier.size(2.dp))
                            Text("${hour.chanceOfRain}%", color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            TemperatureLineChart(hourly = hourly.take(12))
        }
    }
}

@Composable
private fun TemperatureLineChart(hourly: List<HourlyForecast>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .padding(top = 8.dp)
    ) {
        if (hourly.size < 2) return@Canvas
        val minTemp = hourly.minOf { it.temperature }
        val maxTemp = hourly.maxOf { it.temperature }
        val range = max(1, maxTemp - minTemp)
        val step = size.width / (hourly.lastIndex)
        val points = hourly.mapIndexed { index, hour ->
            Offset(index * step, size.height - ((hour.temperature - minTemp).toFloat() / range) * (size.height - 24f) - 12f)
        }

        // 1. Draw area gradient under the curve
        val fillPath = Path().apply {
            moveTo(points.first().x, size.height)
            lineTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p1 = points[i]
                val p2 = points[i + 1]
                val cx1 = p1.x + (p2.x - p1.x) / 2
                val cy1 = p1.y
                val cx2 = p1.x + (p2.x - p1.x) / 2
                val cy2 = p2.y
                cubicTo(cx1, cy1, cx2, cy2, p2.x, p2.y)
            }
            lineTo(points.last().x, size.height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.35f), Color.Transparent),
                startY = 0f,
                endY = size.height
            )
        )

        // 2. Draw curved spline line
        val strokePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p1 = points[i]
                val p2 = points[i + 1]
                val cx1 = p1.x + (p2.x - p1.x) / 2
                val cy1 = p1.y
                val cx2 = p1.x + (p2.x - p1.x) / 2
                val cy2 = p2.y
                cubicTo(cx1, cy1, cx2, cy2, p2.x, p2.y)
            }
        }
        drawPath(
            path = strokePath,
            color = Color(0xFFFFD54F),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )

        // 3. Draw circles at vertices
        points.forEach { pt ->
            drawCircle(Color.White, radius = 6.5f, center = pt)
            drawCircle(Color(0xFFFFD54F), radius = 3.5f, center = pt)
        }
    }
}

@Composable
private fun PrecipitationCard(hourly: List<HourlyForecast>) {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("Rainfall Chart")
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val data = hourly.take(8)
                val maxRain = max(0.2, data.maxOfOrNull { it.precipitationMm } ?: 0.0)
                val slot = size.width / max(1, data.size)

                // Grid lines
                repeat(4) { idx ->
                    val y = size.height * (idx + 1) / 5f
                    drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                }

                // Bars
                data.forEachIndexed { index, hour ->
                    val barHeight = (hour.precipitationMm / maxRain).toFloat() * (size.height - 24f)
                    val left = index * slot + slot * 0.22f
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF0EA5E9))),
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(slot * 0.56f, barHeight),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SevenDayForecastCard(daily: List<DailyForecast>, unit: String) {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("7-Day Forecast")
            daily.forEach { day ->
                ExpandableDailyCard(day = day, unit = unit)
            }
        }
    }
}

@Composable
private fun ExpandableDailyCard(day: DailyForecast, unit: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(MaterialTheme.shapes.medium)
            .clickable { expanded = !expanded }
            .background(Color.White.copy(alpha = if (expanded) 0.07f else 0.0f))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayLabel(day.date),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1.2f)
            )
            Row(
                modifier = Modifier.weight(2f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(model = day.iconUrl, contentDescription = day.condition, modifier = Modifier.size(34.dp))
                Text(
                    text = day.condition,
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${day.high}\u00B0", color = Color.White, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text("${day.low}\u00B0", color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.rotate(if (expanded) 180f else 0f)
                )
            }
        }

        if (expanded) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Precipitation Chance", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text("${day.chanceOfRain}%", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Expected Weather", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Text(day.condition, color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RadarCard(weather: Weather) {
    val transition = rememberInfiniteTransition(label = "radar")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2500, easing = EaseInOutCirc), RepeatMode.Reverse),
        label = "pulse"
    )

    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("Weather Radar Scanner")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFF0F172A).copy(alpha = 0.35f), shape = MaterialTheme.shapes.large),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w / 2, h / 2)
                    val maxRadius = minOf(w, h) * 0.45f

                    // Grid circles
                    repeat(3) { i ->
                        drawCircle(
                            color = Color(0xFF10B981).copy(alpha = 0.2f),
                            radius = maxRadius * (i + 1) / 3f,
                            center = center,
                            style = Stroke(width = 1f)
                        )
                    }

                    // Radar Lines
                    drawLine(Color(0xFF10B981).copy(alpha = 0.15f), Offset(center.x - maxRadius, center.y), Offset(center.x + maxRadius, center.y), strokeWidth = 1f)
                    drawLine(Color(0xFF10B981).copy(alpha = 0.15f), Offset(center.x, center.y - maxRadius), Offset(center.x, center.y + maxRadius), strokeWidth = 1f)

                    // Moving weather clusters (Rain Cells)
                    val cell1 = Offset(center.x - maxRadius * 0.35f, center.y - maxRadius * 0.4f)
                    val cell2 = Offset(center.x + maxRadius * 0.45f, center.y + maxRadius * 0.2f)

                    drawCircle(Color(0xFF10B981).copy(alpha = 0.45f * pulse), radius = 32f * pulse, center = cell1)
                    drawCircle(Color(0xFF34D399).copy(alpha = 0.65f * pulse), radius = 18f * pulse, center = cell1)

                    drawCircle(Color(0xFFFBBF24).copy(alpha = 0.3f * pulse), radius = 42f * pulse, center = cell2)
                    drawCircle(Color(0xFFEF4444).copy(alpha = 0.5f * pulse), radius = 22f * pulse, center = cell2)

                    // Sweeper line
                    rotate(rotation, center) {
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(Color(0xFF10B981).copy(alpha = 0.5f), Color.Transparent),
                                center = center
                            ),
                            startAngle = -90f,
                            sweepAngle = 90f,
                            useCenter = true,
                            size = Size(maxRadius * 2, maxRadius * 2),
                            topLeft = Offset(center.x - maxRadius, center.y - maxRadius)
                        )
                        drawLine(Color(0xFF34D399), center, Offset(center.x, center.y - maxRadius), strokeWidth = 2.5f)
                    }

                    // Center marker
                    drawCircle(Color(0xFF34D399), radius = 6f, center = center)
                    drawCircle(Color(0xFF34D399).copy(alpha = 0.25f), radius = 12f * pulse, center = center)
                }
            }
            Text("Radar cell simulation active near ${weather.city}. Safe scanning.", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AqiCard(aqi: Int?, modifier: Modifier = Modifier) {
    MeterCard(
        title = "Air Quality Index",
        value = aqi?.let { "${aqiLabel(it)} ($it)" } ?: "Unavailable",
        progress = ((aqi ?: 1).coerceIn(1, 6) / 6f),
        modifier = modifier
    )
}

@Composable
private fun UvCard(uv: Double, modifier: Modifier = Modifier) {
    MeterCard(
        title = "UV Index",
        value = uvLabel(uv),
        progress = (uv / 11.0).coerceIn(0.0, 1.0).toFloat(),
        modifier = modifier
    )
}

@Composable
private fun MeterCard(title: String, value: String, progress: Float, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier.heightIn(min = 128.dp), contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Canvas(modifier = Modifier.fillMaxWidth().height(8.dp)) {
                drawRoundRect(Color.White.copy(alpha = 0.15f), size = size, cornerRadius = CornerRadius(10f, 10f))
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF4ADE80), Color(0xFFFBBF24), Color(0xFFF87171), Color(0xFFC084FC))),
                    size = Size(size.width * progress, size.height),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
        }
    }
}

@Composable
private fun MetricsGrid(weather: Weather, unit: String, windUnit: String) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            MetricTile(
                label = "Humidity",
                value = "${weather.humidity}%",
                subtitle = humidityText(weather.humidity),
                icon = Icons.Rounded.WaterDrop,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "Wind Speed",
                value = "${weather.windSpeed.roundToInt()} $windUnit",
                subtitle = "Dir: " + weather.windDirection.ifBlank { "${weather.windDegree}\u00B0" },
                icon = Icons.Rounded.Air,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            MetricTile(
                label = "Dew Point",
                value = "${weather.dewPoint}\u00B0$unit",
                subtitle = dewText(weather.dewPoint),
                icon = Icons.Rounded.Thermostat,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "Atm Pressure",
                value = "${weather.pressure} mb",
                subtitle = pressureText(weather.pressure),
                icon = Icons.Rounded.Compress,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            MetricTile(
                label = "Visibility",
                value = "${weather.visibilityKm.formatOneDecimal()} km",
                subtitle = visibilityText(weather.visibilityKm),
                icon = Icons.Rounded.Search,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = "Cloud Cover",
                value = "${weather.cloudCover}%",
                subtitle = cloudText(weather.cloudCover),
                icon = Icons.Rounded.Cloud,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.65f),
                    fontWeight = FontWeight.ExtraBold
                )
                Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(value, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f), fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun SunMoonSection(weather: Weather) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                SectionTitle("Sun Cycle")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.WbTwilight, contentDescription = null, tint = Color(0xFFFFB020), modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("Sunrise", color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(weather.sunrise, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .padding(horizontal = 8.dp)
                    ) {
                        val path = Path().apply {
                            moveTo(0f, size.height * 0.8f)
                            cubicTo(size.width * 0.3f, size.height * 0.1f, size.width * 0.7f, size.height * 0.1f, size.width, size.height * 0.8f)
                        }
                        drawPath(path, Color.White.copy(alpha = 0.35f), style = Stroke(width = 3f, cap = StrokeCap.Round))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFFFA94D), modifier = Modifier.size(28.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("Sunset", color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text(weather.sunset, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.15f), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = Color(0xFF90A4AE), modifier = Modifier.size(26.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(weather.moonPhase.ifBlank { "Moon Phase" }, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Moonrise: ${weather.moonrise.ifBlank { "--" }}  •  Moonset: ${weather.moonset.ifBlank { "--" }}", color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun ActivitySuggestionCard(weather: Weather) {
    val aiRecommendations = remember(weather.aiActivityRecommendations) {
        runCatching {
            Gson().fromJson(weather.aiActivityRecommendations, Map::class.java) as Map<String, String>
        }.getOrElse { emptyMap() }
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionTitle("AI Activity Advisor")
            
            val activities = listOf(
                Triple("Running", Icons.Rounded.DirectionsRun, aiRecommendations["Running"]),
                Triple("Walking", Icons.Rounded.DirectionsWalk, aiRecommendations["Walking"]),
                Triple("Cycling", Icons.Rounded.DirectionsBike, aiRecommendations["Cycling"]),
                Triple("Driving", Icons.Rounded.DirectionsCar, aiRecommendations["Driving"]),
                Triple("Travel", Icons.Rounded.Flight, aiRecommendations["Travel"]),
                Triple("Workout", Icons.Rounded.FitnessCenter, aiRecommendations["Workout"]),
                Triple("Outdoor Activities", Icons.Rounded.Forest, aiRecommendations["Outdoor Activities"])
            )

            activities.forEach { (name, icon, advice) ->
                val textAdvice = advice ?: if (weather.chanceOfRain > 60) "Indoor activities advised due to rain." else "Weather conditions look friendly."
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.12f), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(textAdvice, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSettingsCard(unit: String, theme: String, onSettingsClick: () -> Unit, onRefresh: () -> Unit) {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle("SkyCast Dashboard Controls")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Temp Unit System", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text("\u00B0$unit", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Selected Theme Mode", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(theme, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onSettingsClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f), contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Settings", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onRefresh,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f), contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Refresh", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text.uppercase(), color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
}

@Composable
private fun Capsule(title: String, value: String) {
    Row(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.16f), shape = MaterialTheme.shapes.extraLarge)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    }
}

private fun formatWeatherDate(epochSeconds: Long): String {
    return Instant.ofEpochSecond(epochSeconds)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("EEEE, d MMMM  h:mm a", Locale.getDefault()))
}

private fun dayLabel(date: String): String = runCatching {
    java.time.LocalDate.parse(date).dayOfWeek.name.lowercase().replaceFirstChar(Char::titlecase).take(3)
}.getOrDefault(date)

private fun aqiLabel(aqi: Int?): String = when (aqi) {
    null -> "--"
    1 -> "Good"
    2 -> "Fair"
    3 -> "Moderate"
    4 -> "Poor"
    5 -> "Very poor"
    else -> "Hazardous"
}

private fun uvLabel(uv: Double): String = when {
    uv < 3.0 -> "Low"
    uv < 6.0 -> "Moderate"
    uv < 8.0 -> "High"
    uv < 11.0 -> "Very high"
    else -> "Extreme"
}

private fun weatherTipTitle(weather: Weather): String = when {
    weather.condition.contains("thunder", ignoreCase = true) -> "Severe Weather Storm Warning"
    weather.chanceOfRain > 60 -> "Rain Alert: Grab an Umbrella"
    weather.uvIndex > 8.0 -> "High UV Index Alert"
    else -> "Outdoor Weather Advice"
}

private fun weatherTipBody(weather: Weather): String = when {
    weather.condition.contains("thunder", ignoreCase = true) -> "Thunderstorms active. Avoid open fields."
    weather.chanceOfRain > 60 -> "Precipitation probability is elevated. Umbrella advised."
    weather.uvIndex > 8.0 -> "Extreme solar radiation. Sunscreen and shades recommended."
    weather.humidity > 75 -> "Humid environment. Stay hydrated and cool."
    else -> "Conditions are comfortable for outdoor activities."
}

private fun humidityText(value: Int) = if (value > 75) "Very humid air" else if (value > 55) "Comfortable moisture" else "Dry atmosphere"

private fun dewText(value: Int) = if (value > 23) "Sticky/Uncomfortable" else if (value > 16) "Mild/Noticeable" else "Fresh air feeling"

private fun pressureText(value: Int) = if (value > 1018) "High pressure system" else if (value < 1000) "Low pressure system" else "Stable atmosphere"

private fun visibilityText(value: Double) = if (value >= 10.0) "Excellent visibility" else if (value >= 5.0) "Average visibility" else "Reduced visibility range"

private fun cloudText(value: Int) = if (value > 75) "Overcast layers" else if (value > 35) "Partly cloudy sky" else "Clear open sky"
