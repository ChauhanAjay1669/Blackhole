package com.lastwave.app.ui.dj

import android.content.Context
import android.media.audiofx.Equalizer
import android.net.Uri
import androidx.annotation.OptIn
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.lastwave.app.data.music.InnerTubeMusicApi
import com.lastwave.app.playback.ChunkedRangeDataSource
import com.lastwave.app.playback.PlayableTrack
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class DjDeckState(
    val track: PlayableTrack? = null,
    val isLoading: Boolean = false,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val tempo: Float = 1f,
    val lowGain: Float = 0f,
    val midGain: Float = 0f,
    val highGain: Float = 0f,
    val hotCues: List<Long?> = listOf(null, null, null, null),
    val error: String? = null,
)

@Immutable
data class DjStudioState(
    val deckA: DjDeckState = DjDeckState(),
    val deckB: DjDeckState = DjDeckState(),
    val crossfader: Float = 0.5f,
)

@OptIn(UnstableApi::class)
@HiltViewModel
class DjStudioViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val innerTubeMusicApi: InnerTubeMusicApi,
    private val okHttpClient: OkHttpClient,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DjStudioState())
    val uiState: StateFlow<DjStudioState> = _uiState.asStateFlow()

    private val audioAttrs = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .build()

    private val deckAPlayer: ExoPlayer = createDeckPlayer(0)
    private val deckBPlayer: ExoPlayer = createDeckPlayer(1)
    private val equalizers = arrayOfNulls<Equalizer>(2)

    init {
        viewModelScope.launch {
            while (isActive) {
                if (deckAPlayer.isPlaying || deckBPlayer.isPlaying) {
                    _uiState.update { state ->
                        state.copy(
                            deckA = state.deckA.copy(
                                positionMs = deckAPlayer.currentPosition.coerceAtLeast(0L),
                                durationMs = deckAPlayer.duration.takeIf { it > 0 } ?: state.deckA.durationMs,
                                isPlaying = deckAPlayer.isPlaying,
                            ),
                            deckB = state.deckB.copy(
                                positionMs = deckBPlayer.currentPosition.coerceAtLeast(0L),
                                durationMs = deckBPlayer.duration.takeIf { it > 0 } ?: state.deckB.durationMs,
                                isPlaying = deckBPlayer.isPlaying,
                            ),
                        )
                    }
                }
                delay(50L)
            }
        }
        applyCrossfaderVolumes(0.5f)
    }

    private fun createDeckPlayer(deckIndex: Int): ExoPlayer =
        ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttrs, false)
            .build()
            .apply {
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        updateDeck(deckIndex) { it.copy(isPlaying = isPlaying) }
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY) {
                            attachEqualizer(deckIndex, audioSessionId)
                            updateDeck(deckIndex) {
                                it.copy(
                                    isLoading = false,
                                    durationMs = duration.takeIf { d -> d > 0 } ?: it.durationMs,
                                )
                            }
                        }
                    }
                })
            }

    private fun attachEqualizer(deckIndex: Int, sessionId: Int) {
        if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId == 0) return
        if (equalizers[deckIndex] != null) return
        runCatching {
            equalizers[deckIndex] = Equalizer(0, sessionId).apply { enabled = true }
        }
    }

    private fun playerFor(deckIndex: Int): ExoPlayer = if (deckIndex == 0) deckAPlayer else deckBPlayer

    private fun updateDeck(deckIndex: Int, transform: (DjDeckState) -> DjDeckState) {
        _uiState.update { state ->
            if (deckIndex == 0) state.copy(deckA = transform(state.deckA))
            else state.copy(deckB = transform(state.deckB))
        }
    }

    fun loadTrack(deckIndex: Int, track: PlayableTrack) {
        updateDeck(deckIndex) {
            DjDeckState(
                track = track,
                isLoading = true,
                durationMs = track.durationMs ?: 0L,
            )
        }
        viewModelScope.launch {
            try {
                val player = playerFor(deckIndex)
                val directUrl = track.playbackUrl?.takeIf { it.isNotBlank() }
                if (directUrl != null) {
                    val factory = DefaultDataSource.Factory(context)
                    val mediaSource = DefaultMediaSourceFactory(factory)
                        .createMediaSource(MediaItem.fromUri(Uri.parse(directUrl)))
                    player.setMediaSource(mediaSource)
                    player.prepare()
                    player.playWhenReady = false
                } else {
                    val videoId = track.videoId?.takeIf { it.isNotBlank() }
                        ?: throw IllegalStateException("No playable source for ${track.title}")
                    val stream = withContext(Dispatchers.IO) {
                        innerTubeMusicApi.resolveAudioStream(videoId)
                    }
                    val httpFactory = OkHttpDataSource.Factory(okHttpClient)
                        .setUserAgent(stream.userAgent)
                        .apply {
                            if (stream.requestHeaders.isNotEmpty()) {
                                setDefaultRequestProperties(stream.requestHeaders)
                            }
                        }
                    val chunkedFactory = DataSource.Factory {
                        ChunkedRangeDataSource(httpFactory.createDataSource())
                    }
                    val mediaSource = DefaultMediaSourceFactory(chunkedFactory)
                        .createMediaSource(MediaItem.fromUri(Uri.parse(stream.url)))
                    player.setMediaSource(mediaSource)
                    player.prepare()
                    player.playWhenReady = false
                }
            } catch (e: Exception) {
                updateDeck(deckIndex) {
                    it.copy(isLoading = false, error = e.message ?: "Failed to load track")
                }
            }
        }
    }

    fun togglePlay(deckIndex: Int) {
        val player = playerFor(deckIndex)
        if (player.playbackState == Player.STATE_IDLE) return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun seekTo(deckIndex: Int, positionMs: Long) {
        val player = playerFor(deckIndex)
        val clamped = positionMs.coerceIn(0L, player.duration.takeIf { it > 0 } ?: Long.MAX_VALUE)
        player.seekTo(clamped)
        updateDeck(deckIndex) { it.copy(positionMs = clamped) }
    }

    fun nudge(deckIndex: Int, deltaMs: Long) {
        val player = playerFor(deckIndex)
        seekTo(deckIndex, player.currentPosition + deltaMs)
    }

    fun cueReturn(deckIndex: Int) {
        val player = playerFor(deckIndex)
        player.pause()
        seekTo(deckIndex, 0L)
    }

    fun setTempo(deckIndex: Int, speed: Float) {
        val clamped = speed.coerceIn(0.85f, 1.15f)
        playerFor(deckIndex).playbackParameters = PlaybackParameters(clamped, 1f)
        updateDeck(deckIndex) { it.copy(tempo = clamped) }
    }

    fun setCrossfader(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _uiState.update { it.copy(crossfader = clamped) }
        applyCrossfaderVolumes(clamped)
    }

    private fun applyCrossfaderVolumes(x: Float) {
        val angle = x * (PI / 2.0)
        deckAPlayer.volume = cos(angle).toFloat().coerceIn(0f, 1f)
        deckBPlayer.volume = sin(angle).toFloat().coerceIn(0f, 1f)
    }

    fun triggerHotCue(deckIndex: Int, padIndex: Int) {
        val deck = if (deckIndex == 0) _uiState.value.deckA else _uiState.value.deckB
        val existing = deck.hotCues.getOrNull(padIndex)
        if (existing != null) {
            seekTo(deckIndex, existing)
        } else {
            val pos = playerFor(deckIndex).currentPosition.coerceAtLeast(0L)
            updateDeck(deckIndex) { state ->
                val updated = state.hotCues.toMutableList()
                updated[padIndex] = pos
                state.copy(hotCues = updated)
            }
        }
    }

    fun clearHotCue(deckIndex: Int, padIndex: Int) {
        updateDeck(deckIndex) { state ->
            val updated = state.hotCues.toMutableList()
            updated[padIndex] = null
            state.copy(hotCues = updated)
        }
    }

    fun setDeckEq(deckIndex: Int, low: Float, mid: Float, high: Float) {
        updateDeck(deckIndex) { it.copy(lowGain = low, midGain = mid, highGain = high) }
        val eq = equalizers[deckIndex] ?: return
        runCatching {
            val bands = eq.numberOfBands.toInt()
            if (bands <= 0) return
            val range = eq.bandLevelRange
            val minMb = range[0].toInt()
            val maxMb = range[1].toInt()
            for (band in 0 until bands) {
                val freq = eq.getCenterFreq(band.toShort()) / 1000
                val norm = when {
                    freq < 250 -> low
                    freq < 2500 -> mid
                    else -> high
                }.coerceIn(-1f, 1f)
                val targetMb = if (norm >= 0f) (norm * maxMb).toInt() else (-norm * minMb).toInt()
                eq.setBandLevel(band.toShort(), targetMb.coerceIn(minMb, maxMb).toShort())
            }
        }
    }

    override fun onCleared() {
        equalizers.forEach { runCatching { it?.release() } }
        deckAPlayer.release()
        deckBPlayer.release()
        super.onCleared()
    }
}
