package com.narezany.clear

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class JunkItem(val id: Long, val title: String, val size: String)

val JunkSeed = listOf(
    JunkItem(1, "Кеш приложений", "1,2 ГБ"),
    JunkItem(2, "Пустые папки", "180 МБ"),
    JunkItem(3, "Остатки установок", "640 МБ"),
    JunkItem(4, "Логи", "90 МБ"),
    JunkItem(5, "Миниатюры", "310 МБ")
)

@Composable
fun JunkScreen(
    name: String,
    items: List<JunkItem>,
    hidden: Set<Long>,
    onRemove: (JunkItem) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        ClearTopBar(
            title = "Мусор",
            onBack = onBack,
            trailing = { ClearPill("2,4 ГБ") }
        )

        Text(
            text = if (name.isEmpty()) {
                "Смахни влево, чтобы убрать. Или нажми «Очистить всё»."
            } else {
                "$name, смахни влево, чтобы убрать. Или нажми «Очистить всё»."
            },
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(12.dp))

        items.forEach { item ->
            AnimatedVisibility(
                visible = item.id !in hidden,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(160)) + shrinkVertically(tween(260))
            ) {
                Column {
                    JunkRow(item = item, onRemove = onRemove)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        if (items.isEmpty()) {
            ClearCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Пусто", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (name.isEmpty()) "Всё вычищено" else "Всё вычищено, $name",
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        ClearButton(
            text = "Очистить всё",
            enabled = items.isNotEmpty(),
            onClick = onClearAll
        )
        Spacer(Modifier.height(26.dp))
    }
}

@Composable
private fun JunkRow(item: JunkItem, onRemove: (JunkItem) -> Unit) {
    val click = LocalClick.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                click()
                onRemove(item)
                true
            } else {
                false
            }
        }
    )
    val danger = MaterialTheme.colorScheme.errorContainer
    val onDanger = MaterialTheme.colorScheme.onErrorContainer

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(danger),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = null,
                    tint = onDanger,
                    modifier = Modifier.padding(end = 22.dp)
                )
            }
        },
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = true
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ) {
                    Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                        DropIcon(modifier = Modifier.size(20.dp), strokeWidth = 1.8.dp)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Text(
                        item.size,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    click()
                    onRemove(item)
                }) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Убрать",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
