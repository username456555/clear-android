package com.narezany.clear

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HUES = listOf(152, 208, 262, 332, 20, 48)

@Composable
fun SettingsScreen(
    name: String,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    hue: Int,
    onHue: (Int) -> Unit,
    musicOn: Boolean,
    onMusicOn: (Boolean) -> Unit,
    clicksOn: Boolean,
    onClicksOn: (Boolean) -> Unit,
    musicVol: Float,
    onMusicVol: (Float) -> Unit,
    clicksVol: Float,
    onClicksVol: (Float) -> Unit,
    track: Int,
    onTrack: (Int) -> Unit,
    clickType: Int,
    onClickType: (Int) -> Unit,
    notifications: Boolean,
    onNotifications: (Boolean) -> Unit,
    autoClean: Boolean,
    onAutoClean: (Boolean) -> Unit,
    onPreviewClick: () -> Unit,
    onBack: () -> Unit
) {
    val click = LocalClick.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        ClearTopBar(title = "Настройки", onBack = onBack)

        Text(
            text = if (name.isEmpty()) "Настрой под себя" else "$name, это твой Clear",
            modifier = Modifier.padding(start = 4.dp, bottom = 14.dp),
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ClearCard {
            SwitchRow(title = "Тёмная тема", checked = dark, onCheckedChange = onDark)
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(14.dp))
            SectionLabel("Цвет приложения")
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HUES.forEach { value ->
                    val selected = value == hue
                    val base = Color.hsl(value.toFloat(), 0.58f, 0.55f)
                    val mixed = Color.hsl(((value + 60) % 360).toFloat(), 0.48f, 0.65f)
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(base, mixed)))
                            .then(
                                if (selected) {
                                    Modifier.border(
                                        width = 2.5.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable {
                                click()
                                onHue(value)
                            }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        ClearCard {
            SectionLabel("Звук и музыка")
            Spacer(Modifier.height(6.dp))
            SwitchRow(
                title = "Фоновая музыка",
                subtitle = "Тихий фон, включается на главной",
                checked = musicOn,
                onCheckedChange = onMusicOn
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            SwitchRow(
                title = "Звуки нажатий",
                subtitle = "Мягкий щелчок на кнопках",
                checked = clicksOn,
                onCheckedChange = onClicksOn
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(8.dp))
            Text("Громкость музыки", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = musicVol,
                onValueChange = onMusicVol,
                valueRange = 0f..1f
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TRACKS.forEachIndexed { index, item ->
                    FilterChip(
                        selected = index == track,
                        onClick = {
                            click()
                            onTrack(index)
                        },
                        label = { Text(item.name, fontSize = 13.sp) }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Громкость нажатий", fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = clicksVol,
                onValueChange = onClicksVol,
                valueRange = 0f..1f,
                onValueChangeFinished = onPreviewClick
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CLICKS.forEachIndexed { index, item ->
                    FilterChip(
                        selected = index == clickType,
                        onClick = {
                            click()
                            onClickType(index)
                        },
                        label = { Text(item.name, fontSize = 13.sp) }
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        ClearCard {
            SwitchRow(
                title = "Уведомления",
                subtitle = "Напоминать про чистку раз в неделю",
                checked = notifications,
                onCheckedChange = onNotifications
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            SwitchRow(
                title = "Автоочистка",
                subtitle = "Кеш старше 7 дней",
                checked = autoClean,
                onCheckedChange = onAutoClean
            )
        }

        Spacer(Modifier.height(14.dp))

        ClearCard {
            SectionLabel("История")
            Spacer(Modifier.height(8.dp))
            HistoryRow("Сегодня, 14:20", "1,8 ГБ · кеш и пустые папки")
            HistoryRow("Вчера, 09:05", "740 МБ · мусор")
        }

        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun HistoryRow(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        ClearPill("ok")
    }
}
