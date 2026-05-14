package it.uninsubria.melanomatnm.ui.components

import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

data class BlobState(
    val blob1X: Float,
    val blob1Y: Float,
    val blob2X: Float,
    val blob2Y: Float
)

@Composable
fun rememberBlobState(): BlobState {
    val infiniteTransition = rememberInfiniteTransition(label = "blobs")
    val b1X by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1X"
    )
    val b1Y by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 150f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1Y"
    )
    val b2X by infiniteTransition.animateFloat(
        initialValue = 200f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(tween(10000, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2X"
    )
    val b2Y by infiniteTransition.animateFloat(
        initialValue = 400f,
        targetValue = 200f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2Y"
    )
    return BlobState(b1X, b1Y, b2X, b2Y)
}
