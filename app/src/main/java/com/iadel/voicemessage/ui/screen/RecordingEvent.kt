package com.iadel.voicemessage.ui.screen

import com.iadel.voicemessage.data.local.VoiceRecordingEntity

// Events that the UI can trigger
sealed class RecordingEvent {
    object StartRecording : RecordingEvent()
    object StopRecording : RecordingEvent()
    data class PlayRecording(val recording: VoiceRecordingEntity) : RecordingEvent()
    object PausePlayback : RecordingEvent()
    object ResumePlayback : RecordingEvent()
    object StopPlayback : RecordingEvent()
    data class SeekTo(val position: Long) : RecordingEvent()
    data class DeleteRecording(val recording: VoiceRecordingEntity) : RecordingEvent()
    object ClearError : RecordingEvent()
    data class PermissionResult(val granted: Boolean) : RecordingEvent()
}