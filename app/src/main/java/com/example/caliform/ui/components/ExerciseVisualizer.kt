package com.example.caliform.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ExerciseVisualizer(
    visualType: String,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(260.dp),
    isAnimating: Boolean = true,
    exerciseId: String = ""
) {
    Exercise3DViewer(
        exerciseId = exerciseId,
        visualType = visualType,
        modifier = modifier,
        isPlayingExternal = if (!isAnimating) false else null,
        compactMode = false
    )
}
