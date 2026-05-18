package com.tattoostudio.app.ui.screens.ar

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import com.tattoostudio.app.ui.theme.*
import com.tattoostudio.app.viewmodel.TattooViewModel
import kotlinx.coroutines.launch
import java.io.InputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AROverlayScreen(
    tattooId: Long,
    tattooViewModel: TattooViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    // AR transform state
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var scale by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var transparency by remember { mutableFloatStateOf(0.6f) }
    var tintColor by remember { mutableStateOf(Color.Black) }

    // Drawing state
    var isDrawingMode by remember { mutableStateOf(false) }
    var drawColor by remember { mutableStateOf(AmberGold) }
    var drawStrokeWidth by remember { mutableFloatStateOf(4f) }
    val strokes = remember { mutableStateListOf<StrokeData>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    // Tattoo image
    var tattooImageUri by remember { mutableStateOf("") }
    var tattooTitle by remember { mutableStateOf("") }
    var tattooBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var tattooAspectRatio by remember { mutableFloatStateOf(1f) }

    // UI state
    var showControls by remember { mutableStateOf(true) }
    var showColorPicker by remember { mutableStateOf(false) }
    val canvasSize = remember { mutableStateOf(Pair(0f, 0f)) }

    // Load tattoo
    LaunchedEffect(tattooId) {
        val tattoo = com.tattoostudio.app.TattooApp.instance.database.tattooDao().getTattooById(tattooId)
        tattoo?.let {
            tattooImageUri = it.imageUri
            tattooTitle = it.title

            // Load bitmap and get aspect ratio
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(Uri.parse(it.imageUri))
                val bmp = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                bmp?.let { bitmap ->
                    tattooAspectRatio = bitmap.width.toFloat() / bitmap.height.toFloat()
                    tattooBitmap = bitmap.asImageBitmap()
                }
            } catch (_: Exception) {}
        }
    }

    // Camera permission
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview
        if (hasCameraPermission) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }
                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner, cameraSelector, preview
                                )
                            } catch (_: Exception) {}
                        }, ContextCompat.getMainExecutor(ctx))
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InkBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CameraAlt,
                        null,
                        tint = TextMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Camera permission required",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold)
                    ) {
                        Text("Grant Permission", color = InkBlack)
                    }
                }
            }
        }

        // AR Overlay canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoom, rotationDelta ->
                        if (!isDrawingMode) {
                            offsetX += pan.x
                            offsetY += pan.y
                            scale *= zoom
                            rotation += rotationDelta
                            scale = scale.coerceIn(0.1f, 5f)
                        }
                    }
                }
        ) {
            canvasSize.value = Pair(size.width, size.height)

            // Draw the tattoo image with transformations
            tattooBitmap?.let { bmp ->
                val displayWidth = size.width * 0.7f
                val displayHeight = displayWidth / tattooAspectRatio
                val centerX = size.width / 2 + offsetX
                val centerY = size.height / 2 + offsetY

                withTransform({
                    translate(centerX, centerY)
                    rotate(rotation)
                    scale(scale, scale, Offset.Zero)
                }) {
                    // Draw image with transparency
                    drawImage(
                        image = bmp,
                        dstOffset = androidx.compose.ui.unit.IntOffset(
                            (-displayWidth / 2).toInt(),
                            (-displayHeight / 2).toInt()
                        ),
                        dstSize = androidx.compose.ui.unit.IntSize(
                            displayWidth.toInt(),
                            displayHeight.toInt()
                        ),
                        alpha = transparency,
                        colorFilter = ColorFilter.tint(tintColor, BlendMode.Multiply)
                    )

                    // Draw border
                    drawRect(
                        color = AmberGold.copy(alpha = 0.5f),
                        topLeft = Offset(-displayWidth / 2, -displayHeight / 2),
                        size = Size(displayWidth, displayHeight),
                        style = Stroke(width = 3f)
                    )
                }
            }

            // Draw freehand strokes
            strokes.forEach { strokeData ->
                if (strokeData.points.size >= 2) {
                    val path = Path().apply {
                        moveTo(strokeData.points.first().x, strokeData.points.first().y)
                        for (i in 1 until strokeData.points.size) {
                            lineTo(strokeData.points[i].x, strokeData.points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = strokeData.color,
                        style = Stroke(
                            width = strokeData.width,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            // Current stroke preview
            if (currentStroke.size >= 2) {
                val path = Path().apply {
                    moveTo(currentStroke.first().x, currentStroke.first().y)
                    for (i in 1 until currentStroke.size) {
                        lineTo(currentStroke[i].x, currentStroke[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = drawColor,
                    style = Stroke(
                        width = drawStrokeWidth,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Drawing mode overlay - capture pointer events
        if (isDrawingMode) {
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val position = event.changes.firstOrNull()?.position
                                val pressed = event.changes.firstOrNull()?.pressed ?: false

                                position?.let { pos ->
                                    if (pressed) {
                                        currentStroke = currentStroke + pos
                                    } else if (currentStroke.isNotEmpty()) {
                                        strokes.add(
                                            StrokeData(
                                                points = currentStroke,
                                                color = drawColor,
                                                width = drawStrokeWidth
                                            )
                                        )
                                        currentStroke = emptyList()
                                    }
                                }
                            }
                        }
                    }
            )
        }

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(top = 48.dp, bottom = 12.dp, start = 12.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    "Back",
                    tint = Color.White
                )
            }
            Text(
                text = tattooTitle.ifEmpty { "AR Preview" },
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            IconButton(onClick = { showControls = !showControls }) {
                Icon(
                    if (showControls) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    "Toggle controls",
                    tint = Color.White
                )
            }
        }

        // Bottom controls
        if (showControls) {
            Column(
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                // Color palette + tools if drawing mode
                AnimatedVisibility(visible = isDrawingMode) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = InkCard.copy(alpha = 0.85f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Color row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val colors = listOf(
                                    Color.Black, Color.White, AmberGold, CrimsonRed,
                                    Color(0xFF2196F3), Color(0xFF4CAF50), Color(0xFFFF9800),
                                    Color(0xFF9C27B0)
                                )
                                colors.forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                2.dp,
                                                if (drawColor == color) Color.White else Color.Transparent,
                                                CircleShape
                                            )
                                            .clickable { drawColor = color }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            // Stroke width
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Stroke", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                Slider(
                                    value = drawStrokeWidth,
                                    onValueChange = { drawStrokeWidth = it },
                                    valueRange = 1f..12f,
                                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                                    colors = SliderDefaults.colors(
                                        thumbColor = AmberGold,
                                        activeTrackColor = AmberGold
                                    )
                                )
                                TextButton(onClick = {
                                    if (strokes.isNotEmpty()) strokes.removeLast()
                                }) {
                                    Text("Undo", color = AmberGold)
                                }
                            }
                        }
                    }
                }

                // Main control bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = InkCard.copy(alpha = 0.85f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ARControlButton(
                            icon = Icons.Default.FlipToBack,
                            label = "Reset",
                            onClick = {
                                offsetX = 0f; offsetY = 0f; scale = 1f; rotation = 0f
                                strokes.clear()
                            }
                        )
                        ARControlButton(
                            icon = if (isDrawingMode) Icons.Default.PanTool else Icons.Default.Draw,
                            label = if (isDrawingMode) "Move" else "Draw",
                            isActive = isDrawingMode,
                            onClick = { isDrawingMode = !isDrawingMode; currentStroke = emptyList() }
                        )
                        ARControlButton(
                            icon = Icons.Default.Colorize,
                            label = "Tint",
                            onClick = {
                                val tints = listOf(Color.Black, Color(0xFF1A237E), Color(0xFF4A148C),
                                    Color(0xFFB71C1C), Color(0xFF1B5E20), Color.Transparent)
                                val currentIndex = tints.indexOfFirst { it == tintColor }
                                tintColor = tints[(currentIndex + 1) % tints.size]
                            }
                        )
                        ARControlButton(
                            icon = Icons.Default.Delete,
                            label = "Clear",
                            onClick = { strokes.clear() }
                        )
                    }
                }

                // Transparency slider row
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 20.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = InkCard.copy(alpha = 0.8f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Opacity,
                            null,
                            tint = AmberGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Opacity",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                        Slider(
                            value = transparency,
                            onValueChange = { transparency = it },
                            modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = AmberGold,
                                activeTrackColor = AmberGold
                            )
                        )
                        Text(
                            "${(transparency * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            modifier = Modifier.width(36.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ARControlButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isActive) AmberGold.copy(alpha = 0.2f) else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (isActive) AmberGold else Color.White,
            modifier = Modifier.size(22.dp)
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) AmberGold else TextSecondary
        )
    }
}

data class StrokeData(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)
