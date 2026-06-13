package com.example.auramusic.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.auramusic.data.db.PlaylistEntity
import com.example.auramusic.data.repository.Song
import com.example.auramusic.ui.viewmodel.Album
import com.example.auramusic.ui.viewmodel.Artist
import com.example.auramusic.ui.viewmodel.LibraryViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*
import kotlinx.coroutines.flow.collectLatest

enum class LibTab(val title: String) {
    SONGS("Tracks"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    PLAYLISTS("Playlists")
}

// ─────────────────────────────────────────────────────────────────
// LIBRARY SCREEN
// ─────────────────────────────────────────────────────────────────
@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    musicViewModel: MusicViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableStateOf(LibTab.SONGS) }
    var selectedArtist   by remember { mutableStateOf<Artist?>(null) }
    var selectedAlbum    by remember { mutableStateOf<Album?>(null) }
    var selectedPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }

    BackHandler(enabled = selectedArtist != null || selectedAlbum != null || selectedPlaylist != null) {
        when {
            selectedArtist   != null -> selectedArtist   = null
            selectedAlbum    != null -> selectedAlbum    = null
            selectedPlaylist != null -> selectedPlaylist = null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.scanResult.collectLatest { result ->
            if (result.isSuccess) {
                Toast.makeText(context, "Found ${result.getOrNull()} tracks.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Scan failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground)
    ) {
        AnimatedContent(
            targetState = Triple(selectedArtist, selectedAlbum, selectedPlaylist),
            transitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { it / 3 },
                    animationSpec = tween(300, easing = EaseOutCubic)
                ) + fadeIn() togetherWith
                slideOutHorizontally(
                    targetOffsetX = { -it / 3 },
                    animationSpec = tween(250, easing = EaseInCubic)
                ) + fadeOut()
            },
            label = "library_detail"
        ) { (artist, album, playlist) ->
            when {
                artist   != null -> ArtistDetailView(artist, musicViewModel) { selectedArtist = null }
                album    != null -> AlbumDetailView(album, musicViewModel)   { selectedAlbum  = null }
                playlist != null -> PlaylistDetailView(playlist, viewModel, musicViewModel) { selectedPlaylist = null }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp)
                    ) {
                        Spacer(modifier = Modifier.height(32.dp))

                        // Header row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Library",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WaveTextPrimary
                            )
                            val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
                            TextButton(
                                onClick = { viewModel.scanLocalMusic() },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isScanning) Icons.Default.HourglassEmpty else Icons.Default.Refresh,
                                    contentDescription = "Scan",
                                    tint = WaveTextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isScanning) "Scanning…" else "Scan",
                                    color = WaveTextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Tab row — minimal pills
                        LibraryTabRow(activeSubTab) { activeSubTab = it }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Content
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            AnimatedContent(
                                targetState = activeSubTab,
                                transitionSpec = {
                                    fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                                },
                                label = "lib_tab"
                            ) { tab ->
                                when (tab) {
                                    LibTab.SONGS     -> TracksTab(viewModel, musicViewModel)
                                    LibTab.ALBUMS    -> AlbumsTab(viewModel) { selectedAlbum = it }
                                    LibTab.ARTISTS   -> ArtistsTab(viewModel) { selectedArtist = it }
                                    LibTab.PLAYLISTS -> PlaylistsTab(viewModel) { selectedPlaylist = it }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Tab Row ───────────────────────────────────────────────────────
@Composable
fun LibraryTabRow(activeSubTab: LibTab, onTabSelected: (LibTab) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LibTab.entries.forEach { tab ->
            val isActive = activeSubTab == tab
            val bgColor by animateColorAsState(
                targetValue = if (isActive) WaveTextPrimary else WaveSecondSurface,
                animationSpec = tween(200),
                label = "tab_bg_${tab.name}"
            )
            val textColor by animateColorAsState(
                targetValue = if (isActive) WaveSurface else WaveTextSecondary,
                animationSpec = tween(200),
                label = "tab_text_${tab.name}"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .clickable { onTabSelected(tab) }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.title,
                    color = textColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// ── Tracks Tab ────────────────────────────────────────────────────
@Composable
fun TracksTab(viewModel: LibraryViewModel, musicViewModel: MusicViewModel) {
    val songs by viewModel.allSongs.collectAsStateWithLifecycle()
    if (songs.isEmpty()) {
        EmptyState("No tracks found. Tap Scan to load music.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(songs) { index, song ->
                LibraryTrackRow(
                    song = song,
                    index = index + 1,
                    onClick = { musicViewModel.playSong(songs, index) },
                    onFavorite = { musicViewModel.toggleFavorite(song) }
                )
                // Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(WaveDivider)
                )
            }
        }
    }
}

@Composable
fun LibraryTrackRow(
    song: Song,
    index: Int,
    onClick: () -> Unit,
    onFavorite: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 0.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(WaveSecondSurface)
        ) {
            AsyncImage(
                model = song.artworkUri,
                contentDescription = "Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(song.title, color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(song.artist, color = WaveTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }

        IconButton(onClick = onFavorite, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                tint = if (song.isFavorite) WaveAccent else WaveTextDisabled,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ── Albums Tab ────────────────────────────────────────────────────
@Composable
fun AlbumsTab(viewModel: LibraryViewModel, onSelectAlbum: (Album) -> Unit) {
    val albums by viewModel.albums.collectAsStateWithLifecycle()
    if (albums.isEmpty()) {
        EmptyState("No albums found.")
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(albums) { album ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectAlbum(album) }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(WaveSecondSurface)
                    ) {
                        AsyncImage(
                            model = album.artworkUri,
                            contentDescription = "Album cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(album.name, color = WaveTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(album.artist, color = WaveTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }
}

// ── Artists Tab ───────────────────────────────────────────────────
@Composable
fun ArtistsTab(viewModel: LibraryViewModel, onSelectArtist: (Artist) -> Unit) {
    val artists by viewModel.artists.collectAsStateWithLifecycle()
    if (artists.isEmpty()) {
        EmptyState("No artists found.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(artists) { artist ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectArtist(artist) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(WaveSecondSurface)
                    ) {
                        AsyncImage(
                            model = artist.artworkUri,
                            contentDescription = "Artist",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(artist.name, color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text("${artist.songs.size} tracks", color = WaveTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = WaveTextDisabled, modifier = Modifier.size(18.dp))
                }
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
            }
        }
    }
}

// ── Playlists Tab ─────────────────────────────────────────────────
@Composable
fun PlaylistsTab(viewModel: LibraryViewModel, onSelectPlaylist: (PlaylistEntity) -> Unit) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Create new playlist row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDialog = true }
                    .padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(WaveSecondSurface)
                        .border(1.dp, WaveBorder, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Playlist", tint = WaveTextPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text("New Playlist", color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
        }

        items(playlists) { plist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPlaylist(plist) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(WaveSecondSurface)
                        .border(1.dp, WaveBorder, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlaylistPlay, contentDescription = null, tint = WaveTextSecondary, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(plist.name, color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text("Playlist", color = WaveTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                IconButton(onClick = { viewModel.deletePlaylist(plist.id) }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = WaveTextDisabled, modifier = Modifier.size(16.dp))
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = WaveSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("New Playlist", color = WaveTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Name", color = WaveTextDisabled) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = WaveTextPrimary,
                        unfocusedTextColor = WaveTextPrimary,
                        focusedBorderColor = WaveTextPrimary,
                        unfocusedBorderColor = WaveBorder
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) { viewModel.createPlaylist(newName); newName = ""; showDialog = false }
                }) { Text("Create", color = WaveTextPrimary, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel", color = WaveTextSecondary) }
            }
        )
    }
}

// ────────────────────────────────────────────────────────────────
// DETAIL VIEWS
// ────────────────────────────────────────────────────────────────
@Composable
fun ArtistDetailView(artist: Artist, musicViewModel: MusicViewModel, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        DetailBackHeader(title = artist.name, onBack = onBack)
        Spacer(modifier = Modifier.height(8.dp))
        Text("${artist.songs.size} tracks", color = WaveTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(artist.songs) { index, song ->
                LibraryTrackRow(
                    song = song,
                    index = index + 1,
                    onClick = { musicViewModel.playSong(artist.songs, index) },
                    onFavorite = { musicViewModel.toggleFavorite(song) }
                )
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
            }
        }
    }
}

@Composable
fun AlbumDetailView(album: Album, musicViewModel: MusicViewModel, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        DetailBackHeader(title = album.name, onBack = onBack)
        Text(album.artist, color = WaveAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text("${album.songs.size} tracks", color = WaveTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(album.songs) { index, song ->
                LibraryTrackRow(
                    song = song,
                    index = index + 1,
                    onClick = { musicViewModel.playSong(album.songs, index) },
                    onFavorite = { musicViewModel.toggleFavorite(song) }
                )
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
            }
        }
    }
}

@Composable
fun PlaylistDetailView(
    playlist: PlaylistEntity,
    viewModel: LibraryViewModel,
    musicViewModel: MusicViewModel,
    onBack: () -> Unit
) {
    val songs by viewModel.getSongsInPlaylist(playlist.id).collectAsStateWithLifecycle(initialValue = emptyList())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        DetailBackHeader(title = playlist.name, onBack = onBack)
        Text("${songs.size} tracks", color = WaveTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(16.dp))
        if (songs.isEmpty()) {
            EmptyState("This playlist is empty.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                itemsIndexed(songs) { index, song ->
                    LibraryTrackRow(
                        song = song,
                        index = index + 1,
                        onClick = { musicViewModel.playSong(songs, index) },
                        onFavorite = { musicViewModel.toggleFavorite(song) }
                    )
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
                }
            }
        }
    }
}

// Shared helpers
@Composable
private fun DetailBackHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = WaveTextPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, color = WaveTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun EmptyState(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = WaveTextDisabled, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

