package com.example.auramusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.auramusic.ui.components.DarkCard
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*

@Composable
fun SettingsScreen(
    viewModel: MusicViewModel,
    homeViewModel: HomeViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val sleepSeconds by viewModel.sleepTimerSeconds.collectAsStateWithLifecycle()
    val mostPlayed by homeViewModel.mostPlayed.collectAsStateWithLifecycle()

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
                text = "Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhite,
                letterSpacing = 0.5.sp
            )
        }

        // 2. Sleep Timer Settings Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Sleep Timer",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                DarkCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderRadius = 20.dp,
                    glowColor = CrimsonSecondary.copy(alpha = 0.12f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(CrimsonGlow),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AvTimer, contentDescription = "Timer", tint = CrimsonSecondary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column {
                                Text(
                                    text = if (sleepSeconds > 0) "Timer Active" else "Inactive",
                                    color = TextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (sleepSeconds > 0) {
                                        val minutes = sleepSeconds / 60
                                        val seconds = sleepSeconds % 60
                                        "Playback will pause in ${minutes}m ${seconds}s"
                                    } else {
                                        "Configure timer to turn off music automatically"
                                    },
                                    color = TextGray,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0 to "Off", 5 to "5m", 15 to "15m", 30 to "30m", 60 to "60m").forEach { (minutes, label) ->
                                val isActivePreset = (sleepSeconds > 0 && minutes == sleepSeconds / 60) || (sleepSeconds == 0 && minutes == 0)
                                Button(
                                    onClick = { viewModel.setSleepTimer(minutes) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isActivePreset) CrimsonSecondary else TatakaeSurface
                                    ),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        color = TextWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Theme Info Settings Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "TATAKAE Aesthetics",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                DarkCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CrimsonGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = "Palette", tint = CrimsonSecondary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("TATAKAE Premium Dark Theme", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Sleek industrial layout with Mikasa-scarf crimson accents.", color = TextGray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // 4. Statistics Chart representation
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Resonant Statistics",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                DarkCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderRadius = 22.dp,
                    glowColor = CrimsonSecondary.copy(alpha = 0.12f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShowChart, contentDescription = "Stats", tint = CrimsonSecondary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Track Play Statistics", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        if (mostPlayed.isEmpty()) {
                            Text(
                                text = "No statistics collected yet. Start playing tracks!",
                                color = TextGray,
                                fontSize = 11.sp
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                mostPlayed.take(4).forEach { song ->
                                    val maxPlayCount = mostPlayed.maxOfOrNull { it.playCount } ?: 1
                                    val ratio = if (maxPlayCount > 0) song.playCount.toFloat() / maxPlayCount.toFloat() else 0f
                                    
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(song.title, color = TextWhite, fontSize = 11.sp, maxLines = 1, modifier = Modifier.weight(1f))
                                            Text("${song.playCount} plays", color = CrimsonSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }

                                        // Horizontal bar graph
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(TatakaeSurface)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(ratio.coerceIn(0.05f, 1.0f))
                                                    .fillMaxHeight()
                                                    .background(CrimsonSecondary)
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

        // 5. Version Info
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Version",
                    tint = TextDim,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("TATAKAE - v1.0.0", color = TextDim, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Keep Moving Forward", color = TextDim, fontSize = 9.sp)
            }
        }
    }
}
