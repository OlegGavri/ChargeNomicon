package com.ogro.chargenomicon.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LedIndicator(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 25.dp, // Default size for a small indicator
    activeColor: Color = Color.Green,
    inactiveColor: Color = Color.Red
) {
    // 1. Determine the color based on the state
    val color = if (isActive) activeColor else inactiveColor

    // 2. Use Box to create a simple container
    Box(
        modifier = modifier
            // 3. Set the desired size
            .size(size)
            // 4. Apply the background color and shape
            .background(
                //color = color,
                shape = CircleShape,
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(1f), color.copy(0.6f))
                )
            )
    )
    // The Box is self-contained and displays the circular color.
}

@Preview(showBackground = true)
@Composable
fun LedIndicatorPreview() {
    LedIndicator(true)
}