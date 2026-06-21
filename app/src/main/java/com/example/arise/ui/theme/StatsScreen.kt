package com.example.arise.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.arise.logic.PlayerProgress
import com.example.arise.model.Rank
import com.example.arise.model.Stats
import com.example.arise.ui.theme.*

@Composable
fun StatsScreen(
    stats: Stats,
    progress: PlayerProgress,
    rank: Rank,
    onAllocateSkillPoint: (Int) -> Unit
) {
    var allocationMode by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val rankColor = when (rank) {
        Rank.S -> SystemGold
        Rank.A -> Color(0xFFFF6B6B)
        Rank.B -> SystemPurple
        Rank.C -> SystemCyan
        Rank.D -> SystemGreen
        Rank.E -> SystemTextDim
    }

    if (showConfirmDialog) {
        Dialog(onDismissRequest = { showConfirmDialog = false }) {
            SystemCard(glowColor = SystemPurple) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "[ SYSTEM ]",
                        color = SystemCyan,
                        fontSize = 11.sp,
                        letterSpacing = 4.sp,
                        fontFamily = OrbitronFamily
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "ALLOCATE\nSKILL POINTS?",
                        color = SystemLavender,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = OrbitronFamily,
                        textAlign = TextAlign.Center,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tap an attribute to raise it by 1.\nCosts 1 skill point each.",
                        color = SystemTextDim,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { showConfirmDialog = false },
                            border = androidx.compose.foundation.BorderStroke(1.dp, SystemTextDim),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("CANCEL", color = SystemTextDim, fontFamily = OrbitronFamily, fontSize = 12.sp)
                        }
                        Button(
                            onClick = {
                                showConfirmDialog = false
                                allocationMode = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SystemPurple),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("YES", color = SystemLavender, fontFamily = OrbitronFamily, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "[ STATUS ]",
            color = SystemCyan,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 4.sp,
            fontFamily = OrbitronFamily
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Level + Rank card
        SystemCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = SystemCyan
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "${progress.level}",
                    color = SystemCyan,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = OrbitronFamily
                )
                Text(
                    "LEVEL",
                    color = SystemTextDim,
                    fontSize = 12.sp,
                    letterSpacing = 3.sp,
                    fontFamily = OrbitronFamily
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(rankColor.copy(alpha = 0.15f))
                        .border(1.dp, rankColor, RoundedCornerShape(6.dp))
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Text(
                        "RANK  ${rank.name}",
                        color = rankColor,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        fontFamily = OrbitronFamily
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("EXP", color = SystemTextDim, fontSize = 11.sp, letterSpacing = 2.sp, fontFamily = OrbitronFamily)
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = progress.currentXP.toFloat() / progress.xpToNextLevel.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = SystemCyan,
                    trackColor = SystemBg
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${progress.currentXP} / ${progress.xpToNextLevel} XP",
                    color = SystemTextDim,
                    fontSize = 12.sp
                )

                if (progress.streak > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "🔥 ${progress.streak} DAY STREAK",
                        color = SystemGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = OrbitronFamily
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Skill points monitor
        SystemCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = progress.skillPoints > 0) {
                    showConfirmDialog = true
                },
            glowColor = if (progress.skillPoints > 0) SystemPurple else SystemTextDim,
            cornerRadius = 12
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "SKILL POINTS",
                    color = if (progress.skillPoints > 0) SystemLavender else SystemTextDim,
                    fontSize = 13.sp,
                    fontFamily = OrbitronFamily,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (progress.skillPoints > 0) SystemPurple
                            else SystemTextDim.copy(alpha = 0.3f)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${progress.skillPoints}",
                        color = SystemLavender,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = OrbitronFamily
                    )
                }
                if (progress.skillPoints > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("▶", color = SystemPurple, fontSize = 12.sp)
                }
            }
        }

        if (allocationMode) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "TAP AN ATTRIBUTE TO RAISE IT",
                color = SystemCyan,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                fontFamily = OrbitronFamily
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "ATTRIBUTES",
            color = SystemTextDim,
            fontSize = 12.sp,
            letterSpacing = 3.sp,
            fontFamily = OrbitronFamily
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                GlowStatItem(
                    label = "STR",
                    value = stats.strength,
                    color = SystemGreen,
                    glowing = allocationMode,
                    onClick = {
                        if (allocationMode && progress.skillPoints > 0) {
                            onAllocateSkillPoint(0)
                            if (progress.skillPoints - 1 <= 0) allocationMode = false
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlowStatItem(
                    label = "AGI",
                    value = stats.agility,
                    color = SystemGreen,
                    glowing = allocationMode,
                    onClick = {
                        if (allocationMode && progress.skillPoints > 0) {
                            onAllocateSkillPoint(2)
                            if (progress.skillPoints - 1 <= 0) allocationMode = false
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlowStatItem(
                    label = "END",
                    value = stats.endurance,
                    color = SystemGreen,
                    glowing = allocationMode,
                    onClick = {
                        if (allocationMode && progress.skillPoints > 0) {
                            onAllocateSkillPoint(3)
                            if (progress.skillPoints - 1 <= 0) allocationMode = false
                        }
                    }
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                GlowStatItem(
                    label = "VIT",
                    value = stats.vitality,
                    color = SystemGreen,
                    glowing = allocationMode,
                    onClick = {
                        if (allocationMode && progress.skillPoints > 0) {
                            onAllocateSkillPoint(1)
                            if (progress.skillPoints - 1 <= 0) allocationMode = false
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                GlowStatItem(
                    label = "INT",
                    value = stats.intelligence,
                    color = SystemGreen,
                    glowing = allocationMode,
                    onClick = {
                        if (allocationMode && progress.skillPoints > 0) {
                            onAllocateSkillPoint(4)
                            if (progress.skillPoints - 1 <= 0) allocationMode = false
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Total power
        SystemCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = SystemPurple,
            cornerRadius = 12
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "TOTAL POWER",
                    color = SystemTextDim,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontFamily = OrbitronFamily
                )
                Text(
                    "${stats.total()}",
                    color = SystemPurple,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = OrbitronFamily
                )
            }
        }

        if (allocationMode) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { allocationMode = false },
                border = androidx.compose.foundation.BorderStroke(1.dp, SystemTextDim),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("DONE", color = SystemTextDim, fontFamily = OrbitronFamily, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun GlowStatItem(
    label: String,
    value: Int,
    color: Color,
    glowing: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "statGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    SystemCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = glowing) { onClick() },
        glowColor = if (glowing) SystemCyan.copy(alpha = glowAlpha) else color,
        cornerRadius = 10
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                color = if (glowing) SystemCyan else SystemTextDim,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                fontFamily = OrbitronFamily
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$value",
                    color = if (glowing) SystemCyan else color,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = OrbitronFamily
                )
                if (glowing) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+", color = SystemCyan.copy(alpha = glowAlpha), fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}