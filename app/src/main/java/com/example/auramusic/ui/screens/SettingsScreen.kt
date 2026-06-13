package com.example.auramusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import com.example.auramusic.ui.viewmodel.HomeViewModel
import com.example.auramusic.ui.viewmodel.MusicViewModel
import com.example.auramusic.theme.*

// ─────────────────────────────────────────────────────────────────
// SETTINGS SCREEN
// Minimal settings rows. No stats chart. No anime refs.
// Rows: Theme · Audio Quality · Downloads · Sleep Timer · About
// ─────────────────────────────────────────────────────────────────
@Composable
fun SettingsScreen(
    viewModel: MusicViewModel,
    homeViewModel: HomeViewModel,
    onNavigate: (NavKey) -> Unit
) {
    val sleepSeconds by viewModel.sleepTimerSeconds.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WaveBackground),
        contentPadding = PaddingValues(top = 32.dp, bottom = 48.dp)
    ) {
        // Header
        item {
            Text(
                text = "Settings",
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = WaveTextPrimary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Section: Appearance
        item { SettingsSectionLabel("Appearance") }
        item {
            SettingsRow(
                icon = Icons.Default.Palette,
                title = "Theme",
                value = "Light"
            ) {}
        }
        item { SettingsDivider() }

        // Section: Playback
        item { SettingsSectionLabel("Playback") }
        item {
            SettingsRow(
                icon = Icons.Default.HighQuality,
                title = "Audio Quality",
                value = "High"
            ) {}
        }
        item { SettingsDivider() }

        // Sleep Timer row
        item {
            val timerLabel = when {
                sleepSeconds <= 0 -> "Off"
                sleepSeconds < 60 -> "${sleepSeconds}s left"
                else -> "${sleepSeconds / 60}m ${sleepSeconds % 60}s left"
            }
            SettingsRow(
                icon = Icons.Default.AvTimer,
                title = "Sleep Timer",
                value = timerLabel
            ) {}
        }
        item { SettingsDivider() }

        // Sleep timer preset sub-row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "Off", 5 to "5m", 15 to "15m", 30 to "30m", 60 to "60m").forEach { (min, label) ->
                    val isActive = (sleepSeconds > 0 && min == sleepSeconds / 60) || (sleepSeconds == 0 && min == 0)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) WaveTextPrimary else WaveSecondSurface)
                            .clickable { viewModel.setSleepTimer(min) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (isActive) WaveSurface else WaveTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        item { SettingsDivider() }

        // Section: Storage
        item { SettingsSectionLabel("Storage") }
        item {
            SettingsRow(
                icon = Icons.Default.Download,
                title = "Downloads",
                value = "—"
            ) {}
        }
        item { SettingsDivider() }

        // Section: About
        item { SettingsSectionLabel("About") }
        item {
            SettingsRow(
                icon = Icons.Default.Info,
                title = "WAVE Music Player",
                value = "v1.0.0"
            ) {}
        }
        item { SettingsDivider() }

        // Footer
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Minimal dot logo
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(WaveTextPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(WaveBackground)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("WAVE", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = WaveTextPrimary, letterSpacing = 4.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Minimal. Focused. Beautiful.", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = WaveTextDisabled)
                }
            }
        }
    }
}

// ── Shared settings components ───────────────────────────────────
@Composable
private fun SettingsSectionLabel(title: String) {
    Text(
        text = title.uppercase(),
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = WaveTextDisabled,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = WaveTextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = WaveTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = WaveTextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = WaveTextDisabled,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 58.dp)
            .height(1.dp)
            .background(WaveDivider)
    )
}
