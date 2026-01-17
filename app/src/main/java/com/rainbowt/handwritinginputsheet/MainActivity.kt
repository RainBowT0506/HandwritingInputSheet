package com.rainbowt.handwritinginputsheet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rainbowt.handwriting_recognition.HandwritingInputSheet
import com.rainbowt.handwriting_recognition.HandwritingViewModel
import com.rainbowt.handwritinginputsheet.ui.theme.HandwritingInputSheetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HandwritingInputSheetTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var kanjiText by remember { mutableStateOf("") }
    var chineseText by remember { mutableStateOf("") }

    var showSheet by remember { mutableStateOf(false) }
    var currentLanguage by remember { mutableStateOf("ja") } // "ja" or "zh-TW"
    var activeField by remember { mutableStateOf<String?>(null) } // "kanji" or "chinese"

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val recognitionViewModel = HandwritingViewModel(1000L)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Handwriting Input Demo", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(32.dp))

            // Kanji Input Field
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = kanjiText,
                    onValueChange = { kanjiText = it },
                    label = { Text("Japanese (Kanji)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = true, // We want it enabled but maybe focused differently?
                    // To capture click efficiently without keyboard popping up immediately, 
                    // we might use a Box over it or readOnly = true + clickable.
                    // User request: "Click ... input field ... opens BottomSheet".
                    readOnly = true,
                    interactionSource = remember { MutableInteractionSource() }
                        .also { interactionSource ->
                            LaunchedEffect(interactionSource) {
                                interactionSource.interactions.collect { interaction ->
                                    if (interaction is PressInteraction.Release) {
                                        currentLanguage = "ja"
                                        activeField = "kanji"
                                        showSheet = true
                                    }
                                }
                            }
                        }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chinese Input Field
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = chineseText,
                    onValueChange = { chineseText = it },
                    label = { Text("Traditional Chinese") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    interactionSource = remember { MutableInteractionSource() }
                        .also { interactionSource ->
                            LaunchedEffect(interactionSource) {
                                interactionSource.interactions.collect { interaction ->
                                    if (interaction is PressInteraction.Release) {
                                        currentLanguage = "zh-TW"
                                        activeField = "chinese"
                                        showSheet = true
                                    }
                                }
                            }
                        }
                )
            }
        }

        if (showSheet) {
            HandwritingInputSheet(
                onDismissRequest = { showSheet = false },
                onTextRecognized = { recognized ->
                    if (activeField == "kanji") {
                        kanjiText += recognized
                    } else if (activeField == "chinese") {
                        chineseText += recognized
                    }
                },
                languageCode = currentLanguage,
                sheetState = sheetState,
                viewModel = recognitionViewModel
            )
        }
    }
}