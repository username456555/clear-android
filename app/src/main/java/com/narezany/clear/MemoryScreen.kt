package com.narezany.clear

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class MemApp(val id: Long, val name: String, val size: String)

private val memSeed = listOf(
    MemApp(1, "Instagram", "210 МБ"),
    MemApp(2, "Telegram", "180 МБ"),
    MemApp(3, "Chrome", "260 МБ"),
    MemApp(4, "Spotify", "120 МБ")
)

@Composable
fun MemoryScreen(onBack: () -> Unit) {
    val click = LocalClick.current
    val apps = remember { mutableStateListOf<MemApp>().apply { addAll(memSeed) } }
    var hidden by remember { mutableStateOf(setOf<Long>()) }
    val scope = rememberCoroutineScope()

    fun remove(app: MemApp) {
        if (app.id in hidden) return
        hidden = hidden + app.id
        scope.launch {
            delay(280)
            apps.remove(app)
            hidden = hidden - app.id
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        ClearTopBar(title = "Память", onBack = onBack)
        Spacer(Modifier.height(4.dp))

        ClearCard(padding = 22.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("4,8", fontSize = 38.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "ГБ свободно из 8",
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ClearPill("61% занято")
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Box(
                    Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary)
                )
                Box(
                    Modifier
                        .weight(0.23f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.tertiary)
                )
                Box(
                    Modifier
                        .weight(0.39f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                )
            }

            Text(
                text = "Clear · 340 МБ · Система · 1,1 ГБ · Другое · 0,4 ГБ",
                modifier = Modifier.padding(top = 12.dp),
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(14.dp))

        ClearCard {
            SectionLabel("Приложения в фоне")
            Spacer(Modifier.height(8.dp))
            apps.forEach { app ->
                AnimatedVisibility(
                    visible = app.id !in hidden,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(160)) + shrinkVertically(tween(240))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(
                                "в фоне · ${app.size}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = {
                                click()
                                remove(app)
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ) {
                            Text(
                                "стоп",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        ClearButton(
            text = "Освободить 340 МБ",
            enabled = apps.isNotEmpty(),
            onClick = {
                apps.toList().forEachIndexed { index, app ->
                    scope.launch {
                        delay(index * 90L)
                        remove(app)
                    }
                }
            }
        )
        Spacer(Modifier.height(26.dp))
    }
}
