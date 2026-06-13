package com.example.auramusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.ui.viewmodel.SearchViewModel
import com.example.auramusic.theme.*

// ─────────────────────────────────────────────────────────────────
// SEARCH SCREEN
// Minimal search field, recent searches as list rows, results list.
// No colored chips. No glowing containers.
// ─────────────────────────────────────────────────────────────────
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    musicViewModel: MusicViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val query   by viewModel.searchQuery.collectAsStateWithLifecycle()
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()
    val results by viewModel.searchResults.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground)
    ) {
        // ── Search field ──────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(WaveSurface)
        ) {
            Column {
                Spacer(modifier = Modifier.height(44.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                "Search songs, artists, albums",
                                color = WaveTextDisabled,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = WaveTextSecondary, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChanged("") }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = WaveTextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = WaveTextPrimary,
                            unfocusedTextColor = WaveTextPrimary,
                            focusedContainerColor = WaveSecondSurface,
                            unfocusedContainerColor = WaveSecondSurface,
                            focusedBorderColor = WaveTextPrimary,
                            unfocusedBorderColor = WaveBorder,
                            cursorColor = WaveAccent
                        )
                    )
                }

                // Bottom divider
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
            }
        }

        // ── Content ────────────────────────────────────────────────
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            if (query.isEmpty()) {
                // Recent searches
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Searches", color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        if (history.isNotEmpty()) {
                            Text(
                                text = "Clear",
                                color = WaveTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clickable { viewModel.clearSearchHistory() }
                                    .padding(4.dp)
                            )
                        }
                    }
                }

                if (history.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text("No recent searches.", color = WaveTextDisabled, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                } else {
                    items(history) { tag ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.onSearchQueryChanged(tag)
                                    viewModel.addSearchToHistory(tag)
                                }
                                .padding(horizontal = 24.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = WaveTextDisabled, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(tag, color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { /* remove single history item — no-op if not available in VM */ },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Remove", tint = WaveTextDisabled, modifier = Modifier.size(14.dp))
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().padding(start = 54.dp).height(1.dp).background(WaveDivider))
                    }
                }
            } else {
                // Search results
                val songs   = results.songs
                val artists = results.artists
                val albums  = results.albums

                if (songs.isEmpty() && artists.isEmpty() && albums.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No results for \"$query\"", color = WaveTextDisabled, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                } else {
                    if (songs.isNotEmpty()) {
                        item {
                            SearchSectionHeader("Songs")
                        }
                        items(songs) { song ->
                            SearchTrackRow(
                                artworkUri = song.artworkUri,
                                title = song.title,
                                subtitle = song.artist,
                                onClick = {
                                    viewModel.addSearchToHistory(query)
                                    musicViewModel.playSong(songs, songs.indexOf(song))
                                }
                            )
                            Box(modifier = Modifier.fillMaxWidth().padding(start = 74.dp).height(1.dp).background(WaveDivider))
                        }
                    }

                    if (artists.isNotEmpty()) {
                        item { SearchSectionHeader("Artists") }
                        items(artists) { artistName ->
                            SearchTextRow(
                                text = artistName,
                                onClick = {
                                    viewModel.addSearchToHistory(query)
                                    viewModel.onSearchQueryChanged(artistName)
                                }
                            )
                            Box(modifier = Modifier.fillMaxWidth().padding(start = 24.dp).height(1.dp).background(WaveDivider))
                        }
                    }

                    if (albums.isNotEmpty()) {
                        item { SearchSectionHeader("Albums") }
                        items(albums) { albumName ->
                            SearchTextRow(
                                text = albumName,
                                onClick = {
                                    viewModel.addSearchToHistory(query)
                                    viewModel.onSearchQueryChanged(albumName)
                                }
                            )
                            Box(modifier = Modifier.fillMaxWidth().padding(start = 24.dp).height(1.dp).background(WaveDivider))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(title: String) {
    Text(
        text = title,
        color = WaveTextSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
    )
}

@Composable
private fun SearchTrackRow(
    artworkUri: String?,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(WaveSecondSurface)
        ) {
            AsyncImage(
                model = artworkUri,
                contentDescription = "Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(subtitle, color = WaveTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

@Composable
private fun SearchTextRow(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        color = WaveTextPrimary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 14.dp)
    )
}
