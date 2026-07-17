package com.example

import android.annotation.SuppressLint
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EyeTrackingState(
    val cursorX: Float = 0.5f, // 0.0 to 1.0
    val cursorY: Float = 0.5f, // 0.0 to 1.0
    val isBlinking: Boolean = false
)

class FaceAnalyzer : ImageAnalysis.Analyzer {

    private val _state = MutableStateFlow(EyeTrackingState())
    val state: StateFlow<EyeTrackingState> = _state.asStateFlow()

    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL) // For eyes
        .build()

    private val detector = FaceDetection.getClient(options)

    // Sensitivity tuning
    private val yawRange = 25f // Degrees
    private val pitchRange = 15f // Degrees

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            detector.process(image)
                .addOnSuccessListener { faces ->
                    processFaces(faces)
                }
                .addOnFailureListener {
                    // Ignore errors, we just won't update
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    private fun processFaces(faces: List<Face>) {
        val face = faces.firstOrNull() ?: return

        // Euler Y (Yaw) - Left/Right
        // Usually, looking right (user's left) is positive, looking left is negative.
        // We'll normalize this to 0..1 (X axis)
        val yaw = face.headEulerAngleY
        val normalizedX = (-(yaw) / yawRange) * 0.5f + 0.5f
        val clampedX = normalizedX.coerceIn(0f, 1f)

        // Euler X (Pitch) - Up/Down
        // Usually, looking up is positive, looking down is negative.
        val pitch = face.headEulerAngleX
        // Since Y=0 is top on screen, looking up (positive pitch) should mean lower Y value
        val normalizedY = (-(pitch) / pitchRange) * 0.5f + 0.5f
        val clampedY = normalizedY.coerceIn(0f, 1f)

        // Blink detection
        val leftEyeOpen = face.leftEyeOpenProbability ?: 1.0f
        val rightEyeOpen = face.rightEyeOpenProbability ?: 1.0f
        
        val isBlinking = leftEyeOpen < 0.2f && rightEyeOpen < 0.2f

        // Smooth out the movement slightly by mixing with previous state, unless blinking
        val smoothingFactor = 0.6f
        
        _state.update { currentState ->
            currentState.copy(
                cursorX = currentState.cursorX * smoothingFactor + clampedX * (1 - smoothingFactor),
                cursorY = currentState.cursorY * smoothingFactor + clampedY * (1 - smoothingFactor),
                isBlinking = isBlinking
            )
        }
    }
}
