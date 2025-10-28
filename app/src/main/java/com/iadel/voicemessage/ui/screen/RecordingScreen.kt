package com.iadel.voicemessage.ui.screen

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.iadel.voicemessage.ui.components.PlaybackControls
import com.iadel.voicemessage.ui.components.RecordButton
import com.iadel.voicemessage.ui.components.RecordingIndicator
import com.iadel.voicemessage.ui.components.RecordingsList
import com.iadel.voicemessage.ui.components.StopButton

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RecordingScreen(viewModel: RecordingViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val permissionState = rememberPermissionState(
        permission = Manifest.permission.RECORD_AUDIO
    )

    LaunchedEffect(permissionState.status.isGranted) {
        viewModel.onEvent(RecordingEvent.PermissionResult(permissionState.status.isGranted))
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = {
            uiState.error?.let { error ->
                Snackbar(
                    action = {
                        TextButton(onClick = { viewModel.onEvent(RecordingEvent.ClearError) }) {
                            Text("Dismiss")
                        }
                    }
                ) {
                    Text(error)
                }
            }
        }
    ) { paddingValues ->
        if (!permissionState.status.isGranted) {
            PermissionRequestScreen(
                shouldShowRationale = permissionState.status.shouldShowRationale,
                onRequestPermission = { permissionState.launchPermissionRequest() }
            )
        } else {
            MainRecordingContent(
                uiState = uiState,
                viewModel = viewModel,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
fun PermissionRequestScreen(
    shouldShowRationale: Boolean,
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (shouldShowRationale) {
                "The microphone permission is needed to record audio. Please grant the permission."
            } else {
                "This app requires microphone permission to record audio."
            },
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Button(onClick = onRequestPermission) {
            Text("Grant Permission")
        }
    }
}

@Composable
fun MainRecordingContent(
    uiState: RecordingUiState,
    viewModel: RecordingViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Recording Controls Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // React to recording state
                when (val recordingState = uiState.recordingState) {
                    is RecordingState.Idle -> {
                        RecordButton(
                            onClick = { viewModel.onEvent(RecordingEvent.StartRecording) }
                        )
                    }

                    is RecordingState.Recording -> {
                        RecordingIndicator(
                            duration = recordingState.duration,
                            amplitudes = recordingState.amplitudes
                        )
                        StopButton(
                            onClick = { viewModel.onEvent(RecordingEvent.StopRecording) }
                        )
                    }

                    is RecordingState.Stopping -> {
                        CircularProgressIndicator()
                        Text("Processing...")
                    }
                }
            }
        }

        // Playback Controls Section
        if (uiState.playbackState != PlaybackState.Idle) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                when (val playbackState = uiState.playbackState) {
                    is PlaybackState.Playing -> {
                        PlaybackControls(
                            currentPosition = playbackState.currentPosition,
                            duration = playbackState.duration,
                            onPause = { viewModel.onEvent(RecordingEvent.PausePlayback) },
                            onSeek = { viewModel.onEvent(RecordingEvent.SeekTo(it)) }
                        )
                    }

                    is PlaybackState.Paused -> {
                        PlaybackControls(
                            currentPosition = playbackState.currentPosition,
                            duration = playbackState.duration,
                            onResume = { viewModel.onEvent(RecordingEvent.ResumePlayback) },
                            onSeek = { viewModel.onEvent(RecordingEvent.SeekTo(it)) }
                        )
                    }

                    else -> { /* Idle */
                    }
                }
            }
        }

        Text(
            text = "Recordings",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        RecordingsList(
            recordings = uiState.recordings,
            currentlyPlaying = (uiState.playbackState as? PlaybackState.Playing)?.recordingId,
            onPlay = { viewModel.onEvent(RecordingEvent.PlayRecording(it)) },
            onDelete = { viewModel.onEvent(RecordingEvent.DeleteRecording(it)) }
        )
    }
}