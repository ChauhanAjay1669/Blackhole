package com.lastwave.app.ui.dj

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lastwave.app.playback.PlayableTrack
import com.lastwave.app.ui.common.ArtworkImage
import com.lastwave.app.ui.player.LocalMusicPlayer
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DjStudioScreen(
    onBack: () -> Unit,
    viewModel: DjStudioViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val playerState by LocalMusicPlayer.current.state.collectAsStateWithLifecycle()
    var pickingForDeck by remember { mutableStateOf<Int?>(null) }

    val availableTracks = remember(playerState.current, playerState.queue) {
        buildList {
            playerState.current?.let { add(it) }
            playerState.queue.forEach { t ->
                if (none { it.videoId == t.videoId && it.title == t.title }) add(t)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "DJ Studio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Dual-Deck Live Mixer",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FilledTonalButton(
                    onClick = { pickingForDeck = 0 },
                    shape = RoundedCornerShape(50),
                ) {
                    Icon(Icons.Filled.LibraryMusic, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Load Queue")
                }
            }
        },
        bottomBar = {
            CrossfaderBar(
                crossfader = state.crossfader,
                onCrossfaderChange = viewModel::setCrossfader,
                onReset = { viewModel.setCrossfader(0.5f) },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            val isWide = maxWidth >= 680.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DjDeckCard(
                        label = "DECK A",
                        accent = MaterialTheme.colorScheme.primary,
                        deck = state.deckA,
                        onLoadClick = { pickingForDeck = 0 },
                        onTogglePlay = { viewModel.togglePlay(0) },
                        onCueReturn = { viewModel.cueReturn(0) },
                        onSeek = { viewModel.seekTo(0, it) },
                        onNudge = { viewModel.nudge(0, it) },
                        onTempoChange = { viewModel.setTempo(0, it) },
                        onHotCue = { viewModel.triggerHotCue(0, it) },
                        onClearHotCue = { viewModel.clearHotCue(0, it) },
                        onEqChange = { l, m, h -> viewModel.setDeckEq(0, l, m, h) },
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                    )
                    DjDeckCard(
                        label = "DECK B",
                        accent = MaterialTheme.colorScheme.tertiary,
                        deck = state.deckB,
                        onLoadClick = { pickingForDeck = 1 },
                        onTogglePlay = { viewModel.togglePlay(1) },
                        onCueReturn = { viewModel.cueReturn(1) },
                        onSeek = { viewModel.seekTo(1, it) },
                        onNudge = { viewModel.nudge(1, it) },
                        onTempoChange = { viewModel.setTempo(1, it) },
                        onHotCue = { viewModel.triggerHotCue(1, it) },
                        onClearHotCue = { viewModel.clearHotCue(1, it) },
                        onEqChange = { l, m, h -> viewModel.setDeckEq(1, l, m, h) },
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DjDeckCard(
                        label = "DECK A",
                        accent = MaterialTheme.colorScheme.primary,
                        deck = state.deckA,
                        onLoadClick = { pickingForDeck = 0 },
                        onTogglePlay = { viewModel.togglePlay(0) },
                        onCueReturn = { viewModel.cueReturn(0) },
                        onSeek = { viewModel.seekTo(0, it) },
                        onNudge = { viewModel.nudge(0, it) },
                        onTempoChange = { viewModel.setTempo(0, it) },
                        onHotCue = { viewModel.triggerHotCue(0, it) },
                        onClearHotCue = { viewModel.clearHotCue(0, it) },
                        onEqChange = { l, m, h -> viewModel.setDeckEq(0, l, m, h) },
                    )
                    DjDeckCard(
                        label = "DECK B",
                        accent = MaterialTheme.colorScheme.tertiary,
                        deck = state.deckB,
                        onLoadClick = { pickingForDeck = 1 },
                        onTogglePlay = { viewModel.togglePlay(1) },
                        onCueReturn = { viewModel.cueReturn(1) },
                        onSeek = { viewModel.seekTo(1, it) },
                        onNudge = { viewModel.nudge(1, it) },
                        onTempoChange = { viewModel.setTempo(1, it) },
                        onHotCue = { viewModel.triggerHotCue(1, it) },
                        onClearHotCue = { viewModel.clearHotCue(1, it) },
                        onEqChange = { l, m, h -> viewModel.setDeckEq(1, l, m, h) },
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    val targetDeck = pickingForDeck
    if (targetDeck != null) {
        ModalBottomSheet(
            onDismissRequest = { pickingForDeck = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = if (targetDeck == 0) "Load Track to Deck A" else "Load Track to Deck B",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                if (availableTracks.isEmpty()) {
                    Text(
                        text = "Play or queue a song first to load it into DJ Studio.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(availableTracks) { track ->
                            Surface(
                                onClick = {
                                    viewModel.loadTrack(targetDeck, track)
                                    pickingForDeck = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    ArtworkImage(
                                        name = track.title,
                                        artist = track.artist,
                                        embeddedUrl = track.artworkUrl,
                                        fallbackIcon = Icons.Filled.Album,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = track.artist,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DjDeckCard(
    label: String,
    accent: Color,
    deck: DjDeckState,
    onLoadClick: () -> Unit,
    onTogglePlay: () -> Unit,
    onCueReturn: () -> Unit,
    onSeek: (Long) -> Unit,
    onNudge: (Long) -> Unit,
    onTempoChange: (Float) -> Unit,
    onHotCue: (Int) -> Unit,
    onClearHotCue: (Int) -> Unit,
    onEqChange: (Float, Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deck.track?.title ?: "No track loaded",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = deck.track?.artist ?: "Tap Load to pick a song",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                FilledTonalButton(onClick = onLoadClick, shape = RoundedCornerShape(50)) {
                    Text("Load", style = MaterialTheme.typography.labelMedium)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                val rotation = (deck.positionMs / 25f) % 360f
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        .border(2.dp, accent.copy(alpha = 0.6f), CircleShape)
                        .pointerInput(deck.track) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                onNudge((dragAmount * 35f).toLong())
                            }
                        }
                        .graphicsLayer { rotationZ = rotation },
                    contentAlignment = Alignment.Center,
                ) {
                    if (deck.track != null) {
                        ArtworkImage(
                            name = deck.track.title,
                            artist = deck.track.artist,
                            embeddedUrl = deck.track.artworkUrl,
                            fallbackIcon = Icons.Filled.Album,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Album,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = onTogglePlay,
                            shape = RoundedCornerShape(14.dp),
                            color = accent,
                            modifier = Modifier.height(44.dp).weight(1f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (deck.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (deck.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (deck.isPlaying) "Pause" else "Play",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = onCueReturn,
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.height(44.dp).width(56.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Replay,
                                    contentDescription = "Cue",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatMs(deck.positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = String.format(Locale.US, "%.2fx", deck.tempo),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                        )
                        Text(
                            text = formatMs(deck.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (deck.durationMs > 0L) {
                Slider(
                    value = deck.positionMs.toFloat().coerceIn(0f, deck.durationMs.toFloat()),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..deck.durationMs.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
                )
            }

            // 4 Hot Cue Pads
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                deck.hotCues.forEachIndexed { index, cueMs ->
                    val isSet = cueMs != null
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSet) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onHotCue(index) },
                                onLongClick = { onClearHotCue(index) },
                            ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isSet) formatMs(cueMs!!) else "CUE ${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSet) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Tempo + 3-Band EQ
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("BPM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = deck.tempo,
                    onValueChange = onTempoChange,
                    valueRange = 0.85f..1.15f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EqMiniSlider("LOW", deck.lowGain, accent, Modifier.weight(1f)) {
                    onEqChange(it, deck.midGain, deck.highGain)
                }
                EqMiniSlider("MID", deck.midGain, accent, Modifier.weight(1f)) {
                    onEqChange(deck.lowGain, it, deck.highGain)
                }
                EqMiniSlider("HIGH", deck.highGain, accent, Modifier.weight(1f)) {
                    onEqChange(deck.lowGain, deck.midGain, it)
                }
            }
        }
    }
}

@Composable
private fun EqMiniSlider(
    label: String,
    value: Float,
    accent: Color,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = -1f..1f,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent),
        )
    }
}

@Composable
private fun CrossfaderBar(
    crossfader: Float,
    onCrossfaderChange: (Float) -> Unit,
    onReset: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("DECK A", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = onReset) {
                    Text("CENTER", style = MaterialTheme.typography.labelSmall)
                }
                Text("DECK B", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = crossfader,
                onValueChange = onCrossfaderChange,
                valueRange = 0f..1f,
            )
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", min, sec)
}
