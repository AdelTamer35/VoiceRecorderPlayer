package com.iadel.voicemessage.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iadel.voicemessage.data.local.VoiceRecordingEntity
import com.iadel.voicemessage.data.repository.AudioRepository
import com.iadel.voicemessage.utils.AudioPlayer
import com.iadel.voicemessage.utils.AudioRecorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class RecordingViewModel(
    private val repository: AudioRepository,
    private val audioRecorder: AudioRecorder,
    private val audioPlayer: AudioPlayer
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordingUiState())
    val uiState: StateFlow<RecordingUiState> = _uiState.asStateFlow()

    private var recordingJob: Job? = null
    private var playbackJob: Job? = null

    init {
        viewModelScope.launch {
            repository.getAllRecordings()
                .collect { recordings ->
                    _uiState.update { it.copy(recordings = recordings) }
                }
        }
    }

    fun onEvent(event: RecordingEvent) {
        when (event) {
            is RecordingEvent.StartRecording -> startRecording()
            is RecordingEvent.StopRecording -> stopRecording()
            is RecordingEvent.PlayRecording -> playRecording(event.recording)
            is RecordingEvent.PausePlayback -> pausePlayback()
            is RecordingEvent.ResumePlayback -> resumePlayback()
            is RecordingEvent.StopPlayback -> stopPlayback()
            is RecordingEvent.SeekTo -> seekTo(event.position)
            is RecordingEvent.DeleteRecording -> deleteRecording(event.recording)
            is RecordingEvent.ClearError -> clearError()
            is RecordingEvent.PermissionResult -> handlePermission(event.granted)
        }
    }

    private fun startRecording() {
        if (!_uiState.value.permissionGranted) {
            _uiState.update { it.copy(error = "Microphone permission required") }
            return
        }

        // Stop any playing audio
        stopPlayback()

        val startTime = System.currentTimeMillis()
        val amplitudesList = mutableListOf<Int>()

        // Start MediaRecorder
        val file = audioRecorder.startRecording()
        if (file == null) {
            _uiState.update { it.copy(error = "Failed to start recording") }
            return
        }

        // Update state to Recording
        _uiState.update {
            it.copy(
                recordingState = RecordingState.Recording(),
                error = null
            )
        }

        // Start periodic updates (duration + amplitudes)
        recordingJob = viewModelScope.launch {
            while (true) {
                delay(100) // Update every 100ms

                val currentDuration = System.currentTimeMillis() - startTime
                val amplitude = audioRecorder.getMaxAmplitude()

                amplitudesList.add(amplitude)

                _uiState.update {
                    it.copy(
                        recordingState = RecordingState.Recording(
                            duration = currentDuration,
                            amplitudes = amplitudesList.toList()
                        )
                    )
                }
            }
        }
    }

    private fun stopRecording() {
        recordingJob?.cancel()
        recordingJob = null

        // Update state to Stopping
        _uiState.update { it.copy(recordingState = RecordingState.Stopping) }

        viewModelScope.launch {
            val result = audioRecorder.stopRecording()

            if (result != null) {
                // Save to database
                repository.saveRecording(result)
            } else {
                _uiState.update { it.copy(error = "Failed to save recording") }
            }

            // Back to Idle
            _uiState.update { it.copy(recordingState = RecordingState.Idle) }
        }
    }

    private fun playRecording(recording: VoiceRecordingEntity) {
        // Stop any current playback
        stopPlayback()

        // Stop recording if active
        if (_uiState.value.recordingState is RecordingState.Recording) {
            stopRecording()
        }

        val file = File(recording.filePath)
        if (!file.exists()) {
            _uiState.update { it.copy(error = "Recording file not found") }
            return
        }

        audioPlayer.startPlaying(file) {
            // Called when playback completes
            _uiState.update { it.copy(playbackState = PlaybackState.Idle) }
            playbackJob?.cancel()
            playbackJob = null
        }

        _uiState.update {
            it.copy(
                playbackState = PlaybackState.Playing(
                    recordingId = recording.id,
                    currentPosition = 0L,
                    duration = recording.durationMs
                )
            )
        }

        // Start position updates
        playbackJob = viewModelScope.launch {
            while (true) {
                delay(100)

                val currentPos = audioPlayer.getCurrentPosition().toLong()

                _uiState.update { state ->
                    if (state.playbackState is PlaybackState.Playing) {
                        state.copy(
                            playbackState = state.playbackState.copy(
                                currentPosition = currentPos
                            )
                        )
                    } else state
                }
            }
        }
    }

    private fun pausePlayback() {
        playbackJob?.cancel()
        audioPlayer.pause()

        _uiState.update { state ->
            if (state.playbackState is PlaybackState.Playing) {
                state.copy(
                    playbackState = PlaybackState.Paused(
                        recordingId = state.playbackState.recordingId,
                        currentPosition = state.playbackState.currentPosition,
                        duration = state.playbackState.duration
                    )
                )
            } else state
        }
    }

    private fun resumePlayback() {
        audioPlayer.resume()

        _uiState.update { state ->
            if (state.playbackState is PlaybackState.Paused) {
                state.copy(
                    playbackState = PlaybackState.Playing(
                        recordingId = state.playbackState.recordingId,
                        currentPosition = state.playbackState.currentPosition,
                        duration = state.playbackState.duration
                    )
                )
            } else state
        }

        // Restart position updates
        playbackJob = viewModelScope.launch {
            while (true) {
                delay(100)
                val currentPos = audioPlayer.getCurrentPosition().toLong()
                _uiState.update { state ->
                    if (state.playbackState is PlaybackState.Playing) {
                        state.copy(
                            playbackState = state.playbackState.copy(
                                currentPosition = currentPos
                            )
                        )
                    } else state
                }
            }
        }
    }

    private fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        audioPlayer.stopPlaying()
        _uiState.update { it.copy(playbackState = PlaybackState.Idle) }
    }

    private fun seekTo(position: Long) {
        audioPlayer.seekTo(position.toInt())
        _uiState.update { state ->
            when (val playback = state.playbackState) {
                is PlaybackState.Playing -> state.copy(
                    playbackState = playback.copy(currentPosition = position)
                )

                is PlaybackState.Paused -> state.copy(
                    playbackState = playback.copy(currentPosition = position)
                )

                else -> state
            }
        }
    }

    private fun deleteRecording(recording: VoiceRecordingEntity) {
        // Stop playback if this recording is playing
        if (_uiState.value.playbackState is PlaybackState.Playing &&
            (_uiState.value.playbackState as PlaybackState.Playing).recordingId == recording.id
        ) {
            stopPlayback()
        }

        viewModelScope.launch {
            repository.deleteRecording(recording)
        }
    }

    private fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun handlePermission(granted: Boolean) {
        _uiState.update { it.copy(permissionGranted = granted) }
    }

    override fun onCleared() {
        super.onCleared()
        recordingJob?.cancel()
        playbackJob?.cancel()
        repository.release()
    }
}