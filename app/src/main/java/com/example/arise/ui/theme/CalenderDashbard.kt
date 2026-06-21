package com.example.arise.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import com.example.arise.logic.DateUtil
import com.example.arise.ui.theme.*
import java.util.*

@Composable
fun CalendarDashboard(monthlyXP: Map<String, Int>) {
    val year = DateUtil.currentYear()
    val month = DateUtil.currentMonth()
    val daysInMonth = DateUtil.daysInCurrentMonth()
    val today = DateUtil.today()

    // Get day of week for first day of month (0=Sun, 1=Mon...)
    val cal = Calendar.getInstance()
    cal.set(year, month - 1, 1)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun

    val maxXP = monthlyXP.values.maxOrNull()?.toFloat() ?: 1f

    val monthNames = listOf(
        "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
        "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SystemSurface)
            .border(
                1.dp,
                Brush.horizontalGradient(listOf(SystemPurple, SystemCyan, SystemPurple)),
                RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        // Header
        Text(
            "${monthNames[month - 1]} $year",
            color = SystemCyan,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = OrbitronFamily,
            letterSpacing = 2.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Day of week headers
        val dayLabels = listOf("S", "M", "T", "W", "T", "F", "S")
        Row(modifier = Modifier.fillMaxWidth()) {
            dayLabels.forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    color = SystemTextDim,
                    fontSize = 14.sp,
                    fontFamily = OrbitronFamily,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar grid
        val totalCells = firstDayOfWeek + daysInMonth
        val rows = (totalCells + 6) / 7

        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0..6) {
                    val cellIndex = row * 7 + col
                    val day = cellIndex - firstDayOfWeek + 1

                    if (day < 1 || day > daysInMonth) {
                        Box(modifier = Modifier.weight(1f).height(36.dp))
                    } else {
                        val dateStr = String.format(
                            "%04d-%02d-%02d", year, month, day
                        )
                        val xp = monthlyXP[dateStr] ?: 0
                        val isToday = dateStr == today
                        val hasXP = xp > 0
                        val xpRatio = if (maxXP > 0) xp / maxXP else 0f

                        val bgColor = when {
                            isToday && hasXP -> SystemPurple.copy(alpha = 0.8f)
                            isToday -> SystemCyan.copy(alpha = 0.2f)
                            hasXP -> SystemPurple.copy(alpha = 0.15f + 0.55f * xpRatio)
                            else -> Color.Transparent
                        }

                        val borderColor = when {
                            isToday -> SystemCyan
                            hasXP -> SystemPurple.copy(alpha = 0.5f)
                            else -> SystemTextDim.copy(alpha = 0.15f)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(2.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(bgColor)
                                .border(1.dp, borderColor, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "$day",
                                    color = if (isToday) SystemCyan
                                    else if (hasXP) SystemLavender
                                    else SystemTextDim.copy(alpha = 0.5f),
                                    fontSize = 14.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = OrbitronFamily
                                )
                                if (hasXP) {
                                    Text(
                                        "${xp}xp",
                                        color = SystemGreen.copy(alpha = 0.8f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bar graph — last 7 days
        Text(
            "WEEKLY XP",
            color = SystemTextDim,
            fontSize = 11.sp,
            fontFamily = OrbitronFamily,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Get last 7 days
        val last7Days = (6 downTo 0).map { daysAgo ->
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val dateKey = sdf.format(c.time)
            val dayLabel = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault()).format(c.time).uppercase().take(3)
            Pair(dayLabel, monthlyXP[dateKey] ?: 0)
        }

        val maxWeekXP = last7Days.maxOf { it.second }.toFloat().coerceAtLeast(1f)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            last7Days.forEach { (label, xp) ->
                val barHeight = if (xp > 0) ((xp / maxWeekXP) * 70).dp else 4.dp

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (xp > 0) {
                        Text(
                            "$xp",
                            color = SystemGreen,
                            fontSize = 7.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(SystemCyan, SystemPurple)
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        label,
                        color = SystemTextDim,
                        fontSize = 9.sp,
                        fontFamily = OrbitronFamily,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Monthly XP total
        val totalMonthXP = monthlyXP.values.sum()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "MONTH TOTAL",
                color = SystemTextDim,
                fontSize = 11.sp,
                fontFamily = OrbitronFamily,
                letterSpacing = 1.sp
            )
            Text(
                "$totalMonthXP XP",
                color = SystemCyan,
                fontSize = 11.sp,
                fontFamily = OrbitronFamily,
                fontWeight = FontWeight.Bold
            )
        }
    }
}