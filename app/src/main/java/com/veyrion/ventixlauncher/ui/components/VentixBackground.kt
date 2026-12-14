package com.veyrion.ventixlauncher.ui.components

import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.veyrion.ventixlauncher.R
import com.veyrion.ventixlauncher.ui.theme.LocalVentixColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VentixBackgroundLayer(
    videoEnabled: Boolean,
    videoMuted: Boolean,
    customVideoUri: String?,
    onCustomVideoFailed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ventixColors = LocalVentixColors.current

    Box(modifier = modifier.fillMaxSize()) {
        // Always-available animated fallback background
        VentixFallbackBackground(
            primaryAccent = ventixColors.primaryAccent,
            secondaryAccent = ventixColors.secondaryAccent,
            surfaceTint = ventixColors.surfaceTint
        )

        // ExoPlayer MP4 background (loops smoothly, zero controls, non-blocking)
        if (videoEnabled) {
            VentixExoVideoPlayer(
                videoMuted = videoMuted,
                customVideoUri = customVideoUri,
                onCustomVideoFailed = onCustomVideoFailed
            )
        }

        // Readability scrim so foreground buttons and text stay crisp over any video frame
        VentixScrimOverlay(
            scrimAlpha = ventixColors.scrimAlpha,
            surfaceTint = ventixColors.surfaceTint
        )
    }
}

@Composable
private fun VentixFallbackBackground(
    primaryAccent: Color,
    secondaryAccent: Color,
    surfaceTint: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fallback_bg")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060911))
    ) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF050810),
                    surfaceTint,
                    Color(0xFF070B14)
                ),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )

        val orb1Center = Offset(
            x = w * (0.28f + 0.10f * cos(phase)),
            y = h * (0.35f + 0.12f * sin(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryAccent.copy(alpha = 0.28f), Color.Transparent),
                center = orb1Center,
                radius = w * 0.45f
            ),
            center = orb1Center,
            radius = w * 0.45f
        )

        val orb2Center = Offset(
            x = w * (0.76f + 0.08f * sin(phase * 0.8f)),
            y = h * (0.72f + 0.10f * cos(phase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryAccent.copy(alpha = 0.24f), Color.Transparent),
                center = orb2Center,
                radius = w * 0.42f
            ),
            center = orb2Center,
            radius = w * 0.42f
        )

        // Subtle geometric grid
        val step = 64f
        var x = 0f
        while (x < w) {
            drawLine(
                color = Color.White.copy(alpha = 0.025f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1f
            )
            x += step
        }
        var y = 0f
        while (y < h) {
            drawLine(
                color = Color.White.copy(alpha = 0.025f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
            y += step
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun VentixExoVideoPlayer(
    videoMuted: Boolean,
    customVideoUri: String?,
    onCustomVideoFailed: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val defaultRawUri = remember(context.packageName) {
        "android.resource://${context.packageName}/${R.raw.ventix_bg}".toUri()
    }

    var isFirstFrameRendered by remember { mutableStateOf(false) }
    var playbackFailed by remember { mutableStateOf(false) }
    var triedDefaultFallback by remember { mutableStateOf(false) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
            playWhenReady = true
        }
    }

    // Update mute state without recreating player
    LaunchedEffect(videoMuted) {
        exoPlayer.volume = if (videoMuted) 0f else 1f
    }

    // Load media source whenever customVideoUri changes
    LaunchedEffect(customVideoUri, defaultRawUri) {
        playbackFailed = false
        isFirstFrameRendered = false
        triedDefaultFallback = customVideoUri.isNullOrBlank()

        val targetUri = customVideoUri?.takeIf { it.isNotBlank() }?.toUri() ?: defaultRawUri
        exoPlayer.setMediaItem(MediaItem.fromUri(targetUri))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Listen for first frame & errors
    DisposableEffect(exoPlayer, customVideoUri) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                isFirstFrameRendered = true
                playbackFailed = false
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!triedDefaultFallback && !customVideoUri.isNullOrBlank()) {
                    triedDefaultFallback = true
                    onCustomVideoFailed()
                    exoPlayer.setMediaItem(MediaItem.fromUri(defaultRawUri))
                    exoPlayer.prepare()
                    exoPlayer.playWhenReady = true
                } else {
                    playbackFailed = true
                    isFirstFrameRendered = false
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Pause/resume with Activity lifecycle and release cleanly
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    exoPlayer.playWhenReady = true
                    exoPlayer.play()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            exoPlayer.release()
        }
    }

    val videoAlpha by animateFloatAsState(
        targetValue = if (isFirstFrameRendered && !playbackFailed) 1f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "video_fade"
    )

    if (!playbackFailed) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .alpha(videoAlpha),
            factory = { ctx ->
                PlayerView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    setKeepContentOnPlayerReset(true)
                    setShutterBackgroundColor(AndroidColor.TRANSPARENT)
                    isClickable = false
                    isFocusable = false
                    isFocusableInTouchMode = false
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
            }
        )
    }
}

@Composable
private fun VentixScrimOverlay(
    scrimAlpha: Float,
    surfaceTint: Color
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        surfaceTint.copy(alpha = (scrimAlpha + 0.34f).coerceAtMost(0.88f)),
                        Color(0xFF070B14).copy(alpha = scrimAlpha * 0.7f),
                        Color(0xFF070B14).copy(alpha = (scrimAlpha + 0.14f).coerceAtMost(0.82f))
                    )
                )
            )
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070B14).copy(alpha = scrimAlpha * 0.55f),
                        Color.Transparent,
                        Color(0xFF070B14).copy(alpha = (scrimAlpha + 0.25f).coerceAtMost(0.88f))
                    )
                )
            )
    )
}
