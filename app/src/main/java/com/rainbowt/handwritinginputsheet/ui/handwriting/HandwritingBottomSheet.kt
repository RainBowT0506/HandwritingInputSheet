package com.rainbowt.handwritinginputsheet.ui.handwriting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rainbowt.handwritinginputsheet.R
import com.rainbowt.handwritinginputsheet.ui.canvas.HandwritingCanvas
import com.rainbowt.handwritinginputsheet.ui.canvas.HandwritingCanvasContent
import com.rainbowt.handwritinginputsheet.ui.component.EraserButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandwritingInputSheet(
    onDismissRequest: () -> Unit,
    onTextRecognized: (String) -> Unit,
    languageCode: String, // "ja" or "zh-TW"
    sheetState: SheetState,
    title: String? = null,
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
                .padding(top = 8.dp, start = 16.dp, end = 16.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(20.dp))
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (!isModelReady) {
                Spacer(modifier = Modifier.height(20.dp))
                CircularProgressIndicator()
                Text("Downloading Model...", modifier = Modifier.padding(top = 8.dp))
                Spacer(modifier = Modifier.height(20.dp))
            } else {
                HandwritingCanvas(viewModel = viewModel)
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EraserButton(
                        onClick = { viewModel.clearCanvas() }
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }

            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 420)
@Composable
private fun HandwritingCanvasPreview() {
    val fakeCommitted = listOf(
        listOf(
            Offset(60f, 70f), Offset(90f, 90f), Offset(130f, 80f),
            Offset(160f, 110f), Offset(190f, 95f)
        ),
        listOf(
            Offset(70f, 160f), Offset(75f, 200f), Offset(80f, 240f)
        )
    )

    val fakeCurrent = listOf(
        Offset(120f, 40f), Offset(150f, 55f), Offset(180f, 60f)
    )

    MaterialTheme {
        HandwritingCanvasContent(
            committedStrokes = fakeCommitted,
            currentStroke = fakeCurrent,
            onStart = {},
            onMove = {},
            onEnd = {}
        )
    }
}
