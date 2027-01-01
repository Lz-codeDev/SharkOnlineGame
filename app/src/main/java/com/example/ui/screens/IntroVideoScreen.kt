package com.example.ui.screens

import android.media.MediaPlayer
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import kotlinx.coroutines.delay
import kotlin.math.max

/**
 * Full-screen edge-to-edge intro video splash (`res/raw/intro_shark.mp4`).
 * Scales with aspect-fill cropping so there are zero black bars or square frames.
 */
@Composable
fun IntroVideoScreen(
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    var finished by remember { mutableStateOf(false) }
    var videoAspect by remember { mutableFloatStateOf(16f / 9f) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    fun completeOnce() {
        if (!finished) {
            finished = true
            onFinished()
        }
    }

    // Safety timeout in case an emulator codec skips OnCompletionListener
    LaunchedEffect(Unit) {
        delay(5200L)
        completeOnce()
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020C1A))
            .clipToBounds()
            .clickable { completeOnce() }
            .testTag("intro_video_screen"),
        contentAlignment = Alignment.Center
    ) {
        val boxW = maxWidth.value.coerceAtLeast(1f)
        val boxH = maxHeight.value.coerceAtLeast(1f)
        val screenAspect = boxW / boxH
        val targetW: Float
        val targetH: Float
        if (videoAspect >= screenAspect) {
            // Video is wider than screen: match height and crop sides slightly
            targetH = boxH
            targetW = boxH * videoAspect
        } else {
            // Video is taller than screen: match width and crop top/bottom slightly
            targetW = boxW
            targetH = boxW / videoAspect.coerceAtLeast(0.1f)
        }
        val fillScale = max(1f, max(boxW / targetW.coerceAtLeast(1f), boxH / targetH.coerceAtLeast(1f)))

        AndroidView(
            modifier = Modifier.requiredSize(
                width = (targetW * fillScale).dp,
                height = (targetH * fillScale).dp
            ),
            factory = { ctx ->
                VideoView(ctx).apply {
                    videoViewRef = this
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    val uri = Uri.parse("android.resource://${ctx.packageName}/${R.raw.intro_shark}")
                    setVideoURI(uri)
                    setOnPreparedListener { mp ->
                        mp.isLooping = false
                        if (mp.videoWidth > 0 && mp.videoHeight > 0) {
                            videoAspect = mp.videoWidth.toFloat() / mp.videoHeight.toFloat()
                        }
                        runCatching {
                            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING)
                        }
                        start()
                    }
                    setOnCompletionListener {
                        completeOnce()
                    }
                    setOnErrorListener { _, _, _ ->
                        completeOnce()
                        true
                    }
                    requestFocus()
                }
            }
        )

        // Subtle skip pill button in bottom-right corner (>=48dp touch target)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 22.dp, bottom = 18.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0x9902182C))
                .border(1.2.dp, SharkCyan.copy(alpha = 0.72f), RoundedCornerShape(24.dp))
                .clickable { completeOnce() }
                .padding(horizontal = 20.dp)
                .testTag("intro_skip_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SALTAR",
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }
    }
}
