package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Audio manager for Shark Online.
 * Plays the bundled looping soundtrack (Submerged Intent) via MediaPlayer
 * plus low-latency procedural PCM SFX for bites, splashes, dashes, and powers.
 */
class SoundManager(private val appContext: Context? = null) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var ambientJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private val playerLock = Any()
    @Volatile private var isPreparing = false
    @Volatile private var isPrepared = false

    @Volatile
    private var _musicVolume: Float = 0.80f
    var musicVolume: Float
        get() = _musicVolume
        set(value) {
            val clamped = value.coerceIn(0f, 1f)
            _musicVolume = clamped
            synchronized(playerLock) {
                try {
                    if (isPrepared) {
                        mediaPlayer?.setVolume(clamped, clamped)
                        if (musicStarted && !isPausedByLifecycle) {
                            if (clamped <= 0.01f && mediaPlayer?.isPlaying == true) {
                                mediaPlayer?.pause()
                            } else if (clamped > 0.01f && mediaPlayer?.isPlaying == false) {
                                mediaPlayer?.start()
                            }
                        }
                    }
                } catch (e: Throwable) {
                    android.util.Log.w("SoundManager", "Volume update error: ${e.message}")
                }
            }
        }

    @Volatile var sfxVolume: Float = 0.85f
    @Volatile private var currentBiomeId: String = "ocean"
    @Volatile private var isReleased = false
    @Volatile private var musicStarted = false
    @Volatile private var isPausedByLifecycle = false

    private val sampleRate = 22050

    fun setBiome(biomeId: String) {
        currentBiomeId = biomeId
    }

    private fun requestMusicAudioFocus(ctx: Context) {
        runCatching {
            val audioMgr = ctx.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager ?: return
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val req = android.media.AudioFocusRequest.Builder(android.media.AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(true)
                    .setOnAudioFocusChangeListener { change ->
                        synchronized(playerLock) {
                            runCatching {
                                when (change) {
                                    android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                                    android.media.AudioManager.AUDIOFOCUS_LOSS -> {
                                        if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
                                    }
                                    android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                                        mediaPlayer?.setVolume(_musicVolume * 0.25f, _musicVolume * 0.25f)
                                    }
                                    android.media.AudioManager.AUDIOFOCUS_GAIN -> {
                                        if (isPrepared && !isPausedByLifecycle && _musicVolume > 0.01f) {
                                            mediaPlayer?.setVolume(_musicVolume, _musicVolume)
                                            if (mediaPlayer?.isPlaying == false) mediaPlayer?.start()
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .build()
                audioMgr.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                audioMgr.requestAudioFocus(
                    null,
                    android.media.AudioManager.STREAM_MUSIC,
                    android.media.AudioManager.AUDIOFOCUS_GAIN
                )
            }
        }
    }

    fun startAmbientMusic() {
        if (isReleased) return
        musicStarted = true
        val ctx = appContext
        if (ctx != null) {
            synchronized(playerLock) {
                if (mediaPlayer != null) {
                    try {
                        if (isPrepared) {
                            mediaPlayer?.setVolume(_musicVolume, _musicVolume)
                            if (!isPausedByLifecycle && _musicVolume > 0.01f && mediaPlayer?.isPlaying == false) {
                                requestMusicAudioFocus(ctx.applicationContext)
                                mediaPlayer?.start()
                            }
                        }
                    } catch (e: Throwable) {
                        android.util.Log.w("SoundManager", "Resume existing player failed: ${e.message}")
                    }
                    return
                }
                if (isPreparing) return
                isPreparing = true
                try {
                    val appCtx = ctx.applicationContext
                    requestMusicAudioFocus(appCtx)
                    val mp = MediaPlayer()
                    mp.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    val afd = appCtx.resources.openRawResourceFd(R.raw.submerged_intent)
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                    mp.isLooping = true
                    mp.setOnPreparedListener { prepared ->
                        synchronized(playerLock) {
                            isPreparing = false
                            isPrepared = true
                            try {
                                prepared.setVolume(_musicVolume, _musicVolume)
                                if (!isReleased && !isPausedByLifecycle && _musicVolume > 0.01f) {
                                    prepared.start()
                                }
                            } catch (e: Throwable) {
                                android.util.Log.e("SoundManager", "Failed to start prepared music: ${e.message}")
                            }
                        }
                    }
                    mp.setOnErrorListener { _, what, extra ->
                        android.util.Log.e("SoundManager", "MediaPlayer error what=$what extra=$extra")
                        synchronized(playerLock) {
                            isPreparing = false
                            isPrepared = false
                            runCatching { mp.release() }
                            mediaPlayer = null
                        }
                        startProceduralAmbientFallback()
                        true
                    }
                    mediaPlayer = mp
                    mp.prepareAsync()
                    return
                } catch (e: Throwable) {
                    android.util.Log.e("SoundManager", "Failed preparing R.raw.submerged_intent: ${e.message}")
                    isPreparing = false
                    isPrepared = false
                    runCatching { mediaPlayer?.release() }
                    mediaPlayer = null
                }
            }
        }
        startProceduralAmbientFallback()
    }

    fun restartAmbientMusic() {
        synchronized(playerLock) {
            isPreparing = false
            isPrepared = false
            runCatching {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            }
            mediaPlayer = null
        }
        isPausedByLifecycle = false
        ambientJob?.cancel()
        startAmbientMusic()
    }

    private fun startProceduralAmbientFallback() {
        if (ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            var step = 0
            while (isActive && !isReleased) {
                val vol = _musicVolume
                if (vol > 0.02f && !isPausedByLifecycle) {
                    val notes = when (currentBiomeId) {
                        "volcano" -> floatArrayOf(110f, 116.5f, 130.8f, 164.8f, 146.8f, 110f)
                        "arctic" -> floatArrayOf(261.6f, 329.6f, 392.0f, 493.9f, 392.0f, 311.1f)
                        "coral", "beach" -> floatArrayOf(196f, 246.9f, 293.7f, 329.6f, 293.7f, 246.9f)
                        "sunken", "ocean" -> floatArrayOf(130.8f, 155.6f, 196.0f, 174.6f, 130.8f, 116.5f)
                        else -> floatArrayOf(146.8f, 174.6f, 220.0f, 261.6f, 220.0f, 174.6f)
                    }
                    val baseFreq = notes[step % notes.size]
                    playAmbientPad(baseFreq, 1.55f, vol * 0.16f)
                }
                step++
                delay(1500L)
            }
        }
    }

    fun pauseMusic() {
        isPausedByLifecycle = true
        synchronized(playerLock) {
            try {
                if (isPrepared && mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                }
            } catch (_: Throwable) {
            }
        }
    }

    fun resumeMusic() {
        isPausedByLifecycle = false
        if (isReleased) return
        if (!musicStarted || (mediaPlayer == null && !isPreparing)) {
            startAmbientMusic()
            return
        }
        synchronized(playerLock) {
            try {
                if (isPrepared && mediaPlayer != null && _musicVolume > 0.01f && mediaPlayer?.isPlaying == false) {
                    appContext?.applicationContext?.let { requestMusicAudioFocus(it) }
                    mediaPlayer?.setVolume(_musicVolume, _musicVolume)
                    mediaPlayer?.start()
                }
            } catch (_: Throwable) {
            }
        }
    }

    fun playBite() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playFilteredNoise(0.14f, vol * 0.45f, lowPass = 0.35f)
            playToneSweep(190f, 68f, 0.13f, vol * 0.42f)
        }
    }

    fun playEat() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playToneSweep(320f, 620f, 0.09f, vol * 0.26f)
            delay(50)
            playToneSweep(540f, 820f, 0.08f, vol * 0.22f)
        }
    }

    fun playCoin() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playToneSweep(988f, 1318f, 0.12f, vol * 0.24f)
        }
    }

    fun playSplash() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playFilteredNoise(0.28f, vol * 0.32f, lowPass = 0.22f)
        }
    }

    fun playDash() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playToneSweep(280f, 90f, 0.22f, vol * 0.34f)
            playFilteredNoise(0.20f, vol * 0.22f, lowPass = 0.18f)
        }
    }

    fun playRoar() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playToneSweep(170f, 58f, 0.55f, vol * 0.45f)
            playFilteredNoise(0.48f, vol * 0.30f, lowPass = 0.14f)
        }
    }

    fun playPower(powerId: String) {
        when (powerId) {
            "dash" -> playDash()
            "super_bite", "venom_bite" -> playBite()
            "sonic_roar", "tail_slam" -> playRoar()
            "ice_freeze" -> scope.launch {
                val vol = sfxVolume
                if (vol > 0.02f) playToneSweep(1400f, 520f, 0.30f, vol * 0.28f)
            }
            "fire_breath" -> scope.launch {
                val vol = sfxVolume
                if (vol > 0.02f) playFilteredNoise(0.42f, vol * 0.36f, lowPass = 0.26f)
            }
            "shield" -> scope.launch {
                val vol = sfxVolume
                if (vol > 0.02f) playToneSweep(440f, 880f, 0.28f, vol * 0.26f)
            }
            else -> playDash()
        }
    }

    fun playLevelUp() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            val chord = listOf(523.3f, 659.3f, 784.0f, 1046.5f)
            chord.forEach { freq ->
                playToneSweep(freq, freq * 1.02f, 0.16f, vol * 0.26f)
                delay(90)
            }
        }
    }

    fun playClick() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playToneSweep(680f, 460f, 0.045f, vol * 0.14f)
        }
    }

    fun playHit() {
        val vol = sfxVolume
        if (vol <= 0.02f) return
        scope.launch {
            playToneSweep(120f, 48f, 0.16f, vol * 0.36f)
        }
    }

    private fun playAmbientPad(freq: Float, durationSec: Float, volume: Float) {
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = sin(PI * (i.toDouble() / count)).toFloat()
            val wave = (
                sin(2.0 * PI * freq * t) * 0.55 +
                    sin(2.0 * PI * (freq * 1.5) * t) * 0.25 +
                    sin(2.0 * PI * (freq * 0.5) * t) * 0.20
                ).toFloat()
            samples[i] = (wave * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        writePcm(samples)
    }

    private fun playToneSweep(startHz: Float, endHz: Float, durationSec: Float, volume: Float) {
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val hz = startHz + (endHz - startHz) * p
            phase += 2.0 * PI * hz / sampleRate
            val env = (1f - p) * exp(-2.0 * p).toFloat()
            samples[i] = (sin(phase) * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        writePcm(samples)
    }

    private fun playFilteredNoise(durationSec: Float, volume: Float, lowPass: Float) {
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        var prev = 0f
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val env = sin(PI * p).toFloat() * (1f - p * 0.4f)
            val white = Random.nextFloat() * 2f - 1f
            prev += lowPass * (white - prev)
            samples[i] = (prev * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
        writePcm(samples)
    }

    private fun writePcm(samples: ShortArray) {
        if (isReleased || samples.isEmpty()) return
        try {
            val byteLen = samples.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(byteLen)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep((samples.size * 1000L / sampleRate) + 30L)
            track.release()
        } catch (_: Throwable) {
            // AudioTrack may be unavailable in headless tests; fail silently.
        }
    }

    fun release() {
        isReleased = true
        ambientJob?.cancel()
        synchronized(playerLock) {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Throwable) {
            }
            mediaPlayer = null
        }
    }
}
