package com.jarvis.app.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class VisionManager(private val context: Context) {

    private val highAccuracyOpts = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .build()

    private val faceDetector by lazy { FaceDetection.getClient(highAccuracyOpts) }
    private val objectDetector by lazy {
        ObjectDetection.getClient(
            ObjectDetectorOptions.Builder()
                .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                .enableMultipleObjects()
                .build()
        )
    }

    suspend fun analyze(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)

        faceDetector.process(image)
            .addOnSuccessListener { faces ->
                val facesInfo = if (faces.isNotEmpty()) {
                    "Detectei ${faces.size} rosto(s)."
                } else {
                    "Nenhum rosto detectado."
                }

                objectDetector.process(image)
                    .addOnSuccessListener { objects ->
                        val objectsInfo = if (objects.isNotEmpty()) {
                            "Objetos: ${objects.joinToString { it.labels.firstOrNull()?.text ?: "desconhecido" }}."
                        } else {
                            "Sem objetos reconhecidos."
                        }

                        cont.resume("$facesInfo $objectsInfo")
                    }
                    .addOnFailureListener { e ->
                        Log.e("VisionManager", "Erro objetos", e)
                        cont.resumeWithException(e)
                    }
            }
            .addOnFailureListener { e ->
                Log.e("VisionManager", "Erro faces", e)
                cont.resumeWithException(e)
            }
    }

    fun startCamera(onImageCaptured: suspend (Bitmap) -> Unit) {
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            try {
                val bitmap = captureImage()
                onImageCaptured(bitmap)
            } catch (e: Exception) {
                Log.e("VisionManager", "Erro captura", e)
            }
        }
    }

    private suspend fun captureImage(): Bitmap = suspendCancellableCoroutine { cont ->
        // Placeholder: aqui você integraria CameraX ou Intent de câmera
        // Para exemplo, retornamos um bitmap vazio
        val emptyBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        cont.resume(emptyBitmap)
    }
}
