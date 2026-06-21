package com.example.arise.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.arise.ui.theme.*

@Composable
fun SystemCard(
    modifier: Modifier = Modifier,
    glowColor: Color = SystemPurple,
    cornerRadius: Int = 16,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(cornerRadius.dp),
                ambientColor = glowColor.copy(alpha = 0.5f),
                spotColor = glowColor.copy(alpha = 0.6f)
            )
            .clip(RoundedCornerShape(cornerRadius.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SystemSurface,
                        SystemSurface.copy(alpha = 0.85f)
                    )
                )
            )
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    radius = 400f
                )
            )
    ) {
        content()
    }
}