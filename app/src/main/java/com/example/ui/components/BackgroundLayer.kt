package com.example.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.BackgroundPreset
import com.example.data.ThemeMode
import com.example.data.UserSettings
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BackgroundLayer(
    settings: UserSettings,
    modifier: Modifier = Modifier
) {
    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (settings.backgroundPreset) {
            BackgroundPreset.MOTION_AURORA -> LiveAuroraCanvas(isDark = isDark)
            BackgroundPreset.MOTION_STARS -> LiveStarfieldCanvas(isDark = isDark)
            BackgroundPreset.MOTION_DAWN -> LiveDawnCanvas(isDark = isDark)
            BackgroundPreset.PHOTO_HINDUKUSH -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_hindukush),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            BackgroundPreset.PHOTO_EMERALD -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_emerald_arch),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            BackgroundPreset.PHOTO_MEADOW -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bg_meadow_dawn),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            BackgroundPreset.CUSTOM_PHOTO -> {
                val file = File(settings.customMediaPath)
                if (file.exists()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(file)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LiveAuroraCanvas(isDark = isDark)
                }
            }
            BackgroundPreset.CUSTOM_VIDEO -> {
                val file = File(settings.customMediaPath)
                if (file.exists()) {
                    LoopingVideoBackground(videoPath = file.absolutePath)
                } else {
                    LiveAuroraCanvas(isDark = isDark)
                }
            }
            BackgroundPreset.CLEAN_SOLID -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.background,
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                )
                            )
                        )
                )
            }
        }

        if (settings.backgroundPreset != BackgroundPreset.CLEAN_SOLID) {
            val scrimColor = if (isDark) Color(0xFF060C0A) else Color(0xFF0A1D18)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor.copy(alpha = settings.backgroundDim))
            )
        }
    }
}

@Composable
private fun LiveAuroraCanvas(isDark: Boolean) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF051814), Color(0xFF092A23), Color(0xFF071318))
                } else {
                    listOf(Color(0xFF0B3B31), Color(0xFF125445), Color(0xFF1A4350))
                }
            )
        )

        // Flowing aurora ribbons
        for (layer in 0..2) {
            val layerPhase = phase + layer * 1.4f
            val baseHeight = h * (0.28f + layer * 0.22f)
            val amp = h * 0.08f
            val path = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseHeight + sin(layerPhase) * amp)
                val steps = 8
                for (i in 1..steps) {
                    val x = w * i / steps
                    val y = baseHeight + sin(layerPhase + i * 0.7f) * amp + cos(layerPhase * 0.5f + i) * (amp * 0.4f)
                    lineTo(x, y)
                }
                lineTo(w, h)
                close()
            }
            val ribbonColor = when (layer) {
                0 -> Color(0xFF18A081).copy(alpha = 0.26f)
                1 -> Color(0xFFE8B954).copy(alpha = 0.16f)
                else -> Color(0xFF287D9C).copy(alpha = 0.22f)
            }
            drawPath(path = path, color = ribbonColor, style = Fill)
        }

        // Drifting radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF5AD6B8).copy(alpha = 0.24f), Color.Transparent),
                center = Offset(w * (0.5f + 0.25f * cos(phase)), h * (0.25f + 0.1f * sin(phase))),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * (0.5f + 0.25f * cos(phase)), h * (0.25f + 0.1f * sin(phase)))
        )
    }
}

private data class StarNode(val xFrac: Float, val yFrac: Float, val radius: Float, val speed: Float, val offset: Float)

@Composable
private fun LiveStarfieldCanvas(isDark: Boolean) {
    val transition = rememberInfiniteTransition(label = "stars")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stars_progress"
    )

    val stars = remember {
        List(58) { i ->
            val seed = (i * 7919 + 104729)
            StarNode(
                xFrac = ((seed * 31) % 1000) / 1000f,
                yFrac = ((seed * 97) % 1000) / 1000f,
                radius = 1.5f + (i % 4) * 1.1f,
                speed = 0.4f + (i % 5) * 0.18f,
                offset = (i * 0.618f) % 1f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF040812), Color(0xFF0A1428), Color(0xFF0D202A))
                } else {
                    listOf(Color(0xFF0C172B), Color(0xFF152946), Color(0xFF123638))
                }
            )
        )

        // Subtle moonlight halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF3D48A).copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.8f, h * 0.16f),
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = Offset(w * 0.8f, h * 0.16f)
        )

        for (star in stars) {
            val y = ((star.yFrac + progress * star.speed) % 1f) * h
            val x = star.xFrac * w
            val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin((progress * 2 * PI * 3 + star.offset * 6.28).toFloat()))
            drawCircle(
                color = Color(0xFFF7F2DF).copy(alpha = twinkle),
                radius = star.radius,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun LiveDawnCanvas(isDark: Boolean) {
    val transition = rememberInfiniteTransition(label = "dawn")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dawn_pulse"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF1B1222), Color(0xFF341E2B), Color(0xFF192420))
                } else {
                    listOf(Color(0xFF282038), Color(0xFF6B3E44), Color(0xFF2F4B43))
                }
            )
        )

        val sunCenter = Offset(
            w * (0.5f + 0.12f * sin(pulse)),
            h * (0.34f + 0.06f * cos(pulse))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF7B963).copy(alpha = 0.42f),
                    Color(0xFFE07368).copy(alpha = 0.18f),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = sunCenter
        )

        // Rolling hills silhouette
        for (hill in 0..1) {
            val baseY = h * (0.72f + hill * 0.11f)
            val path = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseY)
                for (i in 1..6) {
                    val x = w * i / 6f
                    val y = baseY + sin(pulse + i * 0.9f + hill * 2f) * (h * 0.025f)
                    lineTo(x, y)
                }
                lineTo(w, h)
                close()
            }
            drawPath(
                path = path,
                color = if (hill == 0) Color(0xFF142E27).copy(alpha = 0.65f) else Color(0xFF0A1B16).copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun LoopingVideoBackground(videoPath: String) {
    val mediaPlayerHolder = remember { arrayOfNulls<MediaPlayer>(1) }

    DisposableEffect(videoPath) {
        onDispose {
            runCatching {
                mediaPlayerHolder[0]?.stop()
                mediaPlayerHolder[0]?.release()
                mediaPlayerHolder[0] = null
            }
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        startMediaPlayer(this@apply, surfaceTexture, width, height, videoPath, mediaPlayerHolder)
                    }

                    override fun onSurfaceTextureSizeChanged(surfaceTexture: SurfaceTexture, width: Int, height: Int) {
                        val mp = mediaPlayerHolder[0] ?: return
                        applyCenterCropMatrix(this@apply, width, height, mp.videoWidth, mp.videoHeight)
                    }

                    override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                        runCatching {
                            mediaPlayerHolder[0]?.stop()
                            mediaPlayerHolder[0]?.release()
                            mediaPlayerHolder[0] = null
                        }
                        return true
                    }

                    override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                }
            }
        },
        update = { textureView ->
            val st = textureView.surfaceTexture
            if (st != null && mediaPlayerHolder[0] == null) {
                startMediaPlayer(textureView, st, textureView.width, textureView.height, videoPath, mediaPlayerHolder)
            }
        }
    )
}

private fun startMediaPlayer(
    textureView: TextureView,
    surfaceTexture: SurfaceTexture,
    viewWidth: Int,
    viewHeight: Int,
    videoPath: String,
    holder: Array<MediaPlayer?>
) {
    runCatching {
        holder[0]?.release()
        val mp = MediaPlayer().apply {
            setDataSource(videoPath)
            setSurface(Surface(surfaceTexture))
            isLooping = true
            setVolume(0f, 0f)
            setOnPreparedListener { player ->
                applyCenterCropMatrix(textureView, viewWidth, viewHeight, player.videoWidth, player.videoHeight)
                player.start()
            }
            setOnVideoSizeChangedListener { _, vw, vh ->
                applyCenterCropMatrix(textureView, textureView.width, textureView.height, vw, vh)
            }
            prepareAsync()
        }
        holder[0] = mp
    }
}

private fun applyCenterCropMatrix(
    textureView: TextureView,
    viewWidth: Int,
    viewHeight: Int,
    videoWidth: Int,
    videoHeight: Int
) {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
    val sx = viewWidth.toFloat() / videoWidth
    val sy = viewHeight.toFloat() / videoHeight
    val maxScale = maxOf(sx, sy)
    val scaledWidth = videoWidth * maxScale
    val scaledHeight = videoHeight * maxScale
    val dx = (viewWidth - scaledWidth) / 2f
    val dy = (viewHeight - scaledHeight) / 2f
    val matrix = Matrix().apply {
        setScale(scaledWidth / viewWidth, scaledHeight / viewHeight)
        postTranslate(dx, dy)
    }
    textureView.setTransform(matrix)
}
