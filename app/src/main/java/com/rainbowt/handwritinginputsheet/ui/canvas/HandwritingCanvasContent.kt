package com.rainbowt.handwritinginputsheet.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun HandwritingCanvasContent(
    modifier: Modifier = Modifier.Companion,
    committedStrokes: List<List<Offset>>,
    currentStroke: List<Offset>,
    onStart: (Offset) -> Unit,
    onMove: (Offset) -> Unit,
    onEnd: (Offset?) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(Color.Companion.White)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> onStart(offset) },
                    onDrag = { change, _ -> onMove(change.position) },
                    onDragEnd = { onEnd(currentStroke.lastOrNull()) }
                )
            }
    ) {
        MiziGridDashed(
            modifier = Modifier.Companion.fillMaxSize(),
            innerAlpha = 0.5f
        )

        Canvas(modifier = Modifier.Companion.fillMaxSize()) {
            // committed strokes
            committedStrokes.forEach { pts ->
                if (pts.isNotEmpty()) {
                    val path = Path().apply {
                        moveTo(pts[0].x, pts[0].y)
                        for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                    }
                    drawPath(
                        path = path,
                        color = Color.Companion.Black,
                        style = Stroke(
                            width = 5.dp.toPx(),
                            cap = StrokeCap.Companion.Round,
                            join = StrokeJoin.Companion.Round
                        )
                    )
                }
            }

            // current stroke
            if (currentStroke.isNotEmpty()) {
                val path = Path().apply {
                    moveTo(currentStroke[0].x, currentStroke[0].y)
                    for (i in 1 until currentStroke.size) lineTo(
                        currentStroke[i].x,
                        currentStroke[i].y
                    )
                }
                drawPath(
                    path = path,
                    color = Color.Companion.Blue,
                    style = Stroke(
                        width = 5.dp.toPx(),
                        cap = StrokeCap.Companion.Round,
                        join = StrokeJoin.Companion.Round
                    )
                )
            }
        }
    }
}