package com.narezany.clear

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.File
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private const val SR = 44100

data class Track(val name: String, val cutoff: Double, val voices: List<Triple<Double, Double, Double>>)

data class Click(
    val name: String,
    val type: String,
    val freq: Double,
    val to: Double,
    val dur: Double,
    val cutoff: Double,
    val amp: Double
)

val TRACKS = listOf(
    Track(
        "Тёплый", 900.0,
        listOf(
            Triple(65.41, 0.10, 0.030),
            Triple(130.81, 0.10, 0.042),
            Triple(196.00, 0.07, 0.054),
            Triple(261.63, 0.05, 0.066)
        )
    ),
    Track(
        "Воздушный", 1500.0,
        listOf(
            Triple(220.00, 0.08, 0.030),
            Triple(261.63, 0.07, 0.041),
            Triple(329.63, 0.06, 0.052),
            Triple(493.88, 0.03, 0.063)
        )
    ),
    Track(
        "Ночной", 650.0,
        listOf(
            Triple(73.42, 0.11, 0.030),
            Triple(146.83, 0.08, 0.041),
            Triple(174.61, 0.06, 0.052),
            Triple(220.00, 0.04, 0.063)
        )
    )
)

val CLICKS = listOf(
    Click("Тук", "tri", 320.0, 0.78, 0.085, 1100.0, 0.06),
    Click("Капля", "sine", 880.0, 0.34, 0.13, 2600.0, 0.05),
    Click("Мягкий", "sine", 420.0, 0.62, 0.06, 900.0, 0.05)
)

class SoundEngine(private val context: Context, private val prefs: Prefs) {

    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val ids = IntArray(CLICKS.size) { -1 }

    @Volatile
    private var music: Music? = null

    init {
        CLICKS.forEachIndexed { index, click ->
            try {
                val file = File(context.cacheDir, "clear_click_$index.wav")
                if (!file.exists() || file.length() < 44L) {
                    file.writeBytes(clickWav(click))
                }
                ids[index] = pool.load(file.absolutePath, 1)
            } catch (_: Throwable) {
                // звук не критичен для работы приложения
            }
        }
    }

    fun click() {
        if (!prefs.clickOn) return
        playClick(prefs.clickType, prefs.clickVol)
    }

    fun previewClick(type: Int) {
        playClick(type, prefs.clickVol)
    }

    private fun playClick(type: Int, volume: Float) {
        val id = ids.getOrNull(type) ?: return
        if (id <= 0 || volume <= 0.01f) return
        pool.play(id, volume, volume, 1, 0, 1f)
    }

    @Synchronized
    fun startMusic(fadeSeconds: Double = 10.0) {
        if (music != null) return
        if (prefs.musicVol <= 0.01f) return
        val trackDef = TRACKS.getOrElse(prefs.track) { TRACKS[0] }
        val m = Music(trackDef, 0.5f * prefs.musicVol, fadeSeconds)
        music = m
        m.start()
    }

    @Synchronized
    fun stopMusic(fadeSeconds: Double = 0.6) {
        val m = music ?: return
        music = null
        m.stop(fadeSeconds)
    }

    @Synchronized
    fun setTrack(index: Int) {
        prefs.track = index
        if (!prefs.musicOn) return
        val old = music
        music = null
        if (old == null) {
            startMusic(1.2)
            return
        }
        old.stop(0.4)
        thread(isDaemon = true) {
            Thread.sleep(460)
            startMusic(1.4)
        }
    }

    fun setMusicVolume(volume: Float) {
        music?.setTarget(0.5f * volume)
    }

    @Synchronized
    fun release() {
        val m = music
        music = null
        m?.stop(0.2)
        try {
            pool.release()
        } catch (_: Throwable) {
        }
    }

    private inner class Music(
        private val trackDef: Track,
        private val initialTarget: Float,
        private val fadeSeconds: Double
    ) {
        @Volatile
        private var running = true

        @Volatile
        private var target = 0f

        private val out: AudioTrack
        private var env = 0.0
        private var fade = 0.0
        private var phase = 0.0
        private var lowpassed = 0.0

        init {
            val minBuffer = AudioTrack.getMinBufferSize(
                SR,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            out = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SR)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(max(minBuffer, 4096) * 2)
                .build()
        }

        fun start() {
            target = initialTarget
            try {
                out.play()
            } catch (_: Throwable) {
                running = false
            }
            thread(isDaemon = true, name = "clear-pad") { render() }
        }

        fun setTarget(value: Float) {
            target = value
        }

        fun stop(fadeOutSeconds: Double) {
            target = 0f
            thread(isDaemon = true) {
                Thread.sleep((fadeOutSeconds * 1000).toLong() + 320)
                running = false
            }
        }

        private fun render() {
            val buffer = ShortArray(1024)
            val smooth = 1.0 - exp(-1.0 / (0.25 * SR))
            val cutoffCoef = 1.0 - exp(-2.0 * PI * trackDef.cutoff / SR)
            val fadeStep = if (fadeSeconds <= 0.1) 1.0 else 1.0 / (fadeSeconds * SR)
            var localEnv = env
            var localFade = fade
            var localPhase = phase
            var localLp = lowpassed
            try {
                while (running) {
                    val goalVolume = target.toDouble()
                    for (i in buffer.indices) {
                        if (localFade < 1.0) {
                            localFade = min(1.0, localFade + fadeStep)
                        }
                        var sample = 0.0
                        for (voice in trackDef.voices) {
                            val freq = voice.first
                            val amp = voice.second
                            val lfo = voice.third
                            sample += amp * sin(
                                2.0 * PI * (freq * localPhase + 0.06 * sin(2.0 * PI * lfo * localPhase))
                            )
                        }
                        localLp += cutoffCoef * (sample - localLp)
                        localEnv += (goalVolume * localFade - localEnv) * smooth
                        val pcm = (localLp * localEnv * 32767.0).toInt().coerceIn(-32768, 32767)
                        buffer[i] = pcm.toShort()
                        localPhase += 1.0 / SR
                    }
                    out.write(buffer, 0, buffer.size)
                }
            } catch (_: Throwable) {
                // поток мог быть остановлен
            } finally {
                try {
                    out.stop()
                } catch (_: Throwable) {
                }
                try {
                    out.release()
                } catch (_: Throwable) {
                }
            }
        }
    }
}

private fun clickWav(click: Click): ByteArray {
    val count = max(64, (click.dur * SR).toInt())
    val pcm = ByteArray(count * 2)
    var phase = 0.0
    val startFreq = click.freq * (0.97 + Math.random() * 0.06)
    val lpCoef = 1.0 - exp(-2.0 * PI * click.cutoff / SR)
    var lp = 0.0
    for (i in 0 until count) {
        val k = i.toDouble() / count
        val freq = startFreq * Math.pow(click.to, k)
        phase += 2.0 * PI * freq / SR
        val wave = if (click.type == "tri") (2.0 / PI) * Math.asin(sin(phase)) else sin(phase)
        val attack = min(1.0, i / (0.008 * SR))
        val envelope = attack * exp(-5.0 * k)
        lp += lpCoef * (wave - lp)
        val value = (lp * envelope * click.amp * 32767.0).toInt().coerceIn(-32768, 32767)
        pcm[i * 2] = (value and 0xFF).toByte()
        pcm[i * 2 + 1] = ((value shr 8) and 0xFF).toByte()
    }

    val out = ByteArray(44 + pcm.size)
    fun putAscii(offset: Int, text: String) {
        for (i in text.indices) out[offset + i] = text[i].code.toByte()
    }

    fun putInt(offset: Int, value: Int) {
        out[offset] = (value and 0xFF).toByte()
        out[offset + 1] = ((value shr 8) and 0xFF).toByte()
        out[offset + 2] = ((value shr 16) and 0xFF).toByte()
        out[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    fun putShort(offset: Int, value: Int) {
        out[offset] = (value and 0xFF).toByte()
        out[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }

    putAscii(0, "RIFF")
    putInt(4, 36 + pcm.size)
    putAscii(8, "WAVE")
    putAscii(12, "fmt ")
    putInt(16, 16)
    putShort(20, 1)
    putShort(22, 1)
    putInt(24, SR)
    putInt(28, SR * 2)
    putShort(32, 2)
    putShort(34, 16)
    putAscii(36, "data")
    putInt(40, pcm.size)
    pcm.copyInto(out, 44)
    return out
}
