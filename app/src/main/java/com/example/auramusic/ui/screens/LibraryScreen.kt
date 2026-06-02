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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.auramusic.data.db.PlaylistEntity
import com.example.auramusic.data.repository.Song
import com.example.auramusic.ui.components.GlassCard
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

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    musicViewModel: MusicViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableStateOf(LibTab.SONGS) }

    // Dynamic states for active sub-detail views (Artist, Album, Playlist detail screens)
    var selectedArtist by remember { mutableStateOf<Artist?>(null) }
    var selectedAlbum by remember { mutableStateOf<Album?>(null) }
    var selectedPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }

    // Handle system Back Press inline to back out of sub-detail views smoothly!
    BackHandler(enabled = selectedArtist != null || selectedAlbum != null || selectedPlaylist != null) {
        when {
            selectedArtist != null -> selectedArtist = null
            selectedAlbum != null -> selectedAlbum = null
            selectedPlaylist != null -> selectedPlaylist = null
        }
    }

    // Collect scan result toasts
    LaunchedEffect(Unit) {
        viewModel.scanResult.collectLatest { result ->
            if (result.isSuccess) {
                Toast.makeText(context, "Scan Complete! Found ${result.getOrNull()} audio tracks.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Scan Failed: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // Animation container to swap between Detail view and the main SubTabs list
        AnimatedContent(
            targetState = Triple(selectedArtist, selectedAlbum, selectedPlaylist),
            transitionSpec = {
                slideInHorizontally(initialOffsetX = { it / 2 }) + fadeIn() togetherWith
                slideOutHorizontally(targetOffsetX = { -it / 2 }) + fadeOut()
            },
            label = "library_views"
        ) { (artist, album, playlist) ->
            when {
                artist != null -> {
                    ArtistDetailView(
                        artist = artist,
                        musicViewModel = musicViewModel,
                        onBack = { selectedArtist = null }
                    )
                }
                album != null -> {
                    AlbumDetailView(
                        album = album,
                        musicViewModel = musicViewModel,
                        onBack = { selectedAlbum = null }
                    )
                }
                playlist != null -> {
                    PlaylistDetailView(
                        playlist = playlist,
                        viewModel = viewModel,
                        musicViewModel = musicViewModel,
                        onBack = { selectedPlaylist = null }
                    )
                }
                else -> {
                    // Default tab view
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(28.dp))

                        // 1. Library Main Title + Folder Scan Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Aura Library",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
                            
                            Button(
                                onClick = { viewModel.scanLocalMusic() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isScanning) Color.DarkGray else AuraPurple
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isScanning) Icons.Default.HourglassEmpty else Icons.Default.Refresh,
                                    contentDescription = "Scan",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isScanning) "Scanning..." else "Scan Storage",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // 2. Sub-Tabs Selector
                        LibraryTabRow(
                            activeSubTab = activeSubTab,
                            onTabSelected = { activeSubTab = it }
                        )

                        // 3. Tab Contents List
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            when (activeSubTab) {
                                LibTab.SONGS -> TracksTab(viewModel, musicViewModel)
                                LibTab.ALBUMS -> AlbumsTab(viewModel, onSelectAlbum = { selectedAlbum = it })
                                LibTab.ARTISTS -> ArtistsTab(viewModel, onSelectArtist = { selectedArtist = it })
                                LibTab.PLAYLISTS -> PlaylistsTab(viewModel, onSelectPlaylist = { selectedPlaylist = it })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LibraryTabRow(
    activeSubTab: LibTab,
    onTabSelected: (LibTab) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LibTab.entries.forEach { tab ->
            val isActive = activeSubTab == tab
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isActive) AuraPurple.copy(alpha = 0.2f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (isActive) AuraPurple else Color.White.copy(alpha = 0.1f),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onTabSelected(tab) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.title,
                    color = if (isActive) AuraBlue else Color.White.copy(alpha = 0.5f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun TracksTab(
    viewModel: LibraryViewModel,
    musicViewModel: MusicViewModel
) {
    val songs by viewModel.allSongs.collectAsStateWithLifecycle()

    if (songs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.LibraryMusic, contentDescription = "Empty", tint = Color.DarkGray, modifier = Modifier.size(52.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("No audio files indexed.", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
                Text("Click 'Scan Storage' to load tracks", color = Color.White.copy(alpha = 0.3f), fontSize = 11.sp)
            }
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(songs) { song ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clickable { musicViewModel.playSong(songs, songs.indexOf(song)) },
                    borderRadius = 14.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF161322))
                        ) {
                            AsyncImage(
                                model = song.artworkUri,
                                contentDescription = "Cover",
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(song.artist, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, maxLines = 1)
                        }

                        IconButton(onClick = { musicViewModel.toggleFavorite(song) }) {
                            Icon(
                                imageVector = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Fav",
                                tint = if (song.isFavorite) AuraPink else Color.White.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumsTab(
    viewModel: LibraryViewModel,
    onSelectAlbum: (Album) -> Unit
) {
    val albums by viewModel.albums.collectAsStateWithLifecycle()

    if (albums.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No albums found.", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(albums) { album ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clickable { onSelectAlbum(album) },
                    borderRadius = 18.dp
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color(0xFF1E1A2C))
                        ) {
                            AsyncImage(
                                model = album.artworkUri,
                                contentDescription = "Cover",
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(album.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(album.artist, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArtistsTab(
    viewModel: LibraryViewModel,
    onSelectArtist: (Artist) -> Unit
) {
    val artists by viewModel.artists.collectAsStateWithLifecycle()

    if (artists.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No artists found.", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(artists) { artist ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clickable { onSelectArtist(artist) },
                    borderRadius = 18.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E1A2C))
                        ) {
                            AsyncImage(
                                model = artist.artworkUri,
                                contentDescription = "Cover",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(artist.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text("${artist.songs.size} tracks", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistsTab(
    viewModel: LibraryViewModel,
    onSelectPlaylist: (PlaylistEntity) -> Unit
) {
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Create Playlist Card Action
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clickable { showDialog = true },
            borderRadius = 14.dp,
            glowColor = AuraBlue.copy(alpha = 0.2f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AuraBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text("Create Cosmic Playlist", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (playlists.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No custom playlists yet. Create one!", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(playlists) { plist ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clickable { onSelectPlaylist(plist) },
                        borderRadius = 14.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AuraPurple),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PlaylistPlay, contentDescription = "Playlist", tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(plist.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Aura Playlist", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                            }

                            IconButton(onClick = { viewModel.deletePlaylist(plist.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Cosmic Playlist Name", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = AuraPurple,
                        unfocusedBorderColor = Color.DarkGray
                    ),
                    placeholder = { Text("Synthetix Mix", color = Color.Gray) }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isNotBlank()) {
                        viewModel.createPlaylist(newName)
                        newName = ""
                        showDialog = false
                    }
                }) {
                    Text("Initialize", color = AuraBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Abrupt", color = Color.Gray)
                }
            },
            containerColor = DarkSurface,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

// ================== DETAILED SUB-VIEWS ==================

@Composable
fun ArtistDetailView(
    artist: Artist,
    musicViewModel: MusicViewModel,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Artist Info", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            borderRadius = 22.dp,
            glowColor = AuraBlue.copy(alpha = 0.3f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                ) {
                    AsyncImage(
                        model = artist.artworkUri,
                        contentDescription = "Cover",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(artist.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("${artist.songs.size} cosmic songs on device", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
        }

        Text("Tracks", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(artist.songs) { song ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clickable { musicViewModel.playSong(artist.songs, artist.songs.indexOf(song)) },
                    borderRadius = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${artist.songs.indexOf(song) + 1}",
                            color = AuraPink,
                            fontSize = 12.sp,
                            modifier = Modifier.width(28.dp)
                        )
                        Column {
                            Text(song.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(song.album, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlbumDetailView(
    album: Album,
    musicViewModel: MusicViewModel,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Album Details", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            borderRadius = 22.dp,
            glowColor = AuraPink.copy(alpha = 0.3f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = album.artworkUri,
                        contentDescription = "Cover",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(album.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(album.artist, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, maxLines = 1)
                    Text("${album.songs.size} pieces", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
                }
            }
        }

        Text("Album Content", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(album.songs) { song ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clickable { musicViewModel.playSong(album.songs, album.songs.indexOf(song)) },
                    borderRadius = 12.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${album.songs.indexOf(song) + 1}",
                            color = AuraBlue,
                            fontSize = 12.sp,
                            modifier = Modifier.width(28.dp)
                        )
                        Text(song.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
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
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Playlist details", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            borderRadius = 20.dp,
            glowColor = AuraPurple.copy(alpha = 0.3f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AuraPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlaylistPlay, contentDescription = "Playlist", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(playlist.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("${songs.size} cosmic pieces nested", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
        }

        Text("Nested Frequencies", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

        if (songs.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "This playlist is empty.\nAdd tracks via track options!",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(songs) { song ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clickable { musicViewModel.playSong(songs, songs.indexOf(song)) },
                        borderRadius = 12.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(song.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(song.artist, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, maxLines = 1)
                            }
                            
                            IconButton(onClick = { viewModel.removeSongFromPlaylist(song.id, playlist.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White.copy(alpha = 0.4f))
                            }
                        }
                    }
                }
            }
        }
    }
}
