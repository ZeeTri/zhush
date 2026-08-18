package com.zfolderstudio.zhush

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.zfolderstudio.zhush.ui.screens.MixerScreen
import com.zfolderstudio.zhush.ui.theme.ZHushTheme
import com.zfolderstudio.zhush.ui.viewmodel.MixerViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MixerViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            val uiState by viewModel.uiState.collectAsState()

            ZHushTheme(isAmoled = uiState.isAmoled) {
                MixerScreen(
                    uiState = uiState,
                    onToggleSound = { viewModel.toggleSound(it) },
                    onVolumeChange = { id, vol -> viewModel.updateVolume(id, vol) },
                    onToggleMasterPlayPause = { viewModel.toggleMasterPlayPause() },
                    onStopAll = { viewModel.stopAll() },
                    onToggleAmoled = { viewModel.toggleAmoled() },
                    onOpenTimerDialog = { viewModel.openTimerDialog() },
                    onCloseTimerDialog = { viewModel.closeTimerDialog() },
                    onSetTimer = { viewModel.setTimer(it) },
                    onCancelTimer = { viewModel.cancelTimer() },
                    onLoadPreset = { viewModel.loadPreset(it) },
                    onOpenSavePresetDialog = { viewModel.openSavePresetDialog() },
                    onCloseSavePresetDialog = { viewModel.closeSavePresetDialog() },
                    onSavePreset = { viewModel.saveCurrentAsPreset(it) },
                    onRequestDeletePreset = { viewModel.requestDeletePreset(it) },
                    onCancelDeletePreset = { viewModel.cancelDeletePreset() },
                    onConfirmDeletePreset = { viewModel.confirmDeletePreset() }
                )
            }
        }
    }
}
