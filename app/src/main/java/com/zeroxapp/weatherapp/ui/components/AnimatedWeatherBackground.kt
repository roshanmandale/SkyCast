package com.zeroxapp.weatherapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.zeroxapp.weatherapp.utils.WeatherBackground
import com.zeroxapp.weatherapp.utils.WeatherScene
import kotlin.math.cos
import kotlin.math.sin

private data class Star(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val phase: Float
)

private data class Snowflake(
    val initialX: Float,
    val initialY: Float,
    val radius: Float,
    val speedY: Float,
    val amplitude: Float,
    val frequency: Float,
    val phase: Float
)

private data class Raindrop(
    val initialX: Float,
    val initialY: Float,
    val speed: Float,
    val length: Float,
    val alpha: Float
)

private data class RainRipple(
    val x: Float,
    val y: Float,
    val maxRadius: Float,
    val durationMs: Float,
    val delayMs: Float
)

private data class Bird(
    val initialY: Float,
    val speed: Float,
    val scale: Float,
    val flapSpeed: Float,
    val phase: Float
)

private data class CloudShadow(
    val initialX: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val speed: Float,
    val alpha: Float
)

private data class CumulusCloud(
    val initialX: Float,
    val y: Float,
    val scale: Float,
    val speed: Float,
    val alpha: Float
)

private fun DrawScope.drawCloud(cx: Float, cy: Float, scale: Float, alpha: Float, color: Color = Color.White) {
    val cloudColor = color.copy(alpha = alpha)
    drawOval(
        color = cloudColor,
        topLeft = Offset(cx - 120f * scale, cy - 36f * scale),
        size = Size(240f * scale, 72f * scale)
    )
    drawCircle(cloudColor, 44f * scale, Offset(cx - 62f * scale, cy - 24f * scale))
    drawCircle(cloudColor, 58f * scale, Offset(cx + 8f * scale, cy - 44f * scale))
    drawCircle(cloudColor, 40f * scale, Offset(cx + 76f * scale, cy - 18f * scale))
}

private fun randomFloat(seed: Long, step: Int): Float {
    val h = (seed * 1103515245L + step * 12345L) and 0x7FFFFFFFFFL
    return h.toFloat() / 0x7FFFFFFFFF.toFloat()
}

@Composable
fun AnimatedWeatherBackground(
    background: WeatherBackground,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val timeState = remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        val startTime = withFrameMillis { it }
        while (true) {
            withFrameMillis { frameTime ->
                timeState.value = frameTime - startTime
            }
        }
    }

    // Animate color changes of the background gradient smoothly when the scene changes
    val color1 by animateColorAsState(targetValue = background.colors[0], animationSpec = tween(1000), label = "c1")
    val color2 by animateColorAsState(targetValue = background.colors.getOrElse(1) { background.colors[0] }, animationSpec = tween(1000), label = "c2")
    val color3 by animateColorAsState(targetValue = background.colors.last(), animationSpec = tween(1000), label = "c3")

    val scene = background.scene

    // Particle/Object initialization
    val stars = remember(scene) {
        if (scene == WeatherScene.Night) {
            List(60) {
                Star(
                    x = Math.random().toFloat(),
                    y = Math.random().toFloat(),
                    size = (1f + Math.random() * 3f).toFloat(),
                    speed = (0.5f + Math.random() * 1.5f).toFloat(),
                    phase = (Math.random() * Math.PI * 2).toFloat()
                )
            }
        } else emptyList()
    }

    val raindrops = remember(scene) {
        if (scene == WeatherScene.Rain || scene == WeatherScene.Thunderstorm) {
            List(80) {
                Raindrop(
                    initialX = Math.random().toFloat(),
                    initialY = Math.random().toFloat(),
                    speed = (800f + Math.random() * 600f).toFloat(),
                    length = (25f + Math.random() * 25f).toFloat(),
                    alpha = (0.1f + Math.random() * 0.25f).toFloat()
                )
            }
        } else emptyList()
    }

    val rainRipples = remember(scene) {
        if (scene == WeatherScene.Rain || scene == WeatherScene.Thunderstorm) {
            List(12) {
                RainRipple(
                    x = Math.random().toFloat(),
                    y = (0.75f + Math.random() * 0.2f).toFloat(),
                    maxRadius = (15f + Math.random() * 20f).toFloat(),
                    durationMs = (800f + Math.random() * 600f).toFloat(),
                    delayMs = (Math.random() * 1000f).toFloat()
                )
            }
        } else emptyList()
    }

    val snowflakes = remember(scene) {
        if (scene == WeatherScene.Snow) {
            List(100) {
                Snowflake(
                    initialX = Math.random().toFloat(),
                    initialY = Math.random().toFloat(),
                    radius = (1.5f + Math.random() * 4f).toFloat(),
                    speedY = (80f + Math.random() * 100f).toFloat(),
                    amplitude = (10f + Math.random() * 25f).toFloat(),
                    frequency = (1f + Math.random() * 2f).toFloat(),
                    phase = (Math.random() * Math.PI * 2).toFloat()
                )
            }
        } else emptyList()
    }

    val birds = remember(scene) {
        if (scene == WeatherScene.Morning) {
            List(5) {
                Bird(
                    initialY = (0.15f + Math.random() * 0.25f).toFloat(),
                    speed = (0.05f + Math.random() * 0.05f).toFloat(),
                    scale = (0.6f + Math.random() * 0.6f).toFloat(),
                    flapSpeed = (8f + Math.random() * 6f).toFloat(),
                    phase = (Math.random() * Math.PI * 2).toFloat()
                )
            }
        } else emptyList()
    }

    val cloudShadows = remember(scene) {
        if (scene == WeatherScene.Morning) {
            List(4) {
                CloudShadow(
                    initialX = Math.random().toFloat(),
                    y = (0.5f + Math.random() * 0.35f).toFloat(),
                    width = (180f + Math.random() * 180f).toFloat(),
                    height = (40f + Math.random() * 40f).toFloat(),
                    speed = (15f + Math.random() * 20f).toFloat(),
                    alpha = (0.05f + Math.random() * 0.08f).toFloat()
                )
            }
        } else emptyList()
    }

    val cumulusClouds = remember(scene) {
        if (scene == WeatherScene.Afternoon || scene == WeatherScene.Cloudy) {
            val count = if (scene == WeatherScene.Cloudy) 8 else 4
            List(count) { i ->
                val layer = i % 3
                val speed = when (layer) {
                    0 -> 12f + (Math.random() * 4f).toFloat()
                    1 -> 8f + (Math.random() * 3f).toFloat()
                    else -> 4f + (Math.random() * 2f).toFloat()
                }
                val alpha = when (layer) {
                    0 -> 0.28f
                    1 -> 0.20f
                    else -> 0.12f
                }
                val scale = when (layer) {
                    0 -> 1.0f + (Math.random() * 0.3f).toFloat()
                    1 -> 0.7f + (Math.random() * 0.2f).toFloat()
                    else -> 0.4f + (Math.random() * 0.15f).toFloat()
                }
                val y = when (layer) {
                    0 -> 0.30f + (Math.random() * 0.15f).toFloat()
                    1 -> 0.18f + (Math.random() * 0.10f).toFloat()
                    else -> 0.08f + (Math.random() * 0.06f).toFloat()
                }
                CumulusCloud(
                    initialX = Math.random().toFloat(),
                    y = y,
                    scale = scale,
                    speed = speed,
                    alpha = alpha
                )
            }
        } else emptyList()
    }

    val sortedClouds = remember(cumulusClouds) {
        cumulusClouds.sortedBy { it.speed }
    }

    val eveningClouds = remember(scene) {
        if (scene == WeatherScene.Evening) {
            List(3) {
                CumulusCloud(
                    initialX = Math.random().toFloat(),
                    y = (0.2f + Math.random() * 0.3f).toFloat(),
                    scale = (0.8f + Math.random() * 0.6f).toFloat(),
                    speed = (3f + Math.random() * 4f).toFloat(),
                    alpha = 0.4f
                )
            }
        } else emptyList()
    }

    val horizonPath = remember { Path() }
    var lastHorizonSize by remember { mutableStateOf(Size.Zero) }

    val fogBrushes = remember { mutableMapOf<Float, Brush>() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(color1, color2, color3)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val time = timeState.value
            val timeSec = time / 1000f

            if (size.width <= 0f || size.height <= 0f) return@Canvas

            when (scene) {
                WeatherScene.Morning -> {
                    // Sliding cloud shadows
                    cloudShadows.forEach { shadow ->
                        val totalWidth = size.width + shadow.width * 2f
                        val currentX = ((shadow.initialX * size.width + timeSec * shadow.speed) % totalWidth) - shadow.width
                        drawOval(
                            color = Color(0xFF1E293B).copy(alpha = shadow.alpha),
                            topLeft = Offset(currentX, size.height * shadow.y),
                            size = Size(shadow.width, shadow.height)
                        )
                    }

                    // V-shaped birds flying across with wing-flap animations
                    birds.forEach { bird ->
                        val wingSpan = 18f * bird.scale
                        val totalWidth = size.width + wingSpan * 4f
                        val currentX = ((bird.speed * size.width * timeSec) % totalWidth) - wingSpan * 2f
                        val currentY = size.height * bird.initialY + sin(timeSec * 0.5f + bird.phase) * 15f
                        
                        val flap = sin(timeSec * bird.flapSpeed + bird.phase)
                        val wingOffsetY = flap * wingSpan * 0.6f
                        
                        drawLine(
                            color = Color(0xFF334155),
                            start = Offset(currentX - wingSpan, currentY - wingOffsetY),
                            end = Offset(currentX, currentY),
                            strokeWidth = 3f * bird.scale,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = Color(0xFF334155),
                            start = Offset(currentX, currentY),
                            end = Offset(currentX + wingSpan, currentY - wingOffsetY),
                            strokeWidth = 3f * bird.scale,
                            cap = StrokeCap.Round
                        )
                    }
                }
                WeatherScene.Afternoon -> {
                    // Radiant sky and bright sun aura
                    val sunCenter = Offset(size.width * 0.8f, size.height * 0.15f)
                    val baseRadius = size.height * 0.06f
                    
                    drawCircle(
                        color = Color(0xFFFFE082).copy(alpha = 0.12f + 0.04f * sin(timeSec * 2f)),
                        radius = baseRadius * 2.6f,
                        center = sunCenter
                    )
                    drawCircle(
                        color = Color(0xFFFFE082).copy(alpha = 0.28f + 0.08f * sin(timeSec * 1.5f)),
                        radius = baseRadius * 1.8f,
                        center = sunCenter
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.95f),
                        radius = baseRadius,
                        center = sunCenter
                    )

                    // Soft drifting cumulus clouds
                    sortedClouds.forEach { cloud ->
                        val cloudWidth = 240f * cloud.scale
                        val totalWidth = size.width + cloudWidth * 2f
                        val currentX = ((cloud.initialX * size.width + timeSec * cloud.speed) % totalWidth) - cloudWidth
                        drawCloud(currentX, size.height * cloud.y, cloud.scale, cloud.alpha)
                    }
                }
                WeatherScene.Evening -> {
                    // Fading light glow
                    val glowCenter = Offset(size.width * 0.5f, size.height * 0.85f)
                    val glowRadius = size.height * 0.35f
                    drawCircle(
                        color = Color(0xFFFF8A4C).copy(alpha = 0.15f + 0.05f * sin(timeSec)),
                        radius = glowRadius,
                        center = glowCenter
                    )
                    drawCircle(
                        color = Color(0xFFFF5722).copy(alpha = 0.25f + 0.05f * cos(timeSec)),
                        radius = glowRadius * 0.6f,
                        center = glowCenter
                    )

                    // Slow-moving silhouettes
                    eveningClouds.forEach { cloud ->
                        val cloudWidth = 240f * cloud.scale
                        val totalWidth = size.width + cloudWidth * 2f
                        val currentX = ((cloud.initialX * size.width + timeSec * cloud.speed) % totalWidth) - cloudWidth
                        drawCloud(currentX, size.height * cloud.y, cloud.scale, cloud.alpha, Color(0xFF1E1B4B))
                    }
                }
                WeatherScene.Night -> {
                    // Twinkling stars
                    stars.forEach { star ->
                        val pulse = sin(timeSec * star.speed + star.phase) * 0.5f + 0.5f
                        val alpha = 0.2f + 0.8f * pulse
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = star.size,
                            center = Offset(star.x * size.width, star.y * size.height * 0.7f)
                        )
                    }

                    // Glowing crescent moon
                    val moonCenter = Offset(size.width * 0.75f, size.height * 0.18f)
                    val moonRadius = size.height * 0.05f
                    
                    drawCircle(
                        color = Color(0xFFFEF08A).copy(alpha = 0.08f),
                        radius = moonRadius * 1.6f,
                        center = moonCenter
                    )
                    drawCircle(
                        color = Color(0xFFFEF08A).copy(alpha = 0.18f),
                        radius = moonRadius * 1.2f,
                        center = moonCenter
                    )
                    drawCircle(
                        color = Color(0xFFFFFBEB),
                        radius = moonRadius,
                        center = moonCenter
                    )
                    drawCircle(
                        color = color1,
                        radius = moonRadius * 0.95f,
                        center = moonCenter - Offset(moonRadius * 0.35f, -moonRadius * 0.1f)
                    )
                }
                WeatherScene.Rain -> {
                    // Heavy falling raindrop lines slanted with wind
                    val windAngle = 12f * 0.017453292f
                    val cosWind = cos(windAngle)
                    val sinWind = sin(windAngle)

                    raindrops.forEach { drop ->
                        val speedY = drop.speed
                        val speedX = speedY * sinWind / cosWind
                        
                        val currentY = (drop.initialY * size.height + timeSec * speedY) % size.height
                        val currentX = (drop.initialX * size.width + timeSec * speedX) % size.width
                        
                        val endX = currentX - drop.length * sinWind
                        val endY = currentY + drop.length * cosWind
                        
                        drawLine(
                            color = Color.White.copy(alpha = drop.alpha),
                            start = Offset(currentX, currentY),
                            end = Offset(endX, endY),
                            strokeWidth = 2f
                        )
                    }

                    // Ripple circles fading at the bottom
                    rainRipples.forEach { ripple ->
                        val elapsed = (time + ripple.delayMs) % ripple.durationMs
                        val progress = elapsed / ripple.durationMs
                        val radius = progress * ripple.maxRadius
                        val alpha = (1f - progress) * 0.25f
                        
                        drawOval(
                            color = Color.White.copy(alpha = alpha),
                            topLeft = Offset(ripple.x * size.width - radius, size.height * ripple.y - radius * 0.25f),
                            size = Size(radius * 2f, radius * 0.5f),
                            style = Stroke(width = 1.5f)
                        )
                    }
                }
                WeatherScene.Thunderstorm -> {
                    // Heavy falling rain lines slanted with wind
                    val windAngle = 18f * 0.017453292f
                    val cosWind = cos(windAngle)
                    val sinWind = sin(windAngle)

                    raindrops.forEach { drop ->
                        val speedY = drop.speed * 1.15f
                        val speedX = speedY * sinWind / cosWind
                        
                        val currentY = (drop.initialY * size.height + timeSec * speedY) % size.height
                        val currentX = (drop.initialX * size.width + timeSec * speedX) % size.width
                        
                        val endX = currentX - drop.length * sinWind
                        val endY = currentY + drop.length * cosWind
                        
                        drawLine(
                            color = Color.White.copy(alpha = drop.alpha * 1.1f),
                            start = Offset(currentX, currentY),
                            end = Offset(endX, endY),
                            strokeWidth = 2f
                        )
                    }

                    // Lightning strikes
                    val blockDuration = 5000L
                    val blockIndex = time / blockDuration
                    val randomVal = ((blockIndex * 123456789L) xor 0x5DEECE66DL) and 0xFFFFFFFFFFFFL
                    val strikeOffset = (randomVal % 2500L) + 1000L
                    val strikeTime = time % blockDuration
                    val isStriking = strikeTime >= strikeOffset && strikeTime < (strikeOffset + 450L)

                    if (isStriking) {
                        val strikeProgress = strikeTime - strikeOffset
                        val flashAlpha = when (strikeProgress) {
                            in 0L..120L -> (120L - strikeProgress) / 120f * 0.7f
                            in 120L..180L -> 0f
                            in 180L..380L -> (380L - strikeProgress) / 200f * 0.9f
                            else -> 0f
                        }
                        
                        if (flashAlpha > 0f) {
                            drawRect(
                                color = Color(0xFFFEF08A).copy(alpha = flashAlpha * 0.25f),
                                size = size
                            )

                            var curX = randomFloat(blockIndex, 0) * size.width
                            var curY = 0f
                            val segs = 6
                            val segHeight = (size.height * 0.65f) / segs
                            for (i in 1..segs) {
                                val nextX = curX + (randomFloat(blockIndex, i) - 0.5f) * (size.width * 0.25f)
                                val nextY = curY + segHeight
                                
                                drawLine(
                                    color = Color.White.copy(alpha = flashAlpha),
                                    start = Offset(curX, curY),
                                    end = Offset(nextX, nextY),
                                    strokeWidth = 5f
                                )
                                drawLine(
                                    color = Color(0xFFFEF08A).copy(alpha = flashAlpha * 0.4f),
                                    start = Offset(curX, curY),
                                    end = Offset(nextX, nextY),
                                    strokeWidth = 12f
                                )
                                curX = nextX
                                curY = nextY
                            }
                        }
                    }
                }
                WeatherScene.Snow -> {
                    // Fluffy white snowflake circles falling with horizontal sine-wave drift/sway
                    snowflakes.forEach { flake ->
                        val speedY = flake.speedY
                        val currentY = (flake.initialY * size.height + timeSec * speedY) % size.height
                        val baseX = (flake.initialX * size.width + timeSec * (speedY * 0.15f)) % size.width
                        val currentX = (baseX + sin(timeSec * flake.frequency + flake.phase) * flake.amplitude + size.width) % size.width
                        
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = flake.radius,
                            center = Offset(currentX, currentY)
                        )
                    }
                }
                WeatherScene.Fog -> {
                    val fogBrush = fogBrushes.getOrPut(size.width) {
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            startX = 0f,
                            endX = size.width
                        )
                    }

                    // Shifting mist sheets
                    repeat(3) { i ->
                        val speed = 25f + i * 15f
                        val direction = if (i % 2 == 0) 1f else -1f
                        val offsetX = (timeSec * speed * direction) % size.width
                        val y = size.height * (0.55f + i * 0.1f)
                        val height = size.height * 0.18f
                        
                        drawContext.canvas.save()
                        drawContext.canvas.translate(offsetX, 0f)
                        
                        drawRect(
                            brush = fogBrush,
                            topLeft = Offset(-size.width, y),
                            size = Size(size.width, height)
                        )
                        drawRect(
                            brush = fogBrush,
                            topLeft = Offset(0f, y),
                            size = Size(size.width, height)
                        )
                        drawRect(
                            brush = fogBrush,
                            topLeft = Offset(size.width, y),
                            size = Size(size.width, height)
                        )
                        
                        drawContext.canvas.restore()
                    }
                }
                WeatherScene.Cloudy -> {
                    // Multi-layered clouds drifting at different speeds (parallax)
                    sortedClouds.forEach { cloud ->
                        val cloudWidth = 240f * cloud.scale
                        val totalWidth = size.width + cloudWidth * 2f
                        val currentX = ((cloud.initialX * size.width + timeSec * cloud.speed) % totalWidth) - cloudWidth
                        drawCloud(currentX, size.height * cloud.y, cloud.scale, cloud.alpha)
                    }
                }
                WeatherScene.Clear -> {
                    // Minimalistic gradient with sun rays
                    val sunCenter = Offset(size.width * 0.8f, size.height * 0.15f)
                    val baseRadius = size.height * 0.06f
                    
                    val rayCount = 8
                    val baseAngle = (timeSec * 0.04f)
                    for (i in 0 until rayCount) {
                        val angle = baseAngle + i * (2f * Math.PI.toFloat() / rayCount)
                        val startRadius = baseRadius * 1.25f
                        val endRadius = baseRadius * (2.3f + 0.25f * sin(timeSec * 1.8f + i))
                        
                        val start = Offset(
                            x = sunCenter.x + cos(angle) * startRadius,
                            y = sunCenter.y + sin(angle) * startRadius
                        )
                        val end = Offset(
                            x = sunCenter.x + cos(angle) * endRadius,
                            y = sunCenter.y + sin(angle) * endRadius
                        )
                        drawLine(
                            color = Color(0xFFFDE68A).copy(alpha = 0.14f),
                            start = start,
                            end = end,
                            strokeWidth = baseRadius * 0.25f,
                            cap = StrokeCap.Round
                        )
                    }

                    drawCircle(
                        color = Color(0xFFFDE68A).copy(alpha = 0.95f),
                        radius = baseRadius,
                        center = sunCenter
                    )
                    drawCircle(
                        color = Color(0xFFFDE68A).copy(alpha = 0.25f),
                        radius = baseRadius * 1.4f,
                        center = sunCenter
                    )
                }
            }

            // 2. Draw horizon silhouette
            if (size != lastHorizonSize) {
                lastHorizonSize = size
                horizonPath.reset()
                horizonPath.moveTo(0f, size.height)
                horizonPath.cubicTo(
                    size.width * 0.22f, size.height * 0.88f,
                    size.width * 0.42f, size.height * 0.98f,
                    size.width * 0.62f, size.height * 0.86f
                )
                horizonPath.cubicTo(
                    size.width * 0.78f, size.height * 0.77f,
                    size.width * 0.92f, size.height * 0.88f,
                    size.width, size.height * 0.80f
                )
                horizonPath.lineTo(size.width, size.height)
                horizonPath.close()
            }

            val horizonColor = when (scene) {
                WeatherScene.Evening -> Color(0xFF0F172A).copy(alpha = 0.12f)
                WeatherScene.Night -> Color(0xFF020617).copy(alpha = 0.15f)
                else -> Color.Black.copy(alpha = 0.08f)
            }
            drawPath(horizonPath, horizonColor)
        }
        content()
    }
}
