package com.iadel.voicemessage.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun WaveformVisualizer(
    amplitudes: List<Int>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barWidth = 4.dp.toPx()
        val barSpacing = 2.dp.toPx()
        val maxBars = (size.width / (barWidth + barSpacing)).toInt()
        val displayAmplitudes = amplitudes.takeLast(maxBars)

        displayAmplitudes.forEachIndexed { index, amplitude ->
            // Normalize amplitude from 0-32767 to 0-1
            val normalizedAmplitude = (amplitude / 32767f).coerceIn(0f, 1f)
            val barHeight = (normalizedAmplitude * size.height).coerceIn(4.dp.toPx(), size.height)
            val x = index * (barWidth + barSpacing)
            val y = (size.height - barHeight) / 2

            drawRect(
                color = Color(0xFF2196F3),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight)
            )
        }
    }
}