package com.example.arise.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arise.model.Quest
import com.example.arise.logic.PlayerProgress
import com.example.arise.network.WeatherData
import com.example.arise.network.WeatherService
import com.example.arise.ui.theme.*

@Composable
fun QuestLogScreen(
    quests: List<Quest>,
    progress: PlayerProgress,
    onQuestToggle: (Quest) -> Unit,
    weatherData: WeatherData?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        SystemCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = SystemPurple
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Level ${progress.level}",
                    color = SystemLavender,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = OrbitronFamily
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = progress.currentXP.toFloat() / progress.xpToNextLevel.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SystemPurple,
                    trackColor = SystemBg
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${progress.currentXP} / ${progress.xpToNextLevel} XP",
                    color = SystemTextDim,
                    fontSize = 13.sp
                )
                if (progress.streak > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Streak: ${progress.streak} days",
                        color = SystemCyan,
                        fontSize = 13.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        weatherData?.let { weather ->
            SystemCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = SystemCyan,
                cornerRadius = 12
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (weatherData != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                WeatherService.getWeatherIcon(weatherData.weatherCode),
                                fontSize = 32.sp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "${weatherData.temperature}°C",
                                    color = SystemLavender,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = OrbitronFamily
                                )
                                Text(
                                    WeatherService.getWeatherDescription(weatherData.weatherCode),
                                    color = SystemTextDim,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🌡️", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "SCANNING...",
                                    color = SystemTextDim,
                                    fontSize = 14.sp,
                                    fontFamily = OrbitronFamily,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    "Fetching field conditions",
                                    color = SystemTextDim.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Text(
                        "FIELD\nCONDITIONS",
                        color = SystemTextDim,
                        fontSize = 10.sp,
                        fontFamily = OrbitronFamily,
                        letterSpacing = 1.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "DAILY QUESTS",
            color = SystemLavender,
            fontSize = 14.sp,
            fontFamily = OrbitronFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(quests) { quest ->
                QuestItem(quest = quest, onToggle = { onQuestToggle(quest) })
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun QuestItem(quest: Quest, onToggle: () -> Unit) {
    SystemCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = if (quest.isCompleted) SystemGreen else SystemCyan,
        cornerRadius = 12
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = quest.isCompleted,
                onCheckedChange = { if (!quest.isCompleted) onToggle() },
                modifier = Modifier.size(20.dp),
                enabled = !quest.isCompleted,
                colors = CheckboxDefaults.colors(
                    checkedColor = SystemPurple,
                    uncheckedColor = SystemTextDim,
                    checkmarkColor = SystemLavender,
                    disabledCheckedColor = SystemPurple.copy(alpha = 0.6f)
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    quest.title,
                    color = SystemLavender,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = OrbitronFamily
                )
                Text(
                    quest.description,
                    color = SystemTextDim,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "+${quest.xpReward} XP",
                color = SystemGreen,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}