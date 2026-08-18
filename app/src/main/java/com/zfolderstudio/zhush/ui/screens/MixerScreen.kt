package com.zfolderstudio.zhush.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zfolderstudio.zhush.model.SoundCategory
import com.zfolderstudio.zhush.model.SoundItem
import com.zfolderstudio.zhush.model.SoundPreset
import com.zfolderstudio.zhush.ui.theme.*
import com.zfolderstudio.zhush.ui.viewmodel.MixerUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MixerScreen(
    uiState: MixerUiState,
    onToggleSound: (String) -> Unit,
    onVolumeChange: (String, Float) -> Unit,
    onToggleMasterPlayPause: () -> Unit,
    onStopAll: () -> Unit,
    onToggleAmoled: () -> Unit,
    onOpenTimerDialog: () -> Unit,
    onCloseTimerDialog: () -> Unit,
    onSetTimer: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onLoadPreset: (SoundPreset) -> Unit,
    onOpenSavePresetDialog: () -> Unit,
    onCloseSavePresetDialog: () -> Unit,
    onSavePreset: (String) -> Unit,
    onRequestDeletePreset: (SoundPreset) -> Unit,
    onCancelDeletePreset: () -> Unit,
    onConfirmDeletePreset: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SoundCategory?>(null) }

    val categories = remember {
        listOf(
            null to "All",
            SoundCategory.NOISE to "Noise",
            SoundCategory.NATURE to "Nature",
            SoundCategory.ATMOSPHERE to "Atmosphere",
            SoundCategory.RELAXATION to "Relaxation"
        )
    }

    val filteredSounds = remember(uiState.sounds, selectedCategory) {
        if (selectedCategory == null) uiState.sounds
        else uiState.sounds.filter { it.category == selectedCategory }
    }

    val activeCount = remember(uiState.sounds) {
        uiState.sounds.count { it.isPlaying }
    }

    Scaffold(
        containerColor = PureBlack,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "ZHush",
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        fontSize = 20.sp,
                        letterSpacing = (-0.5).sp
                    )
                },
                actions = {
                    if (uiState.remainingTimerSeconds != null) {
                        val mins = uiState.remainingTimerSeconds / 60
                        val secs = uiState.remainingTimerSeconds % 60
                        Surface(
                            shape = CircleShape,
                            color = SurfaceLevel2,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onOpenTimerDialog() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "Sleep Timer",
                                    tint = PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = String.format("%02d:%02d", mins, secs),
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        IconButton(onClick = onOpenTimerDialog) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Sleep Timer",
                                tint = MidGrey
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PureBlack
                )
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = activeCount > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = SurfaceLevel2,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "$activeCount active sound${if (activeCount > 1) "s" else ""}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                            if (uiState.remainingTimerSeconds != null) {
                                Text(
                                    text = "Timer: ${uiState.remainingTimerSeconds / 60}m ${uiState.remainingTimerSeconds % 60}s",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MidGrey
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onOpenSavePresetDialog,
                                colors = IconButtonDefaults.iconButtonColors(contentColor = PureWhite)
                            ) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = "Save mix")
                            }

                            FilledIconButton(
                                onClick = onToggleMasterPlayPause,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = PureWhite,
                                    contentColor = PureBlack
                                ),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (uiState.isPlaying) "Pause" else "Play",
                                    tint = PureBlack
                                )
                            }

                            IconButton(
                                onClick = onStopAll,
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = AccentRed
                                )
                            ) {
                                Icon(
                                    Icons.Default.Stop,
                                    contentDescription = "Stop all",
                                    tint = AccentRed
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack)
                .padding(padding)
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Surface(
                        color = SurfaceLevel2,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                if (activeCount > 0) onOpenSavePresetDialog()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Save preset",
                                tint = if (activeCount > 0) PureWhite else MutedGrey,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Save Mix",
                                color = if (activeCount > 0) PureWhite else MutedGrey,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                items(uiState.presets, key = { it.id }) { preset ->
                    val isActive = uiState.activePresetId == preset.id
                    Surface(
                        color = if (isActive) SurfaceLevel3 else SurfaceLevel1,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = { onLoadPreset(preset) },
                                onLongClick = {
                                    if (preset.isCustom) onRequestDeletePreset(preset)
                                }
                            )
                    ) {
                        Text(
                            text = preset.name,
                            color = if (isActive) PureWhite else LightGrey,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { (category, label) ->
                    val isSelected = selectedCategory == category
                    Surface(
                        color = if (isSelected) SurfaceLevel3 else SurfaceLevel1,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { selectedCategory = category }
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) PureWhite else MidGrey,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredSounds, key = { it.id }) { sound ->
                    SoundChannelRow(
                        sound = sound,
                        onToggle = { onToggleSound(sound.id) },
                        onVolumeChange = { onVolumeChange(sound.id, it) }
                    )
                }
            }
        }
    }

    if (uiState.showTimerDialog) {
        TimerDialog(
            remainingSeconds = uiState.remainingTimerSeconds,
            onSelectMinutes = onSetTimer,
            onCancelTimer = onCancelTimer,
            onDismiss = onCloseTimerDialog
        )
    }

    if (uiState.showSavePresetDialog) {
        SavePresetDialog(
            activeSounds = uiState.sounds.filter { it.isPlaying },
            onSavePreset = onSavePreset,
            onDismiss = onCloseSavePresetDialog
        )
    }

    if (uiState.presetToDelete != null) {
        val preset = uiState.presetToDelete
        AlertDialog(
            onDismissRequest = onCancelDeletePreset,
            containerColor = SurfaceLevel2,
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete Preset",
                    tint = AccentRed
                )
            },
            title = {
                Text(
                    text = "Delete Preset?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${preset.name}\"?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MidGrey
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDeletePreset,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentRed,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCancelDeletePreset,
                    colors = ButtonDefaults.textButtonColors(contentColor = MidGrey)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SoundChannelRow(
    sound: SoundItem,
    onToggle: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val isPlaying = sound.isPlaying

    val cardBg by animateColorAsState(
        targetValue = if (isPlaying) SurfaceLevel3 else SurfaceLevel1,
        animationSpec = tween(200),
        label = "CardBg"
    )

    Surface(
        color = cardBg,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggle() }
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPlaying) SurfaceLevel4 else SurfaceLevel2),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getSoundIcon(sound.iconName),
                        contentDescription = sound.name,
                        tint = if (isPlaying) PureWhite else MidGrey,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sound.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = sound.category.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPlaying) LightGrey else MidGrey,
                        fontSize = 12.sp
                    )
                }

                if (isPlaying) {
                    Surface(
                        color = SurfaceLevel4,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${(sound.volume * 100).toInt()}%",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isPlaying) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Slider(
                        value = sound.volume,
                        onValueChange = onVolumeChange,
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = PureWhite,
                            activeTrackColor = PureWhite,
                            inactiveTrackColor = SurfaceLevel4
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    )
                }
            }
        }
    }
}

fun getSoundIcon(name: String): ImageVector {
    return when (name) {
        "GraphicEq" -> Icons.Default.GraphicEq
        "Waves" -> Icons.Default.Waves
        "Tune" -> Icons.Default.Tune
        "WaterDrop" -> Icons.Default.WaterDrop
        "LocalFireDepartment" -> Icons.Default.LocalFireDepartment
        "Air" -> Icons.Default.Air
        else -> Icons.Default.MusicNote
    }
}
