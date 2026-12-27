package com.example.wordsearchsolver

import android.content.Context
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.util.DisplayMetrics
import android.view.WindowManager
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

 data class ScanResult(val message: String, val recognizedText: String = "")

class ScreenScanner(private val context: Context) {
    fun scan(callback: (ScanResult) -> Unit) {
        val data = CaptureSession.data
        if (data == null) {
            callback(ScanResult("Screen capture permission is missing.")); return
        }
        try {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            wm.defaultDisplay.getRealMetrics(metrics)
            val reader = ImageReader.newInstance(metrics.widthPixels, metrics.heightPixels, PixelFormat.RGBA_8888, 2)
            val mgr = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val projection: MediaProjection = mgr.getMediaProjection(CaptureSession.resultCode, data)
            var display: VirtualDisplay? = null
            display = projection.createVirtualDisplay("WordSearchCapture", metrics.widthPixels, metrics.heightPixels, metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader.surface, null, null)
            reader.setOnImageAvailableListener({ source ->
                val image = source.acquireLatestImage() ?: return@setOnImageAvailableListener
                val plane = image.planes[0]
                val buffer = plane.buffer
                val pixelStride = plane.pixelStride
                val rowStride = plane.rowStride
                val rowPadding = rowStride - pixelStride * metrics.widthPixels
                val padded = Bitmap.createBitmap(metrics.widthPixels + rowPadding / pixelStride, metrics.heightPixels, Bitmap.Config.ARGB_8888)
                padded.copyPixelsFromBuffer(buffer)
                val bitmap = Bitmap.createBitmap(padded, 0, 0, metrics.widthPixels, metrics.heightPixels)
                image.close()
                reader.setOnImageAvailableListener(null, null)
                display?.release(); reader.close(); projection.stop()
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(InputImage.fromBitmap(bitmap, 0))
                    .addOnSuccessListener { visionText ->
                        val text = visionText.text
                        val lines = visionText.textBlocks.flatMap { it.lines }.joinToString("\n") { it.text }
                        val parsed = PuzzleParser.parse(lines)
                        val msg = if (parsed.words.isNotEmpty()) {
                            "Detected ${parsed.words.size} candidate words. ${if (parsed.grid.isNotEmpty()) "Grid rows: ${parsed.grid.size}." else "Grid recognition needs calibration."} This prototype reports paths; verify the screen before enabling automatic selection.\n\nWords: ${parsed.words.joinToString(", ")}"
                        } else "Text captured, but the puzzle layout could not be confidently parsed. Try keeping the full puzzle visible.\n\n$text"
                        callback(ScanResult(msg, text))
                    }
                    .addOnFailureListener { callback(ScanResult("Text recognition failed: ${it.localizedMessage}")) }
            }, null)
        } catch (e: Exception) {
            callback(ScanResult("Could not capture the screen: ${e.localizedMessage}"))
        }
    }
}
