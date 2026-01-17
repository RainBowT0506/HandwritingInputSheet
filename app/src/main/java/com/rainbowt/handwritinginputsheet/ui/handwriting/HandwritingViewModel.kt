package com.rainbowt.handwritinginputsheet.ui.handwriting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.digitalink.Ink
import com.rainbowt.handwritinginputsheet.domain.JapaneseCharacterValidator
import com.rainbowt.handwritinginputsheet.domain.RecognitionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HandwritingViewModel : ViewModel() {

    private val recognitionManager = RecognitionManager()
    
    private var inkBuilder = Ink.builder()
    private var strokeBuilder: Ink.Stroke.Builder? = null

    private val _strokes = MutableStateFlow<List<Ink.Stroke>>(emptyList())
    val strokes: StateFlow<List<Ink.Stroke>> = _strokes.asStateFlow()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isModelReady = MutableStateFlow(false)
    val isModelReady: StateFlow<Boolean> = _isModelReady.asStateFlow()

    private var recognitionJob: Job? = null

    private var currentLanguage: String = ""

    fun initializeModel(language: String) {
        currentLanguage = language
        viewModelScope.launch {
            _isModelReady.value = false
            val success = recognitionManager.setModel(language)
            _isModelReady.value = success
        }
    }

    fun startStroke(x: Float, y: Float, t: Long) {
        recognitionJob?.cancel()
        strokeBuilder = Ink.Stroke.builder()
        strokeBuilder?.addPoint(Ink.Point.create(x, y, t))
    }

    fun moveStroke(x: Float, y: Float, t: Long) {
        strokeBuilder?.addPoint(Ink.Point.create(x, y, t))
        // Optimize: Update UI stroke path here if needed, or just rely on Compose creating paths from points
        // For simplicity in Canvas, we might want to expose points directly or a Path object.
        // But for now, let's just trigger updates when stroke ends or maybe periodically if we want real-time drawing.
        // Real-time drawing usually handled in UI state, not here. Here we just build the Ink.
    }

    fun endStroke(x: Float, y: Float, t: Long) {
        val builder = strokeBuilder ?: return
        builder.addPoint(Ink.Point.create(x, y, t))
        val stroke = builder.build()
        inkBuilder.addStroke(stroke)
        strokeBuilder = null
        
        // Update valid strokes for UI drawing
        _strokes.value = _strokes.value + stroke
        
        startRecognitionTimer()
    }
    
    // For real-time drawing feedback on UI, we usually track the "current" stroke in the UI component state 
    // and commit it to ViewModel on up.

    private fun startRecognitionTimer() {
        recognitionJob?.cancel()
        recognitionJob = viewModelScope.launch {
            delay(2000) // 2 seconds debounce
            performRecognition()
        }
    }

    private suspend fun performRecognition() {
        if (!_isModelReady.value) return
        val ink = inkBuilder.build()
        if (ink.strokes.isEmpty()) return
        
        var result = recognitionManager.recognize(ink)
        
        if (currentLanguage == "ja") {
            result = JapaneseCharacterValidator.validate(result)
        }

        _recognizedText.value = result
        
        // Clear strokes after recognition found something? 
        // User request: "automatically recognize ... and fill back".
        // Usually we want to clear to allow writing next char.
        if (result.isNotEmpty()) {
            clearCanvas()
        }
    }

    fun clearCanvas() {
        inkBuilder = Ink.builder()
        _strokes.value = emptyList()
        // We don't clear recognizedText immediately so UI can consume it
    }
    
    fun onTextConsumed() {
        _recognizedText.value = ""
    }

    override fun onCleared() {
        super.onCleared()
        recognitionManager.close()
    }
}
