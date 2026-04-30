package org.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.example.project.state.MusicPlayerState
import org.example.project.state.PlayerAction
import org.example.project.ui.utils.formatDuration
import org.example.project.ui.utils.adaptiveDp

@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    state: MusicPlayerState
) {
    val track = state.currentTrack

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = adaptiveDp(24.dp)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = adaptiveDp(16.dp)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(adaptiveDp(48.dp))) {
                    Icon(
                        Icons.Default.KeyboardArrowDown, 
                        contentDescription = "Close", 
                        modifier = Modifier.size(adaptiveDp(32.dp))
                    )
                }
                Text(
                    text = "NOW PLAYING",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                IconButton(onClick = { /* More options */ }, modifier = Modifier.size(adaptiveDp(48.dp))) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", modifier = Modifier.size(adaptiveDp(24.dp)))
                }
            }

            Spacer(modifier = Modifier.height(adaptiveDp(32.dp)))

            // Album Art
            Card(
                modifier = Modifier
                    .fillMaxWidth(if (adaptiveDp(1.dp) < 1.dp) 0.6f else 1f) 
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(adaptiveDp(24.dp))),
                elevation = CardDefaults.cardElevation(defaultElevation = adaptiveDp(12.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    if (track?.albumArt != null) {
                        AsyncImage(
                            model = track.albumArt,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(adaptiveDp(120.dp)),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(adaptiveDp(48.dp)))

            // Track Info
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = track?.title ?: "No Track Selected",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track?.artist ?: "Unknown Artist",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(adaptiveDp(32.dp)))

            // Progress Slider
            val durationSeconds = (state.duration / 1000f).coerceAtLeast(1f)
            val positionSeconds = (state.currentPosition / 1000f).coerceIn(0f, durationSeconds)

            Slider(
                value = positionSeconds,
                onValueChange = { newValue -> onAction(PlayerAction.Seek((newValue * 1000).toLong())) },
                modifier = Modifier.fillMaxWidth(),
                valueRange = 0f..durationSeconds,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(state.currentPosition),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatDuration(state.duration),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(adaptiveDp(24.dp)))

            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* Shuffle */ }, modifier = Modifier.size(adaptiveDp(48.dp))) {
                    Icon(Icons.Default.Shuffle, contentDescription = "Shuffle", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(adaptiveDp(24.dp)))
                }

                IconButton(
                    onClick = { onAction(PlayerAction.Previous) },
                    modifier = Modifier.size(adaptiveDp(56.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        modifier = Modifier.size(adaptiveDp(40.dp))
                    )
                }

                Surface(
                    onClick = {
                        if (state.isPlaying) onAction(PlayerAction.Pause)
                        else onAction(PlayerAction.Play)
                    },
                    modifier = Modifier.size(adaptiveDp(80.dp)),
                    shape = RoundedCornerShape(adaptiveDp(24.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    tonalElevation = adaptiveDp(4.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(adaptiveDp(48.dp))
                        )
                    }
                }

                IconButton(
                    onClick = { onAction(PlayerAction.Next) },
                    modifier = Modifier.size(adaptiveDp(56.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        modifier = Modifier.size(adaptiveDp(40.dp))
                    )
                }

                IconButton(onClick = { /* Repeat */ }, modifier = Modifier.size(adaptiveDp(48.dp))) {
                    Icon(Icons.Default.Repeat, contentDescription = "Repeat", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(adaptiveDp(24.dp)))
                }
            }
            
            Spacer(modifier = Modifier.height(adaptiveDp(32.dp)))
        }
    }
}
