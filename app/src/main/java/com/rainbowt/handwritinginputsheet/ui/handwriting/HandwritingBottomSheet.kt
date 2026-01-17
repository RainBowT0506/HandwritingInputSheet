package com.rainbowt.handwritinginputsheet.ui.handwriting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.mlkit.vision.digitalink.Ink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandwritingInputSheet(
    onDismissRequest: () -> Unit,
    onTextRecognized: (String) -> Unit,
    languageCode: String, // "ja" or "zh-TW"
    sheetState: SheetState,
    viewModel: HandwritingViewModel = viewModel()
) {
    LaunchedEffect(languageCode) {
        viewModel.initializeModel(languageCode)
    }

    val recognizedText by viewModel.recognizedText.collectAsState()
    val isModelReady by viewModel.isModelReady.collectAsState()

    LaunchedEffect(recognizedText) {
        if (recognizedText.isNotEmpty()) {
            onTextRecognized(recognizedText)
            viewModel.onTextConsumed()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Handwriting Input (${if (languageCode == "ja") "Kanji" else "Chinese"})",
                style = MaterialTheme.typography.titleMedium
            )
            
            if (!isModelReady) {
                Spacer(modifier = Modifier.height(20.dp))
                CircularProgressIndicator()
                Text("Downloading Model...", modifier = Modifier.padding(top = 8.dp))
                Spacer(modifier = Modifier.height(20.dp))
            } else {
                HandwritingCanvas(viewModel = viewModel)
                
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    TextButton(onClick = { viewModel.clearCanvas() }) {
                        Text("Clear")
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(onClick = onDismissRequest) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
fun HandwritingCanvas(viewModel: HandwritingViewModel) {
    val strokes by viewModel.strokes.collectAsState()
    
    // We maintain a local path for the current stroke being drawn for immediate feedback
    // The ViewModel strokes are the "committed" ones.
    // However, to keep it simple, we can just purely rely on ViewModel if latency is low enough, 
    // OR we can use a local mutable state for the current path.
    // Let's use a local path for the current drag.
    
    val currentPathPoints = remember { mutableStateListOf<Offset>() }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .background(Color.LightGray.copy(alpha = 0.2f))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPathPoints.clear()
                        currentPathPoints.add(offset)
                        viewModel.startStroke(offset.x, offset.y, System.currentTimeMillis())
                    },
                    onDrag = { change, dragAmount ->
                        val currentPoint = change.position
                        currentPathPoints.add(currentPoint)
                        viewModel.moveStroke(currentPoint.x, currentPoint.y, System.currentTimeMillis())
                    },
                    onDragEnd = {
                        // The last point logic is handled in ViewModel's endStroke
                        // We need the last point from currentPathPoints if available
                        if (currentPathPoints.isNotEmpty()) {
                             val last = currentPathPoints.last()
                             viewModel.endStroke(last.x, last.y, System.currentTimeMillis())
                        }
                        currentPathPoints.clear()
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw committed strokes
            strokes.forEach { stroke ->
                val path = Path()
                val points = stroke.points
                if (points.isNotEmpty()) {
                    path.moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        path.lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color.Black,
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            
            // Draw current stroke
            if (currentPathPoints.isNotEmpty()) {
                val path = Path()
                path.moveTo(currentPathPoints[0].x, currentPathPoints[0].y)
                for (i in 1 until currentPathPoints.size) {
                    path.lineTo(currentPathPoints[i].x, currentPathPoints[i].y)
                }
                drawPath(
                    path = path,
                    color = Color.Blue, // Different color for current stroke? Or same.
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}
