package com.aknooniran.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aknooniran.app.compression.CompressionManager
import com.aknooniran.app.ui.theme.AknoonIranTheme
import kotlinx.coroutines.launch

@Composable
fun CompressionScreen(
    videoUri: Uri,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val compressionManager = remember { CompressionManager(context) }
    
    var isCompressing by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<CompressionManager.CompressionResult?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // SAF launcher for saving output
    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { outputUri ->
        outputUri?.let { uri ->
            isCompressing = true
            progress = 0
            errorMessage = null
            
            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                result = compressionManager.compressVideo(
                    inputUri = videoUri,
                    outputUri = uri,
                    onProgress = { p -> progress = p }
                )
                isCompressing = false
                
                if (result?.success == false) {
                    errorMessage = result?.errorMessage
                }
            }
        }
    }
    
    AknoonIranTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title
                Text(
                    text = "فشرده‌سازی ویدیو",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                
                // Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "تنظیمات فشرده‌سازی:",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("• کدک: H.264 (AVC)")
                        Text("• کیفیت: CRF 23 (حداکثر کیفیت بصری)")
                        Text("• سرعت: Slow (بهینه‌ترین)")
                        Text("• صدا: AAC 128kbps")
                        Text("• لوگو: هنوز اضافه نشده (فاز بعد)")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Compress Button (only if not compressing and no result)
                if (!isCompressing && result == null && errorMessage == null) {
                    Button(
                        onClick = {
                            val fileName = "compressed_${System.currentTimeMillis()}.mp4"
                            saveLauncher.launch(fileName)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("شروع فشرده‌سازی", style = MaterialTheme.typography.titleMedium)
                    }
                }
                
                // Progress Indicator
                if (isCompressing) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "در حال فشرده‌سازی...",
                                style = MaterialTheme.typography.titleMedium
                            )
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "لطفاً صبر کنید. این کار ممکن است چند دقیقه طول بکشد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                // Success Result
                if (result?.success == true) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "✅ فشرده‌سازی با موفقیت انجام شد!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("حجم ورودی: ${formatSize(result!!.inputSize)}")
                            Text("حجم خروجی: ${formatSize(result!!.outputSize)}")
                            Text(
                                text = "کاهش حجم: ${result!!.reductionPercent}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            // Share Button
                            Button(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "video/mp4"
                                        putExtra(Intent.EXTRA_STREAM, result!!.outputUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری ویدیو"))
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("اشتراک‌گذاری ویدیو")
                            }
                        }
                    }
                }
                
                // Error Result
                if (errorMessage != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "❌ خطا در فشرده‌سازی",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = {
                                    errorMessage = null
                                    result = null
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("تلاش مجدد")
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Back Button
                Button(
                    onClick = onNavigateBack,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("بازگشت")
                }
            }
        }
    }
}

private fun formatSize(bytes: Long): String {
    return when {
        bytes >= 1_000_000_000 -> String.format("%.2f GB", bytes / 1_000_000_000.0)
        bytes >= 1_000_000 -> String.format("%.2f MB", bytes / 1_000_000.0)
        bytes >= 1_000 -> String.format("%.2f KB", bytes / 1_000.0)
        else -> "$bytes B"
    }
}
