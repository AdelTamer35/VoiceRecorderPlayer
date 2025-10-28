package com.iadel.voicemessage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.iadel.voicemessage.data.local.VoiceRecordingEntity

@Composable
fun RecordingsList(
    recordings: List<VoiceRecordingEntity>,
    currentlyPlaying: String?,
    onPlay: (VoiceRecordingEntity) -> Unit,
    onDelete: (VoiceRecordingEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (recordings.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No recordings yet",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = recordings,
                key = { it.id }
            ) { recording ->
                RecordingItem(
                    recording = recording,
                    isPlaying = currentlyPlaying == recording.id,
                    onPlay = { onPlay(recording) },
                    onDelete = { onDelete(recording) }
                )
            }
        }
    }
}