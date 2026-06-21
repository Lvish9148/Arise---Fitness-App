package com.example.arise.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arise.R
import com.example.arise.ui.theme.*
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun QuoteLoadingScreen(onFinished: () -> Unit) {

    // Pick a random quote image
    val quoteImages = remember {
        listOf(
            R.drawable.pic1,
            R.drawable.pic2,
            R.drawable.pic3,
            R.drawable.pic4,
            R.drawable.pic5,
            R.drawable.pic6,
            R.drawable.pic7,
            R.drawable.pic8,
            R.drawable.pic9,
            R.drawable.pic10,
            R.drawable.pic12,
            R.drawable.pic13,
            R.drawable.pic14
        ).shuffled().first()
    }

    // Loading bar animation — goes from 0 to 1 over 10 seconds
    val loadingProgress = remember { Animatable(0f) }

    // Fade in
    val alpha = remember { Animatable(0f) }

    // Pulsing system text
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LaunchedEffect(Unit) {
        // Fade in screen
        alpha.animateTo(1f, animationSpec = tween(600))

        // Animate loading bar over 10 seconds
        loadingProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(10000, easing = LinearEasing)
        )

        // Done
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SystemBg)
    ) {
        // Quote image fills screen
        Image(
            painter = painterResource(id = quoteImages),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { this.alpha = alpha.value },
            contentScale = ContentScale.Crop
        )

        // Dark overlay so loading bar is visible at bottom
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            SystemBg.copy(alpha = 0f),
                            SystemBg.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        // Bottom content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "[ SYSTEM INITIALIZING ]",
                color = SystemCyan.copy(alpha = glowAlpha),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
                fontFamily = OrbitronFamily
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Loading bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SystemSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(loadingProgress.value)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(SystemPurple, SystemCyan)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "${(loadingProgress.value * 100).toInt()}%",
                color = SystemTextDim,
                fontSize = 12.sp,
                fontFamily = OrbitronFamily
            )
        }
    }
}