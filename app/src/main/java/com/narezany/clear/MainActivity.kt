package com.narezany.clear

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

enum class Screen { Home, Junk, Storage, Memory, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ClearApp() }
    }
}

@Composable
fun ClearApp() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    val sound = remember { SoundEngine(context, prefs) }
    val scope = rememberCoroutineScope()

    var dark by remember { mutableStateOf(prefs.dark) }
    var hue by remember { mutableStateOf(prefs.hue) }
    var name by remember { mutableStateOf(prefs.name) }
    var started by remember { mutableStateOf(prefs.onboarded) }
    var screen by remember { mutableStateOf(Screen.Home) }

    val scheme = clearScheme(hue, dark)

    DisposableEffect(Unit) {
        onDispose { sound.release() }
    }

    LaunchedEffect(started) {
        if (started && prefs.musicOn) {
            delay(450)
            sound.startMusic(10.0)
        }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, started) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> sound.stopMusic(0.8)
                Lifecycle.Event.ON_START -> {
                    if (started && prefs.musicOn) sound.startMusic(2.0)
                }

                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    ClearTheme(hue = hue, dark = dark) {
        StatusBars(dark = dark, surface = scheme.surface)
        androidx.compose.runtime.CompositionLocalProvider(
            LocalClick provides { sound.click() }
        ) {
            if (!started) {
                Onboarding(initialName = prefs.name) { finalName ->
                    name = finalName
                    prefs.name = finalName
                    prefs.onboarded = true
                    started = true
                    screen = Screen.Home
                }
            } else {
                MainScaffold(
                    prefs = prefs,
                    sound = sound,
                    name = name,
                    screen = screen,
                    onScreen = { screen = it },
                    dark = dark,
                    onDark = {
                        dark = it
                        prefs.dark = it
                    },
                    hue = hue,
                    onHue = {
                        hue = it
                        prefs.hue = it
                    },
                    scope = scope
                )
            }
        }
    }
}

@Composable
private fun MainScaffold(
    prefs: Prefs,
    sound: SoundEngine,
    name: String,
    screen: Screen,
    onScreen: (Screen) -> Unit,
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    hue: Int,
    onHue: (Int) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope
) {
    val click = LocalClick.current

    var musicOn by remember { mutableStateOf(prefs.musicOn) }
    var clicksOn by remember { mutableStateOf(prefs.clickOn) }
    var musicVol by remember { mutableFloatStateOf(prefs.musicVol) }
    var clicksVol by remember { mutableFloatStateOf(prefs.clickVol) }
    var track by remember { mutableIntStateOf(prefs.track) }
    var clickType by remember { mutableIntStateOf(prefs.clickType) }
    var notifications by remember { mutableStateOf(prefs.notifications) }
    var autoClean by remember { mutableStateOf(prefs.autoClean) }

    val junk = remember { mutableStateListOf<JunkItem>().apply { addAll(JunkSeed) } }
    var hidden by remember { mutableStateOf(setOf<Long>()) }

    fun removeItem(item: JunkItem) {
        if (item.id in hidden) return
        hidden = hidden + item.id
        scope.launch {
            delay(300)
            junk.remove(item)
            hidden = hidden - item.id
        }
    }

    BackHandler(enabled = screen != Screen.Home) {
        onScreen(Screen.Home)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            if (screen != Screen.Settings) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    NavigationBarItem(
                        selected = screen == Screen.Home,
                        onClick = {
                            click()
                            onScreen(Screen.Home)
                        },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("Главная") }
                    )
                    NavigationBarItem(
                        selected = screen == Screen.Junk,
                        onClick = {
                            click()
                            onScreen(Screen.Junk)
                        },
                        icon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                        label = { Text("Мусор") }
                    )
                    NavigationBarItem(
                        selected = screen == Screen.Storage,
                        onClick = {
                            click()
                            onScreen(Screen.Storage)
                        },
                        icon = { Icon(Icons.Filled.List, contentDescription = null) },
                        label = { Text("Диск") }
                    )
                    NavigationBarItem(
                        selected = screen == Screen.Memory,
                        onClick = {
                            click()
                            onScreen(Screen.Memory)
                        },
                        icon = { Icon(Icons.Filled.Star, contentDescription = null) },
                        label = { Text("Память") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                },
                label = "screen"
            ) { current ->
                when (current) {
                    Screen.Home -> HomeScreen(
                        name = name,
                        junkLabel = junkSummary(junk),
                        onSettings = { onScreen(Screen.Settings) },
                        onJunk = { onScreen(Screen.Junk) },
                        onStorage = { onScreen(Screen.Storage) }
                    )

                    Screen.Junk -> JunkScreen(
                        name = name,
                        items = junk,
                        hidden = hidden,
                        onRemove = { removeItem(it) },
                        onClearAll = {
                            junk.toList().forEachIndexed { index, item ->
                                scope.launch {
                                    delay(index * 70L)
                                    removeItem(item)
                                }
                            }
                        },
                        onBack = { onScreen(Screen.Home) }
                    )

                    Screen.Storage -> StorageScreen(onBack = { onScreen(Screen.Home) })

                    Screen.Memory -> MemoryScreen(onBack = { onScreen(Screen.Home) })

                    Screen.Settings -> SettingsScreen(
                        name = name,
                        dark = dark,
                        onDark = onDark,
                        hue = hue,
                        onHue = onHue,
                        musicOn = musicOn,
                        onMusicOn = { value ->
                            musicOn = value
                            prefs.musicOn = value
                            if (value) sound.startMusic(1.2) else sound.stopMusic(0.6)
                        },
                        clicksOn = clicksOn,
                        onClicksOn = {
                            clicksOn = it
                            prefs.clickOn = it
                        },
                        musicVol = musicVol,
                        onMusicVol = {
                            musicVol = it
                            prefs.musicVol = it
                            sound.setMusicVolume(it)
                        },
                        clicksVol = clicksVol,
                        onClicksVol = {
                            clicksVol = it
                            prefs.clickVol = it
                        },
                        track = track,
                        onTrack = {
                            track = it
                            prefs.track = it
                            sound.setTrack(it)
                        },
                        clickType = clickType,
                        onClickType = {
                            clickType = it
                            prefs.clickType = it
                            sound.previewClick(it)
                        },
                        notifications = notifications,
                        onNotifications = {
                            notifications = it
                            prefs.notifications = it
                        },
                        autoClean = autoClean,
                        onAutoClean = {
                            autoClean = it
                            prefs.autoClean = it
                        },
                        onPreviewClick = { sound.previewClick(clickType) },
                        onBack = { onScreen(Screen.Home) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBars(dark: Boolean, surface: Color) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        window.statusBarColor = surface.toArgb()
        window.navigationBarColor = surface.toArgb()
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !dark
        controller.isAppearanceLightNavigationBars = !dark
    }
}

private fun junkSummary(items: List<JunkItem>): String {
    var megabytes = 0.0
    for (item in items) {
        val raw = item.size.replace(',', '.')
        val number = raw.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
        megabytes += if (item.size.contains("ГБ")) number * 1024 else number
    }
    return when {
        megabytes <= 0.0 -> "0 Б"
        megabytes < 1024 -> "${megabytes.roundToInt()} МБ"
        else -> String.format(Locale.US, "%.1f", megabytes / 1024).replace('.', ',') + " ГБ"
    }
}
