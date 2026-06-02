package com.example.auramusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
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
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.ui.viewmodel.SearchViewModel
import com.example.auramusic.theme.*

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    musicViewModel: MusicViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val history by viewModel.searchHistory.collectAsStateWithLifecycle()
    val results by viewModel.searchResults.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(TatakaeBlack)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 28.dp, bottom = 40.dp)
    ) {
        // 1. Title
        item {
            Text(
                text = "Search",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                letterSpacing = 0.5.sp
            )
        }

        // 2. Search Bar Input
        item {
            DarkCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                borderRadius = 16.dp,
                glowColor = if (query.isNotEmpty()) CrimsonSecondary.copy(alpha = 0.15f) else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = CrimsonSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search tracks, artists, albums...",
                                color = TextGray.copy(alpha = 0.6f),
                                fontSize = 14.sp
                            )
                        }
                        
                        TextField(
                            value = query,
                            onValueChange = { viewModel.onSearchQueryChanged(it) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = TextWhite.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        // 3. Search History Chips (Visible when query is empty)
        if (query.isEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Searches",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        
                        if (history.isNotEmpty()) {
                            Text(
                                text = "Clear All",
                                color = CrimsonSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clickable { viewModel.clearSearchHistory() }
                                    .padding(4.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (history.isEmpty()) {
                        Text(
                            text = "No recent searches.",
                            color = TextGray,
                            fontSize = 12.sp
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(history) { tag ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(TatakaeSurface)
                                        .clickable {
                                            viewModel.onSearchQueryChanged(tag)
                                            viewModel.addSearchToHistory(tag)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        color = CrimsonSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Search Results Group (Visible when query is not empty)
        if (query.isNotEmpty()) {
            val songs = results.songs
            val artists = results.artists
            val albums = results.albums

            if (songs.isEmpty() && artists.isEmpty() && albums.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No items matched your search.",
                            color = TextGray,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                // Section: Matching Songs
                if (songs.isNotEmpty()) {
                    item {
                        Text(
                            text = "Songs",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    items(songs) { song ->
                        DarkCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clickable {
                                    viewModel.addSearchToHistory(query)
                                    musicViewModel.playSong(songs, songs.indexOf(song))
                                },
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
                            }
                        }
                    }
                }

                // Section: Matching Artists
                if (artists.isNotEmpty()) {
                    item {
                        Text(
                            text = "Artists",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    items(artists) { artistName ->
                        DarkCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clickable {
                                    viewModel.addSearchToHistory(query)
                                    // Simply trigger a quick search filter on artist
                                    viewModel.onSearchQueryChanged(artistName)
                                },
                            borderRadius = 12.dp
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
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CrimsonGlow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Artist",
                                        tint = CrimsonSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = artistName,
                                    color = TextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Section: Matching Albums
                if (albums.isNotEmpty()) {
                    item {
                        Text(
                            text = "Albums",
                            color = TextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    items(albums) { albumName ->
                        DarkCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clickable {
                                    viewModel.addSearchToHistory(query)
                                    viewModel.onSearchQueryChanged(albumName)
                                },
                            borderRadius = 12.dp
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
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CrimsonGlow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Album",
                                        tint = CrimsonSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = albumName,
                                    color = TextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
