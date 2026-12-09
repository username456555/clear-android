package com.narezany.clear

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun HomeScreen(
    name: String,
    junkLabel: String,
    onSettings: () -> Unit,
    onJunk: () -> Unit,
    onStorage: () -> Unit
) {
    var scanning by remember { mutableStateOf(false) }
    val click = LocalClick.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        DropIcon(modifier = Modifier.size(22.dp), strokeWidth = 1.8.dp)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text("Clear", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (name.isEmpty()) "телефон в порядке" else "привет, $name",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = {
                    click()
                    onSettings()
                }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Настройки")
                }
            }

            Spacer(Modifier.height(14.dp))

            ClearCard(padding = 20.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Gauge(Modifier.size(250.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Stat(target = 2.4f, decimals = true, suffix = " ГБ", label = "мусор")
                        Stat(target = 61f, decimals = false, suffix = "%", label = "память")
                        Stat(target = 38f, decimals = false, suffix = "°", label = "батарея")
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            ClearButton(text = "Оптимизировать", onClick = { scanning = true })

            Spacer(Modifier.height(14.dp))

            NavCard(
                icon = Icons.Filled.Delete,
                title = "Мусор",
                subtitle = "кеш, пустые папки, остатки",
                value = junkLabel,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                background = MaterialTheme.colorScheme.primaryContainer,
                onClick = onJunk
            )

            Spacer(Modifier.height(12.dp))

            NavCard(
                icon = Icons.Filled.List,
                title = "Хранилище",
                subtitle = "81 ГБ свободно из 128",
                value = "63%",
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                background = MaterialTheme.colorScheme.tertiaryContainer,
                onClick = onStorage
            )

            Spacer(Modifier.height(24.dp))
        }

        if (scanning) {
            ScannerOverlay {
                scanning = false
                onJunk()
            }
        }
    }
}

@Composable
private fun Gauge(modifier: Modifier = Modifier) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val progress by animateFloatAsState(
        targetValue = if (started) 0.68f else 0f,
        animationSpec = tween(1300, easing = FastOutSlowInEasing),
        label = "gauge"
    )
    val percent by animateIntAsState(
        targetValue = if (started) 68 else 0,
        animationSpec = tween(1300, easing = FastOutSlowInEasing),
        label = "gaugePercent"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 18.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.linearGradient(listOf(primary, tertiary)),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                fontSize = 46.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-1).sp
            )
            Text(
                text = "чистота системы",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Stat(target: Float, decimals: Boolean, suffix: String, label: String) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val value by animateFloatAsState(
        targetValue = if (started) target else 0f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "stat"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (decimals) {
                String.format(Locale.US, "%.1f", value).replace('.', ',') + suffix
            } else {
                "${value.roundToInt()}$suffix"
            },
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    value: String,
    tint: androidx.compose.ui.graphics.Color,
    background: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    ClearCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(background),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(
                    subtitle,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun ScannerOverlay(onDone: () -> Unit) {
    var percent by remember { mutableIntStateOf(0) }
    val sweep by animateFloatAsState(
        targetValue = percent / 100f,
        animationSpec = tween(200),
        label = "scan"
    )
    val interaction = remember { MutableInteractionSource() }
    val scrim = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
    val primary = MaterialTheme.colorScheme.primary

    LaunchedEffect(Unit) {
        var value = 0
        while (value < 100) {
            delay(120)
            value = (value + 7 + Random.nextInt(8)).coerceAtMost(100)
            percent = value
        }
        delay(420)
        onDone()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scrim)
            .clickable(
                interactionSource = interaction,
                indication = null
            ) { },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(210.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 10.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = primary.copy(alpha = 0.18f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(stroke)
                )
                drawArc(
                    color = primary,
                    startAngle = -90f,
                    sweepAngle = 360f * sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$percent%", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(
                    "сканирую",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
