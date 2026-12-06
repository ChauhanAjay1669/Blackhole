package com.lastwave.app.ui.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.lastwave.app.data.artwork.ArtworkNormalizer

/**
 * Renders the Now Playing hero as a Spinning Vinyl / Turntable Player:
 * - Softly blurred ambient album artwork backdrop with smooth bottom fade.
 * - Centered rotating obsidian vinyl disc with subtle grooves, center album label,
 *   and spindle hole that spins smoothly while [isPlaying] and pauses in place.
 * - Animated metallic tonearm that swings onto the record during playback.
 */
@Composable
fun StaticArtworkHero(
    name: String,
    artist: String,
    embeddedUrl: String?,
    resolvedUrl: String?,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    alpha: Float = 1f,
    bottomFade: Float = 0.42f,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
) {
    val context = LocalContext.current

    val highResUrl = resolvedUrl?.takeIf { it.isNotBlank() }
    val displayUrl = if (highResUrl != null) {
        highResUrl
    } else if (ArtworkNormalizer.isRealImage(embeddedUrl)) {
        ArtworkNormalizer.upscaleYoutubeArtwork(embeddedUrl)
    } else {
        null
    }

    if (displayUrl.isNullOrBlank()) return

    val model = remember(displayUrl, context) {
        ImageRequest.Builder(context)
            .data(displayUrl)
            .crossfade(350)
            .allowHardware(true)
            .build()
    }

    var vinylAngle by remember(displayUrl) { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying, displayUrl) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = (frameNanos - lastNanos) / 1_000_000_000f
                    vinylAngle = (vinylAngle + deltaSec * 28f) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

    val tonearmAngle by animateFloatAsState(
        targetValue = if (isPlaying) 0f else -24f,
        animationSpec = tween(durationMillis = 480),
        label = "tonearmAngle",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithContent {
                if (alpha <= 0.001f) return@drawWithContent
                drawContent()
                if (bottomFade > 0.001f) {
                    val fadeFrac = bottomFade.coerceIn(0f, 1f)
                    val fadeStartY = size.height * (1f - fadeFrac)
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Black,
                            (fadeStartY / size.height) to Color.Black,
                            1f to Color.Transparent,
                            startY = 0f,
                            endY = size.height,
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                }
            },
    ) {
        // Soft ambient backdrop
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = contentScale,
            alignment = alignment,
            modifier = Modifier
                .fillMaxSize()
                .blur(28.dp)
                .graphicsLayer { this.alpha = 0.45f },
        )

        // Centered Spinning Vinyl Turntable
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 68.dp, bottom = 36.dp, start = 24.dp, end = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            val discSize = minOf(maxWidth, maxHeight).coerceIn(180.dp, 290.dp)
            val accentColor = MaterialTheme.colorScheme.primary

            Box(
                modifier = Modifier
                    .size(discSize)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                // Rotating Vinyl Disc
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shadow(18.dp, CircleShape, clip = false)
                        .clip(CircleShape)
                        .background(Color(0xFF111216))
                        .graphicsLayer { rotationZ = vinylAngle },
                    contentAlignment = Alignment.Center,
                ) {
                    // Vinyl grooves
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension / 2f
                        val grooveRadii = listOf(0.95f, 0.89f, 0.83f, 0.77f, 0.71f, 0.65f)
                        grooveRadii.forEachIndexed { idx, frac ->
                            drawCircle(
                                color = Color.White.copy(alpha = if (idx % 2 == 0) 0.07f else 0.04f),
                                radius = maxR * frac,
                                center = center,
                                style = Stroke(width = 1.2.dp.toPx()),
                            )
                        }
                        // Subtle highlight arc
                        drawArc(
                            color = accentColor.copy(alpha = 0.22f),
                            startAngle = -35f,
                            sweepAngle = 55f,
                            useCenter = false,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    // Center Album Art Label
                    AsyncImage(
                        model = model,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(discSize * 0.56f)
                            .clip(CircleShape),
                    )

                    // Center Spindle Hole
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF181920)),
                    )
                }

                // Animated Tonearm
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Pivot from top-right corner of the turntable box
                        },
                ) {
                    val pivot = Offset(size.width * 0.92f, size.height * 0.08f)
                    rotate(degrees = tonearmAngle, pivot = pivot) {
                        val armEnd = Offset(size.width * 0.70f, size.height * 0.44f)
                        drawLine(
                            color = Color(0xFFD0D4DC),
                            start = pivot,
                            end = armEnd,
                            strokeWidth = 3.5.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        // Headshell cartridge
                        drawLine(
                            color = Color(0xFF262830),
                            start = armEnd,
                            end = Offset(armEnd.x - 10.dp.toPx(), armEnd.y + 12.dp.toPx()),
                            strokeWidth = 6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        // Pivot base
                        drawCircle(
                            color = Color(0xFF2A2C34),
                            radius = 10.dp.toPx(),
                            center = pivot,
                        )
                        drawCircle(
                            color = accentColor,
                            radius = 4.dp.toPx(),
                            center = pivot,
                        )
                    }
                }
            }
        }
    }
}
