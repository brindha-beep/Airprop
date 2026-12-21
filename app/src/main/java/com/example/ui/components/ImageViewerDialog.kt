package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NavigateBefore
import androidx.compose.material.icons.automirrored.outlined.NavigateNext
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import kotlin.math.max
import kotlin.math.min

@Composable
fun ImageViewerDialog(
  images: List<String>,
  initialIndex: Int,
  title: String,
  onDismiss: () -> Unit,
) {
  if (images.isEmpty()) return

  var imageIndex by remember(images) { mutableIntStateOf(initialIndex.coerceIn(images.indices)) }
  LaunchedEffect(initialIndex, images) {
    imageIndex = initialIndex.coerceIn(images.indices)
  }
  val currentImage = images[imageIndex]
  var scale by remember(currentImage) { mutableFloatStateOf(1f) }
  var offsetX by remember(currentImage) { mutableFloatStateOf(0f) }
  var offsetY by remember(currentImage) { mutableFloatStateOf(0f) }
  var imageSize by remember(currentImage) { mutableStateOf(IntSize.Zero) }
  val transformState = rememberTransformableState { zoomChange, panChange, _ ->
    val nextScale = (scale * zoomChange).coerceIn(1f, 5f)
    scale = nextScale
    val maxOffsetX = imageSize.width * (nextScale - 1f) / 2f
    val maxOffsetY = imageSize.height * (nextScale - 1f) / 2f
    offsetX = (offsetX + panChange.x).coerceIn(-maxOffsetX, maxOffsetX)
    offsetY = (offsetY + panChange.y).coerceIn(-maxOffsetY, maxOffsetY)
    if (nextScale == 1f) {
      offsetX = 0f
      offsetY = 0f
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF071426)) {
      Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.weight(1f),
            maxLines = 1,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Outlined.Close, contentDescription = "Close image viewer", tint = Color.White)
          }
        }

        BoxWithConstraints(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          val availableHeight = max(0f, maxHeight.value - 88f).dp
          val frameWidth = min(maxWidth.value, availableHeight.value * 4f / 3f).dp
          Box(
            modifier = Modifier
              .width(frameWidth)
              .aspectRatio(4f / 3f)
              .background(Color.Black),
            contentAlignment = Alignment.Center,
          ) {
            AsyncImage(
              model = currentImage,
              contentDescription = title,
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                  scaleX = scale
                  scaleY = scale
                  translationX = offsetX
                  translationY = offsetY
                  clip = true
                }
                .pointerInput(currentImage, scale) {
                  detectTapGestures(
                    onDoubleTap = {
                      if (scale > 1f) {
                        scale = 1f
                        offsetX = 0f
                        offsetY = 0f
                      } else {
                        scale = 2f
                      }
                    },
                  )
                }
                .transformable(transformState)
                .onSizeChanged { imageSize = it },
            )
            if (images.size > 1) {
              IconButton(
                onClick = { imageIndex = (imageIndex - 1).coerceAtLeast(0) },
                enabled = imageIndex > 0,
                modifier = Modifier.align(Alignment.CenterStart).background(Color.Black.copy(alpha = 0.45f)),
              ) {
                Icon(Icons.AutoMirrored.Outlined.NavigateBefore, contentDescription = "Previous image", tint = Color.White)
              }
              IconButton(
                onClick = { imageIndex = (imageIndex + 1).coerceAtMost(images.lastIndex) },
                enabled = imageIndex < images.lastIndex,
                modifier = Modifier.align(Alignment.CenterEnd).background(Color.Black.copy(alpha = 0.45f)),
              ) {
                Icon(Icons.AutoMirrored.Outlined.NavigateNext, contentDescription = "Next image", tint = Color.White)
              }
            }
          }
          Text(
            text = "${imageIndex + 1} / ${images.size}",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
          )
        }
      }
    }
  }
}
