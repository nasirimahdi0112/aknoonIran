package com.aknooniran.app.compression

import android.content.Context
import android.net.Uri
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class CompressionManager(private val context: Context) {
    
    data class CompressionResult(
        val success: Boolean,
        val outputUri: Uri? = null,
        val inputSize: Long = 0,
        val outputSize: Long = 0,
        val reductionPercent: Int = 0,
        val errorMessage: String? = null
    )
    
    suspend fun compressVideo(
        inputUri: Uri,
        outputUri: Uri,
        onProgress: (Int) -> Unit
    ): CompressionResult = withContext(Dispatchers.IO) {
        try {
            // Step 1: Copy input URI to a temporary file (FFmpeg needs file paths)
            val inputFile = copyUriToCache(inputUri, "input_video.mp4")
            val inputSize = inputFile.length()
            
            // Step 2: Get a temporary file path for FFmpeg output
            val tempOutputFile = File(context.cacheDir, "output_temp.mp4")
            if (tempOutputFile.exists()) tempOutputFile.delete()
            
            // Step 3: Build FFmpeg command
            // H.264 with CRF 23, slow preset, AAC audio
            val ffmpegCommand = buildString {
                append("-i ${inputFile.absolutePath} ")
                append("-c:v libx264 ")
                append("-crf 23 ")
                append("-preset slow ")
                append("-c:a aac ")
                append("-b:a 128k ")
                append("-movflags +faststart ")
                append(tempOutputFile.absolutePath)
            }
            
            // Step 4: Execute FFmpeg command
            val session: FFmpegSession = FFmpegKit.execute(ffmpegCommand)
            
            // Step 5: Check result
            if (!ReturnCode.isSuccess(session.returnCode)) {
                return@withContext CompressionResult(
                    success = false,
                    errorMessage = "FFmpeg failed: ${session.failStackTrace}"
                )
            }
            
            // Step 6: Copy temp output to the user-selected URI
            copyFileToUri(tempOutputFile, outputUri)
            
            // Step 7: Calculate sizes
            val outputSize = tempOutputFile.length()
            val reductionPercent = if (inputSize > 0) {
                ((inputSize - outputSize).toFloat() / inputSize * 100).toInt()
            } else 0
            
            // Step 8: Cleanup temp files
            inputFile.delete()
            tempOutputFile.delete()
            
            CompressionResult(
                success = true,
                outputUri = outputUri,
                inputSize = inputSize,
                outputSize = outputSize,
                reductionPercent = reductionPercent
            )
            
        } catch (e: Exception) {
            CompressionResult(
                success = false,
                errorMessage = e.message ?: "Unknown error"
            )
        }
    }
    
    private fun copyUriToCache(uri: Uri, fileName: String): File {
        val file = File(context.cacheDir, fileName)
        if (file.exists()) file.delete()
        
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Cannot open input URI")
        
        return file
    }
    
    private fun copyFileToUri(sourceFile: File, destinationUri: Uri) {
        context.contentResolver.openOutputStream(destinationUri)?.use { output ->
            FileInputStream(sourceFile).use { input ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("Cannot open output URI")
    }
}
