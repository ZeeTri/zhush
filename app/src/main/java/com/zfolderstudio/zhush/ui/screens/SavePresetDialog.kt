package com.zfolderstudio.zhush.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zfolderstudio.zhush.model.SoundItem
import com.zfolderstudio.zhush.ui.theme.*

@Composable
fun SavePresetDialog(
    activeSounds: List<SoundItem>,
    onSavePreset: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var presetName by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceLevel2,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(22.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Save Sound Mix",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MidGrey,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    color = SurfaceLevel3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "CURRENT SOUNDS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MidGrey,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeSounds.joinToString(", ") { "${it.name} (${(it.volume * 100).toInt()}%)" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                TextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    placeholder = { Text("Preset Name (e.g., Midnight Focus)", color = MidGrey) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedContainerColor = SurfaceLevel3,
                        unfocusedContainerColor = SurfaceLevel3,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (presetName.isNotBlank()) {
                            onSavePreset(presetName.trim())
                        }
                    },
                    enabled = presetName.isNotBlank() && activeSounds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack,
                        disabledContainerColor = SurfaceLevel3,
                        disabledContentColor = MutedGrey
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Preset", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
