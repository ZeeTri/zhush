package com.zfolderstudio.zhush.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassDisabled
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zfolderstudio.zhush.ui.theme.*

@Composable
fun TimerDialog(
    remainingSeconds: Long?,
    onSelectMinutes: (Int) -> Unit,
    onCancelTimer: () -> Unit,
    onDismiss: () -> Unit
) {
    val presets = listOf(15, 30, 45, 60, 90, 120)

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
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Sleep Timer",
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

                if (remainingSeconds != null) {
                    Button(
                        onClick = onCancelTimer,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentRedBg,
                            contentColor = AccentRed
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.HourglassDisabled,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = AccentRed
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Turn Off Active Timer", fontWeight = FontWeight.SemiBold)
                    }
                }

                Text(
                    text = "Set Timer Duration",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MidGrey
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in presets.chunked(2)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (mins in row) {
                                val label = when (mins) {
                                    15 -> "15 min"
                                    30 -> "30 min"
                                    45 -> "45 min"
                                    60 -> "1 hour"
                                    90 -> "1.5 hours"
                                    120 -> "2 hours"
                                    else -> "${mins}m"
                                }
                                Button(
                                    onClick = { onSelectMinutes(mins) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SurfaceLevel3,
                                        contentColor = PureWhite
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Sound will gently fade out over the final 60 seconds.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey,
                    fontSize = 12.sp
                )
            }
        }
    }
}
