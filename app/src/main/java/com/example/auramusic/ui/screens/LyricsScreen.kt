package com.example.auramusic.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*

@Composable
fun LyricsScreen(
    viewModel: MusicViewModel,
    onClose: () -> Unit
) {
    val progress by viewModel.currentPosition.collectAsStateWithLifecycle()
    val colors by viewModel.artworkColors.collectAsStateWithLifecycle()

    val lyrics = viewModel.getLyricsForCurrentSong()
    
    // Find index of current playing lyric
    val activeIndex = lyrics.indexOfLast { progress >= it.first }.coerceAtLeast(0)

    val listState = rememberLazyListState()

    // Smoothly scroll to the active lyric index whenever it transitions
    LaunchedEffect(activeIndex) {
        if (lyrics.isNotEmpty()) {
            listState.animateScrollToItem(activeIndex)
        }
    }

    // Blend dominant artwork color with deep black background
    val dominantColor = colors.getOrElse(0) { CrimsonSecondary }
    val secondaryColor = colors.getOrElse(1) { TatakaeBlack }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        dominantColor.copy(alpha = 0.25f),
                        secondaryColor.copy(alpha = 0.15f),
                        TatakaeBlack
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(28.dp))
            
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LYRICS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextGray,
                    letterSpacing = 4.sp
                )

                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Scrolling Synced Lyrics view
            if (lyrics.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No synced lyrics available.",
                        color = TextGray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(28.dp),
                    contentPadding = PaddingValues(top = 100.dp, bottom = 300.dp)
                ) {
                    itemsIndexed(lyrics) { index, (timeMs, lineText) ->
                        val isActive = index == activeIndex
                        
                        // Active line is fully visible and slightly scaled up, other lines are translucent
                        val opacity by animateFloatAsState(if (isActive) 1.0f else 0.4f, label = "line_opacity")
                        val scale by animateFloatAsState(if (isActive) 1.08f else 0.96f, label = "line_scale")

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.seekTo(timeMs) }
                                .scale(scale)
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = lineText,
                                color = if (isActive) CrimsonSecondary else TextWhite.copy(alpha = opacity),
                                fontSize = if (isActive) 22.sp else 17.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
