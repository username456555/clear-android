package com.narezany.clear

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private const val PAGES = 5

fun sanitizeName(raw: String): String = raw
    .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '\'' }
    .replace(Regex(" {2,}"), " ")
    .take(18)

@Composable
fun Onboarding(initialName: String, onFinish: (String) -> Unit) {
    val click = LocalClick.current
    val pager = rememberPagerState(pageCount = { PAGES })
    var name by rememberSaveable { mutableStateOf(initialName) }
    val clean = name.trim()
    val scope = rememberCoroutineScope()
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp

    fun go(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 26.dp)
    ) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f),
            userScrollEnabled = false
        ) { page ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                when (page) {
                    0 -> Slide(
                        artHeight = screenHeight * 0.38f,
                        title = "Телефон дышит свободнее",
                        text = "Clear находит мусор, тяжёлые файлы и лишние приложения. Одна кнопка — и порядок."
                    ) {
                        DropIcon(modifier = Modifier.size(96.dp), color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }

                    1 -> Slide(
                        artHeight = screenHeight * 0.38f,
                        title = "Ничего лишнего",
                        text = "Своя история чисток, честные цифры хранилища. Без рекламы и подписок."
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(78.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    2 -> Slide(
                        artHeight = screenHeight * 0.38f,
                        title = "Быстро, как должно",
                        text = "Material 3, живые анимации, тёмная и светлая тема. Под цвет твоего телефона."
                    ) {
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(78.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    3 -> {
                        Column(
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(22.dp)
                        ) {
                            ArtBox(screenHeight * 0.18f) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(66.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Column {
                                Text(
                                    text = "Как тебя зовут?",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Чтобы Clear обращался к тебе по имени. Без этого дальше никак.",
                                    modifier = Modifier.padding(top = 10.dp),
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = sanitizeName(it) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp),
                                    singleLine = true,
                                    placeholder = { Text("Твоё имя") },
                                    shape = RoundedCornerShape(18.dp),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words
                                    )
                                )
                            }
                        }
                    }

                    else -> Slide(
                        artHeight = screenHeight * 0.20f,
                        title = if (clean.isEmpty()) "Удачи" else "Удачи, $clean",
                        text = "Пусть телефон дышит свободно, а мусор не успевает копиться. Всё остальное — на главном экране."
                    ) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            modifier = Modifier.size(70.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        Dots(current = pager.currentPage)

        Column(
            modifier = Modifier.padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClearButton(
                text = if (pager.currentPage == PAGES - 1) "На главную" else "Дальше",
                enabled = pager.currentPage != 3 || clean.length >= 2
            ) {
                when (pager.currentPage) {
                    PAGES - 1 -> onFinish(clean)
                    3 -> go(4)
                    else -> go(pager.currentPage + 1)
                }
            }
            if (pager.currentPage < 3) {
                TextButton(
                    onClick = {
                        click()
                        go(3)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Пропустить")
                }
            }
        }
    }
}

@Composable
private fun Slide(
    artHeight: Dp,
    title: String,
    text: String,
    art: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        ArtBox(artHeight, art)
        Column {
            Text(
                text = title,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = text,
                modifier = Modifier.padding(top = 10.dp),
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ArtBox(height: Dp, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(34.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0f to MaterialTheme.colorScheme.primaryContainer,
                        0.85f to MaterialTheme.colorScheme.surfaceContainer
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
private fun Dots(current: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(PAGES) { index ->
            val width by animateDpAsState(
                targetValue = if (index == current) 26.dp else 8.dp,
                label = "dot"
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (index == current) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline
                    )
                    .size(width = width, height = 8.dp)
            )
        }
    }
}
