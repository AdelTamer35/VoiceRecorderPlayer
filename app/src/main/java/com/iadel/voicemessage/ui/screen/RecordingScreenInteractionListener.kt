package com.iadel.voicemessage.ui.screen

import com.iadel.voicemessage.data.local.VoiceRecordingEntity

interface RecordingScreenInteractionListener{
    fun startRecording()
    fun stopRecording()
    fun playRecording(recording: VoiceRecordingEntity)
    fun pausePlayback()
    fun resumePlayback()
    fun stopPlayback()
    fun seekTo(position: Long)
    fun deleteRecording(recording: VoiceRecordingEntity)
    fun clearError()
    fun handlePermission(granted: Boolean)
}