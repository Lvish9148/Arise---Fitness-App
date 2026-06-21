package com.example.arise.ui.theme

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.arise.model.Rank
import com.example.arise.ui.theme.*

@Composable
fun LevelUpPopup(
    level: Int,
    rank: Rank?,
    onDismiss: () -> Unit
) {
    val isRankUp = rank != null

    val rankColor = when (rank) {
        Rank.S -> SystemGold
        Rank.A -> androidx.compose.ui.graphics.Color(0xFFFF6B6B)
        Rank.B -> SystemPurple
        Rank.C -> SystemCyan
        Rank.D -> SystemGreen
        Rank.E -> SystemTextDim
        null -> SystemCyan
    }

    // Auto dismiss after 3 seconds
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(3000)
        onDismiss()
    }

    // Scale animation
    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    // Pulsing glow animation
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .scale(scale.value)
                .clip(RoundedCornerShape(16.dp))
                .background(SystemSurface)
                .border(
                    width = 2.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            rankColor.copy(alpha = glowAlpha),
                            SystemCyan.copy(alpha = glowAlpha),
                            rankColor.copy(alpha = glowAlpha)
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // Top label
                Text(
                    "[ SYSTEM ]",
                    color = SystemCyan.copy(alpha = glowAlpha),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isRankUp) {
                    Text(
                        "RANK UP!",
                        color = rankColor,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(rankColor.copy(alpha = 0.15f))
                            .border(1.dp, rankColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 24.dp, vertical = 8.dp)
                    ) {
                        Text(
                            "RANK  ${rank!!.name}",
                            color = rankColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 3.sp
                        )
                    }
                } else {
                    Text(
                        "LEVEL UP!",
                        color = SystemCyan,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "LEVEL  $level",
                        color = SystemLavender,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    if (isRankUp) "You have grown stronger, Hunter."
                    else "Your power increases.",
                    color = SystemTextDim,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Tap to dismiss
                Text(
                    "[ TAP TO CLOSE ]",
                    color = SystemTextDim.copy(alpha = glowAlpha),
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}


//for penalty pop UP
@Composable
fun PenaltyPopup(onDismiss: () -> Unit) {

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(3500)
        onDismiss()
    }

    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "penaltyGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val penaltyRed = androidx.compose.ui.graphics.Color(0xFFFF5C5C)

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .scale(scale.value)
                .clip(RoundedCornerShape(16.dp))
                .background(SystemSurface)
                .border(
                    width = 2.dp,
                    color = penaltyRed.copy(alpha = glowAlpha),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "[ SYSTEM WARNING ]",
                    color = penaltyRed.copy(alpha = glowAlpha),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "PENALTY",
                    color = penaltyRed,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Daily quests were not completed.\nAll attributes -1.",
                    color = SystemLavender,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    "[ TAP TO CLOSE ]",
                    color = SystemTextDim.copy(alpha = glowAlpha),
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}