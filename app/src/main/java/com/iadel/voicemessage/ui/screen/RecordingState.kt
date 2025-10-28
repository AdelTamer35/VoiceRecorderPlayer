package com.iadel.voicemessage.ui.screen

import com.iadel.voicemessage.data.local.VoiceRecordingEntity

sealed class RecordingState {
    object Idle : RecordingState()
    data class Recording(
        val duration: Long = 0L,
        val amplitudes: List<Int> = emptyList()
    ) : RecordingState()
    object Stopping : RecordingState()
}

sealed class PlaybackState {
    object Idle : PlaybackState()
    data class Playing(
        val recordingId: String,
        val currentPosition: Long,
        val duration: Long
    ) : PlaybackState()
    data class Paused(
        val recordingId: String,
        val currentPosition: Long,
        val duration: Long
    ) : PlaybackState()
}

data class RecordingUiState(
    val recordingState: RecordingState = RecordingState.Idle,
    val playbackState: PlaybackState = PlaybackState.Idle,
    val recordings: List<VoiceRecordingEntity> = emptyList(),
    val error: String? = null,
    val permissionGranted: Boolean = false
)