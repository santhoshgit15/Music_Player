package com.example.auramusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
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
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*

// ─────────────────────────────────────────────────────────────────
// FAVORITES SCREEN
// Simple header, play/shuffle row, clean track list.
// No giant heart card. No banner.
// ─────────────────────────────────────────────────────────────────
@Composable
fun FavoritesScreen(
    viewModel: HomeViewModel,
    musicViewModel: MusicViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val favoriteSongs by viewModel.favoriteSongs.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground),
        contentPadding = PaddingValues(top = 32.dp, bottom = 24.dp)
    ) {
        // Header
        item {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                Text(
                    text = "Favorites",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WaveTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${favoriteSongs.size} tracks",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = WaveTextSecondary
                )
            }
        }

        // Play / Shuffle action row
        if (favoriteSongs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Play All
                    OutlinedButton(
                        onClick = { musicViewModel.playSong(favoriteSongs, 0) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WaveBorder),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = WaveTextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play All", color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Shuffle
                    OutlinedButton(
                        onClick = { musicViewModel.playSong(favoriteSongs.shuffled(), 0) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WaveBorder),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null, tint = WaveTextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Shuffle", color = WaveTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Divider before list
            item {
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WaveDivider))
            }
        }

        // Track list
        if (favoriteSongs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Heart a track to see it here.", color = WaveTextDisabled, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            itemsIndexed(favoriteSongs) { index, song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { musicViewModel.playSong(favoriteSongs, index) }
                        .padding(horizontal = 24.dp, vertical = 12.dp),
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

                    IconButton(
                        onClick = { musicViewModel.toggleFavorite(song) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Remove from favorites",
                            tint = WaveAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 82.dp)
                        .height(1.dp)
                        .background(WaveDivider)
                )
            }
        }
    }
}
