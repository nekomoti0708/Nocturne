package com.example.nocturne

import android.content.ComponentName
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.PlayerView
import java.util.concurrent.CancellationException
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executor

/**
 * プレイヤーおよびオーディオエフェクト（EQなど）を操作・監視するためのコントローラー
 */
actual object PlayerController {
    internal var player by mutableStateOf<ExoPlayer?>(null)
        private set
    var equalizer: Equalizer? = null
        private set
    var bassBoost: BassBoost? = null
        private set
    var virtualizer: Virtualizer? = null
        private set

    actual var currentPositionMs by mutableLongStateOf(0L)
    actual var durationMs by mutableLongStateOf(0L)
    actual var progress by mutableFloatStateOf(0f)
    actual var isPlaying by mutableStateOf(false)
    actual var isEnded by mutableStateOf(false)

    private var _volume by mutableFloatStateOf(1.0f)
    actual var volume: Float
        get() = _volume
        set(value) {
            val clamped = value.coerceIn(0f, 1f)
            _volume = clamped
            player?.volume = clamped
        }

    private var _playbackSpeed by mutableFloatStateOf(1.0f)
    actual var playbackSpeed: Float
        get() = _playbackSpeed
        set(value) {
            val clamped = value.coerceIn(0.25f, 3.0f)
            _playbackSpeed = clamped
            player?.playbackParameters = PlaybackParameters(clamped)
        }

    // --- AudioFx (EQ) 状態 ---
    actual var isEqEnabled by mutableStateOf(false)
    actual var numberOfBands by mutableStateOf<Short>(0)
    actual var bandLevelRange by mutableStateOf(Pair<Short, Short>(-1500, 1500)) // (min, max) in mB
    actual var presetNames by mutableStateOf<List<String>>(emptyList())
    actual var currentPreset by mutableStateOf<Short>(-1)
    actual var bandLevels by mutableStateOf<Map<Short, Short>>(emptyMap())

    // 3バンド音質調整 State (低音, 中音, 高音)
    private var _bassLevel by mutableFloatStateOf(0f)
    actual var bassLevel: Float
        get() = _bassLevel
        set(value) {
            val clampedDb = value.coerceIn(-15f, 15f)
            _bassLevel = clampedDb
            val mB = (clampedDb * 100).toInt().toShort()
            val num = numberOfBands.toInt()
            if (num >= 5) {
                setBandLevel(0, mB)
                setBandLevel(1, mB)
            } else if (num > 0) {
                setBandLevel(0, mB)
            }
        }

    private var _midLevel by mutableFloatStateOf(0f)
    actual var midLevel: Float
        get() = _midLevel
        set(value) {
            val clampedDb = value.coerceIn(-15f, 15f)
            _midLevel = clampedDb
            val mB = (clampedDb * 100).toInt().toShort()
            val num = numberOfBands.toInt()
            if (num >= 5) {
                setBandLevel(2, mB)
            } else if (num >= 2) {
                setBandLevel(1, mB)
            }
        }

    private var _trebleLevel by mutableFloatStateOf(0f)
    actual var trebleLevel: Float
        get() = _trebleLevel
        set(value) {
            val clampedDb = value.coerceIn(-15f, 15f)
            _trebleLevel = clampedDb
            val mB = (clampedDb * 100).toInt().toShort()
            val num = numberOfBands.toInt()
            if (num >= 5) {
                setBandLevel(3, mB)
                setBandLevel(4, mB)
            } else if (num > 2) {
                for (i in 2 until num) {
                    setBandLevel(i.toShort(), mB)
                }
            }
        }

    // --- コントロールメソッド ---

    actual fun play() {
        isEnded = false
        player?.play()
    }

    actual fun pause() {
        player?.pause()
    }

    actual fun stop() {
        val p = player
        if (p != null) {
            p.stop()
            p.clearMediaItems()
        }
        currentUrl = ""
        pendingUrl = ""
        currentPositionMs = 0L
        durationMs = 0L
        progress = 0f
        isPlaying = false
        isEnded = false
    }

    actual fun togglePlayPause() {
        val p = player ?: return
        if (p.isPlaying) p.pause() else p.play()
    }

    actual fun seekTo(positionMs: Long) {
        val p = player ?: return
        isEnded = false
        val target = positionMs.coerceIn(0L, durationMs.coerceAtLeast(0L))
        p.seekTo(target)
        currentPositionMs = target
        if (durationMs > 0) {
            progress = (target.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        }
    }

    actual fun seekToFraction(fraction: Float) {
        val frac = fraction.coerceIn(0f, 1f)
        progress = frac
        if (durationMs > 0) {
            val targetMs = (durationMs * frac).toLong()
            seekTo(targetMs)
        }
    }

    actual fun formatTime(millis: Long): String {
        val totalSeconds = (millis / 1000).coerceAtLeast(0)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }

    fun updateVolume(vol: Float) {
        volume = vol
    }

    fun updatePlaybackSpeed(speed: Float) {
        playbackSpeed = speed
    }

    // --- AudioFx (イコライザー) 関連操作 ---

    actual fun setEqualizerEnabled(enabled: Boolean) {
        try {
            equalizer?.enabled = enabled
            isEqEnabled = equalizer?.enabled == true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 指定バンドの中心周波数 (Hz) を取得
     */
    actual fun getCenterFreq(band: Short): Int {
        return try {
            (equalizer?.getCenterFreq(band) ?: 0) / 1000
        } catch (e: Exception) {
            0
        }
    }

    /**
     * 指定バンドのレベル (mB) を取得
     */
    actual fun getBandLevel(band: Short): Short {
        return try {
            equalizer?.getBandLevel(band) ?: 0
        } catch (e: Exception) {
            0
        }
    }

    /**
     * 指定バンドのレベル (mB) を設定
     */
    actual fun setBandLevel(band: Short, level: Short) {
        try {
            val range = bandLevelRange
            val clampedLevel = level.coerceIn(range.first, range.second)
            equalizer?.setBandLevel(band, clampedLevel)
            bandLevels = bandLevels.toMutableMap().apply {
                put(band, clampedLevel)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }



    /**
     * プリセットの適用
     */
    actual fun usePreset(presetIndex: Short) {
        try {
            equalizer?.usePreset(presetIndex)
            currentPreset = presetIndex
            updateBandLevelsFromEqualizer()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * バスブースト強度設定 (0〜1000)
     */
    actual fun setBassBoostStrength(strength: Short) {
        try {
            bassBoost?.apply {
                if (!enabled) enabled = true
                setStrength(strength.coerceIn(0, 1000))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * バーチャライザー強度設定 (0〜1000)
     */
    actual fun setVirtualizerStrength(strength: Short) {
        try {
            virtualizer?.apply {
                if (!enabled) enabled = true
                setStrength(strength.coerceIn(0, 1000))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- 内部バインド・更新・解放 ---

    private var currentUrl: String = ""
    private var pendingUrl: String = ""
    private var sessionConnected = false

    private var updateHandler: Handler? = null
    private var updateRunnable: Runnable? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updatePlaybackState()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            updatePlaybackState()
        }

        @OptIn(UnstableApi::class)
        override fun onAudioSessionIdChanged(audioSessionId: Int) {
            initAudioFx(audioSessionId)
        }
    }

    fun playUrl(url: String) {
        if (url.isEmpty()) {
            stop()
            return
        }
        val p = player
        if (p == null || !sessionConnected) {
            pendingUrl = url
            return
        }
        setUrl(p, url)
    }

    internal fun onSessionConnected() {
        sessionConnected = true
        val p = player ?: return
        val urlToPlay = pendingUrl.ifEmpty { currentUrl }
        if (urlToPlay.isNotEmpty()) {
            setUrl(p, urlToPlay)
        }
    }

    internal fun onSessionDisconnected() {
        sessionConnected = false
    }

    private fun setUrl(player: ExoPlayer, url: String) {
        if (currentUrl != url || player.mediaItemCount == 0) {
            currentUrl = url
            pendingUrl = ""
            isEnded = false
            player.setMediaItem(createMediaItem(url))
            player.prepare()
            player.playWhenReady = true
        }
    }

    private fun createMediaItem(url: String): MediaItem {
        val title = Uri.parse(url).lastPathSegment
            ?.takeIf { it.isNotBlank() }
            ?: "Nocturne"

        return MediaItem.Builder()
            .setUri(url)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .build()
            )
            .build()
    }

    @OptIn(UnstableApi::class)
    internal fun attachPlayer(exoPlayer: ExoPlayer) {
        this.player = exoPlayer
        exoPlayer.volume = volume
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)

        exoPlayer.addListener(playerListener)
        startUpdateHandler()

        if (sessionConnected) onSessionConnected() else updatePlaybackState()

        val sessionId = exoPlayer.audioSessionId
        if (sessionId > 0) {
            initAudioFx(sessionId)
        }
    }

    private fun startUpdateHandler() {
        stopUpdateHandler()
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                updatePlaybackState()
                handler.postDelayed(this, 200)
            }
        }
        updateHandler = handler
        updateRunnable = runnable
        handler.post(runnable)
    }

    private fun stopUpdateHandler() {
        updateRunnable?.let { updateHandler?.removeCallbacks(it) }
        updateHandler = null
        updateRunnable = null
    }

    internal fun initAudioFx(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        try {
            releaseAudioFx()

            val eq = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
            equalizer = eq
            isEqEnabled = eq.enabled
            numberOfBands = eq.numberOfBands
            val range = eq.bandLevelRange
            if (range.size >= 2) {
                bandLevelRange = Pair(range[0], range[1])
            }
            val presets = mutableListOf<String>()
            for (i in 0 until eq.numberOfPresets) {
                presets.add(eq.getPresetName(i.toShort()))
            }
            presetNames = presets
            updateBandLevelsFromEqualizer()

            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = true
            }
            virtualizer = Virtualizer(0, audioSessionId).apply {
                enabled = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateBandLevelsFromEqualizer() {
        val eq = equalizer ?: return
        val map = mutableMapOf<Short, Short>()
        for (i in 0 until eq.numberOfBands) {
            val band = i.toShort()
            map[band] = eq.getBandLevel(band)
        }
        bandLevels = map

        val num = eq.numberOfBands.toInt()
        if (num >= 5) {
            val lowMb = (eq.getBandLevel(0) + eq.getBandLevel(1)) / 2f
            val midMb = eq.getBandLevel(2).toFloat()
            val highMb = (eq.getBandLevel(3) + eq.getBandLevel(4)) / 2f

            _bassLevel = lowMb / 100f
            _midLevel = midMb / 100f
            _trebleLevel = highMb / 100f
        } else if (num > 0) {
            _bassLevel = (eq.getBandLevel(0)) / 100f
            if (num > 1) _midLevel = (eq.getBandLevel(1)) / 100f
            if (num > 2) _trebleLevel = (eq.getBandLevel(2)) / 100f
        }
    }

    internal fun updatePlaybackState() {
        val p = player ?: return
        val pos = p.currentPosition.coerceAtLeast(0L)
        val dur = p.duration.coerceAtLeast(0L)
        currentPositionMs = pos
        durationMs = dur

        val state = p.playbackState
        isEnded = (state == Player.STATE_ENDED)
        // シーク中やバッファリング時でも、ユーザーが再生指定していて終了していなければ isPlaying を true に保つ
        isPlaying = p.playWhenReady && state != Player.STATE_ENDED

        if (dur > 0) {
            progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
        }
    }

    internal fun detachPlayer() {
        stopUpdateHandler()
        player?.removeListener(playerListener)
        releaseAudioFx()
        player = null
        sessionConnected = false
        currentUrl = ""
        pendingUrl = ""
        currentPositionMs = 0L
        durationMs = 0L
        progress = 0f
        isPlaying = false
        isEnded = false
    }

    private fun releaseAudioFx() {
        try {
            equalizer?.release()
            bassBoost?.release()
            virtualizer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            equalizer = null
            bassBoost = null
            virtualizer = null
            isEqEnabled = false
            numberOfBands = 0
            presetNames = emptyList()
            bandLevels = emptyMap()
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
actual fun MediaPlayer(
    url: String,
    modifier: Modifier
) {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }

    DisposableEffect(appContext) {
        val sessionToken = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )
        val controllerFuture = MediaController.Builder(appContext, sessionToken).buildAsync()
        val mainHandler = Handler(Looper.getMainLooper())
        var disposed = false

        controllerFuture.addListener(
            {
                if (!disposed) {
                    try {
                        controllerFuture.get()
                        PlayerController.onSessionConnected()
                    } catch (e: CancellationException) {
                        if (!controllerFuture.isCancelled) {
                            Log.e("MediaPlayer", "Playback session connection was cancelled", e)
                        }
                    } catch (e: ExecutionException) {
                        Log.e(
                            "MediaPlayer",
                            "Failed to connect to PlaybackService",
                            e.cause ?: e
                        )
                    } catch (e: InterruptedException) {
                        Thread.currentThread().interrupt()
                        Log.e("MediaPlayer", "Interrupted while connecting to PlaybackService", e)
                    }
                }
            },
            Executor { command -> mainHandler.post(command) }
        )

        onDispose {
            disposed = true
            PlayerController.onSessionDisconnected()
            MediaController.releaseFuture(controllerFuture)
        }
    }

    LaunchedEffect(url) {
        if (url.isNotEmpty()) {
            PlayerController.playUrl(url)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(
                com.example.nocturne.shared.R.layout.media_player_view,
                null,
                false
            ) as PlayerView
            view.apply {
                this.player = PlayerController.player
                useController = false        // コントローラーUIを一切出さない
                controllerAutoShow = false   // 自動表示をオフ
                keepScreenOn = true          // 画面非消灯の維持
            }
        },
        update = {
            it.player = PlayerController.player
        }
    )
}

@Composable
actual fun VideoPlayer(
    url: String,
    modifier: Modifier
) {
    MediaPlayer(url, modifier)
}
