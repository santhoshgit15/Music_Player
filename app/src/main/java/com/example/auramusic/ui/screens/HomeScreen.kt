package com.example.auramusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import coil.compose.AsyncImage
import com.example.auramusic.data.repository.Song
import com.example.auramusic.ui.components.GlassCard
import com.example.auramusic.ui.components.DarkCard
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    musicViewModel: MusicViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsStateWithLifecycle()
    val mostPlayed by viewModel.mostPlayed.collectAsStateWithLifecycle()
    val favoriteSongs by viewModel.favoriteSongs.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TatakaeBlack)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 40.dp)
    ) {
        // 1. Header & Dynamic Greeting
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = viewModel.greetingText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Keep Moving Forward",
                    fontSize = 13.sp,
                    color = CrimsonSecondary,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )
            }
        }

        // 2. Continue Listening Card (if there is recently played history)
        if (recentlyPlayed.isNotEmpty()) {
            val lastSong = recentlyPlayed.first()
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Continue Listening",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite,
                        letterSpacing = 0.5.sp
                    )
                    
                    DarkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clickable {
                                musicViewModel.playSong(recentlyPlayed, 0)
                            },
                        borderRadius = 18.dp,
                        glowColor = CrimsonPrimary.copy(alpha = 0.1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TatakaeSurface)
                            ) {
                                AsyncImage(
                                    model = lastSong.artworkUri,
                                    contentDescription = "Cover",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = lastSong.title,
                                    color = TextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = lastSong.artist,
                                    color = TextGray,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonSecondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    tint = TextWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Tactile Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Play Favorite Quick Action
                Box(modifier = Modifier.weight(1f)) {
                    DarkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clickable {
                                if (favoriteSongs.isNotEmpty()) {
                                    musicViewModel.playSong(favoriteSongs, 0)
                                }
                            },
                        borderRadius = 16.dp,
                        glowColor = CrimsonSecondary.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CrimsonSecondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Favs",
                                    tint = TextWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Favorites", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${favoriteSongs.size} tracks", color = TextGray, fontSize = 10.sp)
                            }
                        }
                    }
                }

                // Random Shuffle Quick Action
                Box(modifier = Modifier.weight(1f)) {
                    DarkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp)
                            .clickable {
                                val allSongs = musicViewModel.getQueue()
                                if (allSongs.isNotEmpty()) {
                                    musicViewModel.playSong(allSongs.shuffled(), 0)
                                }
                            },
                        borderRadius = 16.dp,
                        glowColor = CrimsonPrimary.copy(alpha = 0.1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TatakaeSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shuffle,
                                    contentDescription = "Shuffle",
                                    tint = CrimsonSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Tactile Shuffle", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Mix battlefield", color = TextGray, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // 4. Recently Played Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Recently Played",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 0.5.sp
                )

                if (recentlyPlayed.isEmpty()) {
                    DarkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        borderRadius = 18.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "No recently played tracks.",
                                color = TextGray,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(recentlyPlayed) { song ->
                            Column(
                                modifier = Modifier
                                    .width(110.dp)
                                    .clickable { musicViewModel.playSong(recentlyPlayed, recentlyPlayed.indexOf(song)) }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(TatakaeSurface)
                                ) {
                                    AsyncImage(
                                        model = song.artworkUri,
                                        contentDescription = "Cover",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = song.title,
                                    color = TextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = song.artist,
                                    color = TextGray,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Tactical Recommendations (Attack on Titan themed)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Tactical Selections",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 0.5.sp
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(viewModel.trendingPlaylists) { plist ->
                        DarkCard(
                            modifier = Modifier
                                .width(230.dp)
                                .height(120.dp),
                            borderRadius = 20.dp,
                            glowColor = Color(plist.gradientColors[0]).copy(alpha = 0.3f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = plist.gradientColors.map { Color(it).copy(alpha = 0.12f) }
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                    Text(
                                        text = plist.name,
                                        color = TextWhite,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = plist.description,
                                        color = TextGray,
                                        fontSize = 10.sp,
                                        maxLines = 2
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonSecondary)
                                        .align(Alignment.TopEnd)
                                        .clickable {
                                            val queue = musicViewModel.getQueue()
                                            if (queue.isNotEmpty()) {
                                                musicViewModel.playSong(queue.shuffled(), 0)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = TextWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Featured Top Played Tracks (Most Played)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Top Resonant Tracks",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite,
                    letterSpacing = 0.5.sp
                )

                if (mostPlayed.isEmpty()) {
                    DarkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        borderRadius = 18.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                "No tracks logged yet.",
                                color = TextGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        mostPlayed.forEachIndexed { index, song ->
                            DarkCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .clickable { musicViewModel.playSong(mostPlayed, index) },
                                borderRadius = 14.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${index + 1}",
                                        color = CrimsonSecondary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(32.dp)
                                    )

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
                                        Text(
                                            text = song.title,
                                            color = TextWhite,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = song.artist,
                                            color = TextGray,
                                            fontSize = 10.sp,
                                            maxLines = 1
                                        )
                                    }

                                    Text(
                                        text = "${song.playCount} plays",
                                        color = TextGray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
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
