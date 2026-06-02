package com.example.auramusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.auramusic.ui.components.DarkCard
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*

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
            .background(TatakaeBlack)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 40.dp)
    ) {
        // 1. Header Banner
        item {
            DarkCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                borderRadius = 22.dp,
                glowColor = CrimsonSecondary.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(CrimsonGlow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Favorite",
                            tint = CrimsonSecondary,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Column {
                        Text(
                            text = "Favorites",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${favoriteSongs.size} tracks added",
                            fontSize = 12.sp,
                            color = TextGray
                        )
                    }
                }
            }
        }

        // 2. Play Actions Row
        if (favoriteSongs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Play All
                    Box(modifier = Modifier.weight(1f)) {
                        DarkCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clickable { musicViewModel.playSong(favoriteSongs, 0) },
                            borderRadius = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "PlayAll", tint = CrimsonSecondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Play All", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Shuffle
                    Box(modifier = Modifier.weight(1f)) {
                        DarkCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clickable { musicViewModel.playSong(favoriteSongs.shuffled(), 0) },
                            borderRadius = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Shuffle, contentDescription = "ShufflePlay", tint = CrimsonSecondary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Shuffle Play", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Songs List
        if (favoriteSongs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tracks added to favorites yet.",
                        color = TextGray,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(favoriteSongs) { song ->
                DarkCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clickable { musicViewModel.playSong(favoriteSongs, favoriteSongs.indexOf(song)) },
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
                                .background(TatakaeSurface)
                        ) {
                            AsyncImage(
                                model = song.artworkUri,
                                contentDescription = "Cover",
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(song.artist, color = TextGray, fontSize = 10.sp, maxLines = 1)
                        }

                        IconButton(onClick = { musicViewModel.toggleFavorite(song) }) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Liked",
                                tint = CrimsonSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
