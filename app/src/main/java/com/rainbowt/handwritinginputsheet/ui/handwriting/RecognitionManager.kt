package com.rainbowt.handwritinginputsheet.ui.handwriting

import android.util.Log
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import kotlinx.coroutines.tasks.await

class RecognitionManager {
    private var recognizer: DigitalInkRecognizer? = null
    private var modelIdentifier: DigitalInkRecognitionModelIdentifier? = null

    suspend fun setModel(languageTag: String): Boolean {
        try {
            val modelId = DigitalInkRecognitionModelIdentifier.fromLanguageTag(languageTag)
                ?: return false
            modelIdentifier = modelId
            val model = DigitalInkRecognitionModel.builder(modelId).build()
            val remoteModelManager = RemoteModelManager.getInstance()
            
            if (!remoteModelManager.isModelDownloaded(model).await()) {
                 Log.d(TAG, "Model not downloaded, downloading: $languageTag")
                 remoteModelManager.download(model, DownloadConditions.Builder().build()).await()
            }
            
            Log.d(TAG, "Model ready: $languageTag")
            recognizer = DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            )
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error setting model: $e")
            return false
        }
    }

    suspend fun recognize(ink: Ink): String {
        val currentRecognizer = recognizer ?: return ""
        return try {
            val result = currentRecognizer.recognize(ink).await()
            if (result.candidates.isNotEmpty()) {
                result.candidates[0].text
            } else {
                ""
            }
        } catch (e: Exception) {
            Log.e(TAG, "Recognition failed: $e")
            ""
        }
    }
    
    fun close() {
        recognizer?.close()
        recognizer = null
    }

    companion object {
        private const val TAG = "RecognitionManager"
    }
}
