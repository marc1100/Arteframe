package com.example.picapp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    settingsManager: SettingsManager,
    onStartSlideshow: () -> Unit
) {
    var clevelandEnabled by remember { mutableStateOf(settingsManager.clevelandEnabled) }
    var metEnabled by remember { mutableStateOf(settingsManager.metEnabled) }
    var intervalSeconds by remember { mutableIntStateOf(settingsManager.intervalSeconds) }
    var showCaptions by remember { mutableStateOf(settingsManager.showCaptions) }

    val intervals = listOf(
        10 to "10 сек",
        15 to "15 сек",
        30 to "30 сек",
        60 to "1 хв"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(horizontal = 48.dp, vertical = 32.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Arteframe — Налаштування",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Картини відомих художників для вашого телевізора",
            color = Color(0xFFAAAAAA),
            fontSize = 18.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // Секція: Музеї
        Text(
            text = "Джерела картин",
            color = Color(0xFFE0E0E0),
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        SettingSwitchRow(
            title = "Cleveland Museum of Art",
            subtitle = "Вільна колекція Музею мистецтв Клівленда",
            checked = clevelandEnabled,
            onCheckedChange = { checked ->
                if (!checked && !metEnabled) return@SettingSwitchRow
                clevelandEnabled = checked
                settingsManager.clevelandEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        SettingSwitchRow(
            title = "The Metropolitan Museum of Art (The Met)",
            subtitle = "Вільна колекція музею Метрополітен, Нью-Йорк",
            checked = metEnabled,
            onCheckedChange = { checked ->
                if (!checked && !clevelandEnabled) return@SettingSwitchRow
                metEnabled = checked
                settingsManager.metEnabled = checked
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Секція: Інтервал показу
        Text(
            text = "Інтервал зміни картин",
            color = Color(0xFFE0E0E0),
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            intervals.forEach { (sec, label) ->
                val isSelected = intervalSeconds == sec
                var isFocused by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF388E3C) else Color(0xFF2A2A2A)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .onFocusChanged { isFocused = it.isFocused }
                        .border(
                            width = if (isFocused) 3.dp else 0.dp,
                            color = if (isFocused) Color.White else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            intervalSeconds = sec
                            settingsManager.intervalSeconds = sec
                        }
                ) {
                    Text(
                        text = label,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Секція: Відображення підпису
        Text(
            text = "Інформація про картину",
            color = Color(0xFFE0E0E0),
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        SettingSwitchRow(
            title = "Показувати підпис",
            subtitle = "Автор, рік створення, назва та музей у нижній частині екрана",
            checked = showCaptions,
            onCheckedChange = { checked ->
                showCaptions = checked
                settingsManager.showCaptions = checked
            }
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Кнопка: Попередній перегляд
        var buttonFocused by remember { mutableStateOf(false) }
        Button(
            onClick = onStartSlideshow,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E88E5)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .onFocusChanged { buttonFocused = it.isFocused }
                .border(
                    width = if (buttonFocused) 3.dp else 0.dp,
                    color = if (buttonFocused) Color.White else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                )
                .height(56.dp)
        ) {
            Text(
                text = "▶  Попередній перегляд",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A2A)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { isFocused = it.isFocused }
            .border(
                width = if (isFocused) 3.dp else 0.dp,
                color = if (isFocused) Color.White else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    color = Color(0xFF999999),
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF388E3C),
                    uncheckedThumbColor = Color(0xFFAAAAAA),
                    uncheckedTrackColor = Color(0xFF555555)
                )
            )
        }
    }
}
