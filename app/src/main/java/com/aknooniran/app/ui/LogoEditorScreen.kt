package com.aknooniran.app.ui

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.aknooniran.app.data.DataStoreManager
import com.aknooniran.app.data.LogoSettings
import com.aknooniran.app.R
import com.aknooniran.app.ui.theme.AknoonIranTheme

@Composable
fun LogoEditorScreen(
    videoUri: Uri,
    dataStoreManager: DataStoreManager,
    onConfirm: () -> Unit
) {
    // Logo state - initialized with saved values
    val coroutineScope = rememberCoroutineScope()
    var logoOffsetX by remember { mutableStateOf(0f) }
    var logoOffsetY by remember { mutableStateOf(0f) }
    var logoOpacity by remember { mutableStateOf(0.8f) }
    var logoScale by remember { mutableStateOf(1.0f) }
    var isAtBoundary by remember { mutableStateOf(false) }
    
    // Preview area size
    var previewSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current

    // Load saved settings when screen opens
    LaunchedEffect(Unit) {
        dataStoreManager.logoSettingsFlow.collect { settings ->
            logoOffsetX = settings.offsetX
            logoOffsetY = settings.offsetY
            logoOpacity = settings.opacity
            logoScale = settings.scale
        }
    }

    // Helper function to save settings (debounced)
    val saveSettings: () -> Unit = remember {
        {
            coroutineScope.launch {
                dataStoreManager.saveLogoSettings(
                    LogoSettings(
                        offsetX = logoOffsetX,
                        offsetY = logoOffsetY,
                        opacity = logoOpacity,
                        scale = logoScale
                    )
                )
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
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = "ویرایشگر لوگو",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                // Video Preview Area with Logo Overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Gray.copy(alpha = 0.3f))
                        .onSizeChanged { size ->
                            previewSize = size
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Video Player (paused)
                    ExoPlayerVideoView(
                        videoUri = videoUri,
                        modifier = Modifier.fillMaxSize(),
                        playWhenReady = false
                    )
                    
                    // Logo Overlay
                    Image(
                        painter = painterResource(id = R.drawable.logo_transparent),
                        contentDescription = "Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size((100 * logoScale).dp)
                            .offset(
                                x = with(density) { logoOffsetX.toDp() },
                                y = with(density) { logoOffsetY.toDp() }
                            )
                            .graphicsLayer(alpha = logoOpacity)
                            .then(
                                if (isAtBoundary) {
                                    Modifier.border(2.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragEnd = {
                                        isAtBoundary = false
                                    }
                                ) { change, dragAmount ->
                                    change.consume()
                                    
                                    val newX = logoOffsetX + dragAmount.x
                                    val newY = logoOffsetY + dragAmount.y
                                    
                                    val logoSizePx = with(density) { (100 * logoScale).dp.toPx() }
                                    
                                    val maxX = (previewSize.width - logoSizePx) / 2f
                                    val minX = -(previewSize.width - logoSizePx) / 2f
                                    val maxY = (previewSize.height - logoSizePx) / 2f
                                    val minY = -(previewSize.height - logoSizePx) / 2f
                                    
                                    val constrainedX = newX.coerceIn(minX, maxX)
                                    val constrainedY = newY.coerceIn(minY, maxY)
                                    
                                    isAtBoundary = (constrainedX != newX) || (constrainedY != newY)
                                    
                                    logoOffsetX = constrainedX
                                    logoOffsetY = constrainedY
                                    saveSettings()
                                }
                            }
                            .pointerInput(Unit) {
                                detectTransformGestures { _, _, zoom, _ ->
                                    val newScale = (logoScale * zoom).coerceIn(0.5f, 3.0f)
                                    logoScale = newScale
                                    
                                    val logoSizePx = with(density) { (100 * logoScale).dp.toPx() }
                                    val maxX = (previewSize.width - logoSizePx) / 2f
                                    val minX = -(previewSize.width - logoSizePx) / 2f
                                    val maxY = (previewSize.height - logoSizePx) / 2f
                                    val minY = -(previewSize.height - logoSizePx) / 2f
                                    
                                    logoOffsetX = logoOffsetX.coerceIn(minX, maxX)
                                    logoOffsetY = logoOffsetY.coerceIn(minY, maxY)
                                    saveSettings()
                                }
                            }
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Instructions
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "💡 راهنما:",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "• لوگو را بکشید تا جابجا شود",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "• با دو انگشت جمع/باز کنید تا اندازه تغییر کند",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Opacity Control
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("شفافیت", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${(logoOpacity * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = logoOpacity,
                            onValueChange = { 
                                logoOpacity = it 
                                saveSettings()
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Scale Control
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("اندازه", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${(logoScale * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = logoScale,
                            onValueChange = { 
                                logoScale = it 
                                saveSettings()
                            },
                            valueRange = 0.5f..3.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Reset Button
                Button(
                    onClick = {
                        logoOffsetX = 0f
                        logoOffsetY = 0f
                        logoOpacity = 0.8f
                        logoScale = 1.0f
                        saveSettings()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    Text(
                        text = "بازنشانی تنظیمات",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Confirm Button
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    Text(
                        text = "تایید و بازگشت",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
