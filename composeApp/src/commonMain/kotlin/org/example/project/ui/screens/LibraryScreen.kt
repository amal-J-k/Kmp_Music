package org.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.example.project.model.MusicTrack
import org.example.project.state.MusicPlayerState
import org.example.project.ui.utils.formatDuration
import org.example.project.ui.utils.adaptiveDp
import org.example.project.ui.utils.adaptiveSp

@Composable
fun LibraryScreen(
    state: MusicPlayerState,
    onTrackSelected: (MusicTrack) -> Unit,
    onDirectorySelected: (String) -> Unit,
    onSearchOnline: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabTitles = listOf("Local", "Online")

    // South Indian focus: Automatically search trending or query in Online tab
    LaunchedEffect(searchQuery, selectedTabIndex) {
        if (selectedTabIndex == 1) {
            onSearchOnline(searchQuery)
        }
    }

    val currentTracks = if (selectedTabIndex == 0) state.playlist else state.onlineTracks

    val filteredTracks = remember(currentTracks, searchQuery, selectedTabIndex) {
        if (selectedTabIndex == 0) {
            if (searchQuery.isBlank()) currentTracks
            else currentTracks.filter { track ->
                track.title.contains(searchQuery, ignoreCase = true) ||
                        track.artist.contains(searchQuery, ignoreCase = true) ||
                        track.album.contains(searchQuery, ignoreCase = true)
            }
        } else {
            // Online search results are already filtered by the ViewModel/API
            currentTracks
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = adaptiveDp(16.dp))
    ) {
        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = adaptiveDp(16.dp)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (selectedTabIndex == 0) "My Library" else "Discover Music",
                    style = MaterialTheme.typography.headlineMedium,
                    fontSize = adaptiveSp(MaterialTheme.typography.headlineMedium.fontSize),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${filteredTracks.size} tracks available",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = adaptiveSp(MaterialTheme.typography.bodyMedium.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (selectedTabIndex == 0) {
                IconButton(
                    onClick = { onDirectorySelected("") },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.size(adaptiveDp(48.dp))
                ) {
                    Icon(
                        Icons.Default.Refresh, 
                        contentDescription = "Refresh",
                        modifier = Modifier.size(adaptiveDp(24.dp))
                    )
                }
            }
        }

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { 
                Text(
                    text = "Search ${tabTitles[selectedTabIndex].lowercase()} music...", 
                    fontSize = adaptiveSp(MaterialTheme.typography.bodyLarge.fontSize)
                ) 
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(adaptiveDp(20.dp)))
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = adaptiveDp(12.dp)),
            shape = RoundedCornerShape(adaptiveDp(28.dp)),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = adaptiveSp(MaterialTheme.typography.bodyLarge.fontSize)),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )

        // Tabs
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.Transparent,
            divider = {},
            modifier = Modifier.padding(bottom = adaptiveDp(8.dp))
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontSize = adaptiveSp(MaterialTheme.typography.titleSmall.fontSize),
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Content Area
        Box(modifier = Modifier.weight(1f)) {
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(adaptiveDp(48.dp)))
                            Spacer(modifier = Modifier.height(adaptiveDp(16.dp)))
                            Text(
                                text = "Loading music...", 
                                color = MaterialTheme.colorScheme.onSurfaceVariant, 
                                fontSize = adaptiveSp(MaterialTheme.typography.bodySmall.fontSize)
                            )
                        }
                    }
                }

                state.error != null && selectedTabIndex == 0 -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(adaptiveDp(32.dp))) {
                            Text(
                                text = "Something went wrong", 
                                style = MaterialTheme.typography.titleMedium, 
                                fontSize = adaptiveSp(MaterialTheme.typography.titleMedium.fontSize), 
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = state.error, 
                                textAlign = TextAlign.Center, 
                                style = MaterialTheme.typography.bodySmall, 
                                fontSize = adaptiveSp(MaterialTheme.typography.bodySmall.fontSize)
                            )
                            Button(
                                onClick = { onDirectorySelected("") }, 
                                modifier = Modifier.padding(top = adaptiveDp(16.dp)),
                                shape = RoundedCornerShape(adaptiveDp(12.dp))
                            ) {
                                Text("Retry Scan", fontSize = adaptiveSp(MaterialTheme.typography.labelLarge.fontSize))
                            }
                        }
                    }
                }

                currentTracks.isEmpty() && !state.isLoading -> {
                    if (selectedTabIndex == 0) {
                        EmptyLibraryState(onDirectorySelected = onDirectorySelected)
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Default.Cloud, 
                                    contentDescription = null, 
                                    modifier = Modifier.size(adaptiveDp(64.dp)), 
                                    tint = MaterialTheme.colorScheme.outline
                                )
                                Spacer(modifier = Modifier.height(adaptiveDp(16.dp)))
                                Text(
                                    text = "No online tracks found", 
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, 
                                    fontSize = adaptiveSp(MaterialTheme.typography.bodyLarge.fontSize)
                                )
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(adaptiveDp(4.dp)),
                        contentPadding = PaddingValues(bottom = adaptiveDp(16.dp))
                    ) {
                        itemsIndexed(filteredTracks) { index, track ->
                            TrackItem(
                                track = track,
                                index = index + 1,
                                isCurrentTrack = track.id == state.currentTrack?.id,
                                onClick = { onTrackSelected(track) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackItem(
    track: MusicTrack,
    index: Int,
    isCurrentTrack: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isCurrentTrack) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(adaptiveDp(12.dp)))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = adaptiveDp(12.dp), vertical = adaptiveDp(10.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(adaptiveDp(42.dp))
                .clip(RoundedCornerShape(adaptiveDp(8.dp)))
                .background(
                    if (isCurrentTrack) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (track.albumArt != null) {
                Box(
                    modifier = Modifier
                        .size(adaptiveDp(48.dp))
                        .clip(RoundedCornerShape(adaptiveDp(8.dp)))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        modifier = Modifier.size(adaptiveDp(24.dp)),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (isCurrentTrack) {
                Icon(
                    imageVector = Icons.Default.MusicNote, 
                    contentDescription = null, 
                    tint = MaterialTheme.colorScheme.onPrimary, 
                    modifier = Modifier.size(adaptiveDp(20.dp))
                )
            } else {
                val isOnline = track.filePath.startsWith("http")
                if (isOnline) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(adaptiveDp(20.dp))
                    )
                } else {
                    Text(
                        text = index.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = adaptiveSp(MaterialTheme.typography.labelMedium.fontSize),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(adaptiveDp(12.dp)))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge,
                fontSize = adaptiveSp(MaterialTheme.typography.bodyLarge.fontSize),
                fontWeight = if (isCurrentTrack) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isCurrentTrack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${track.artist} • ${track.album}",
                style = MaterialTheme.typography.bodySmall,
                fontSize = adaptiveSp(MaterialTheme.typography.bodySmall.fontSize),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = formatDuration(track.duration),
            style = MaterialTheme.typography.labelMedium,
            fontSize = adaptiveSp(MaterialTheme.typography.labelMedium.fontSize),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyLibraryState(onDirectorySelected: (String) -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(adaptiveDp(12.dp)),
            modifier = Modifier.padding(adaptiveDp(32.dp))
        ) {
            Box(
                modifier = Modifier
                    .size(adaptiveDp(80.dp))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote, 
                    contentDescription = null, 
                    modifier = Modifier.size(adaptiveDp(40.dp)), 
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "No local music found", 
                style = MaterialTheme.typography.titleLarge, 
                fontSize = adaptiveSp(MaterialTheme.typography.titleLarge.fontSize), 
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Grant storage permissions or select a folder to start listening.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = adaptiveSp(MaterialTheme.typography.bodyMedium.fontSize),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(adaptiveDp(8.dp)))

            DesktopFolderPicker(onDirectorySelected = onDirectorySelected)
        }
    }
}
