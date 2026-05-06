package com.zdev.docreader.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs

@Composable
fun ZoomablePdfPage(
    bitmap: ImageBitmap,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val imageWidth = bitmap.width
    val imageHeight = bitmap.height

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                    if (newScale != scale) {
                        // Zoom toward centroid
                        val dx = centroid.x - containerSize.width / 2f
                        val dy = centroid.y - containerSize.height / 2f
                        offsetX = (offsetX - dx) * (newScale / scale) + dx
                        offsetY = (offsetY - dy) * (newScale / scale) + dy
                        scale = newScale
                    }
                    offsetX += pan.x
                    offsetY += pan.y

                    // Constrain pan so image stays within reasonable bounds
                    val scaledW = imageWidth * scale
                    val scaledH = imageHeight * scale
                    val maxX = ((scaledW - containerSize.width) / 2f).coerceAtLeast(0f)
                    val maxY = ((scaledH - containerSize.height) / 2f).coerceAtLeast(0f)
                    offsetX = offsetX.coerceIn(-maxX, maxX)
                    offsetY = offsetY.coerceIn(-maxY, maxY)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = "PDF Page",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                },
            contentScale = ContentScale.Fit
        )
    }
}