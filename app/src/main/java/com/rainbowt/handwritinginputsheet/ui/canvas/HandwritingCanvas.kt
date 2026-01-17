package com.rainbowt.handwritinginputsheet.ui.canvas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import com.rainbowt.handwritinginputsheet.ui.handwriting.HandwritingViewModel

@Composable
fun HandwritingCanvas(viewModel: HandwritingViewModel) {
    val strokes by viewModel.strokes.collectAsState()
    val currentPathPoints = remember { mutableStateListOf<Offset>() }

    // 這裡把 VM 的 strokes 轉成 List<List<Offset>>
    val committed: List<List<Offset>> = remember(strokes) {
        strokes.map { stroke ->
            stroke.points.map { p -> Offset(p.x, p.y) }
        }
    }

    HandwritingCanvasContent(
        committedStrokes = committed,
        currentStroke = currentPathPoints,
        onStart = { offset ->
            currentPathPoints.clear()
            currentPathPoints.add(offset)
            viewModel.startStroke(offset.x, offset.y, System.currentTimeMillis())
        },
        onMove = { point ->
            currentPathPoints.add(point)
            viewModel.moveStroke(point.x, point.y, System.currentTimeMillis())
        },
        onEnd = { last ->
            if (last != null) {
                viewModel.endStroke(last.x, last.y, System.currentTimeMillis())
            }
            currentPathPoints.clear()
        }
    )
}