package com.example.timehop

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TimehopAudio {
  private var toneGenerator: ToneGenerator? =
    try {
      ToneGenerator(AudioManager.STREAM_MUSIC, 65)
    } catch (_: Throwable) {
      null
    }

  private val scope = CoroutineScope(Dispatchers.Default)
  private var musicJob: Job? = null

  var sfxEnabled: Boolean = true
  var musicEnabled: Boolean = true

  fun playClick() = playTone(ToneGenerator.TONE_PROP_BEEP, 55)
  fun playJump() = playTone(ToneGenerator.TONE_PROP_ACK, 90)
  fun playCoin() = playTone(ToneGenerator.TONE_PROP_BEEP2, 110)
  fun playCrystal() = playTone(ToneGenerator.TONE_DTMF_9, 140)
  fun playCheckpoint() = playTone(ToneGenerator.TONE_PROP_PROMPT, 140)
  fun playHurt() = playTone(ToneGenerator.TONE_PROP_NACK, 150)
  fun playPuzzleWin() = playTone(ToneGenerator.TONE_SUP_CONFIRM, 240)
  fun playWin() = playTone(ToneGenerator.TONE_PROP_BEEP2, 320)

  private fun playTone(tone: Int, durationMs: Int) {
    if (!sfxEnabled) return
    try {
      toneGenerator?.startTone(tone, durationMs)
    } catch (_: Throwable) {
      // Ignore on muted/headless audio hardware
    }
  }

  fun startEraMusic(eraId: String) {
    stopMusic()
    if (!musicEnabled) return
    val notes =
      when (eraId) {
        "dino" -> listOf(262.0, 330.0, 392.0, 330.0, 294.0, 349.0, 440.0, 392.0)
        "egypt" -> listOf(294.0, 349.0, 415.0, 440.0, 415.0, 349.0, 330.0, 294.0)
        "medieval" -> listOf(262.0, 294.0, 392.0, 440.0, 392.0, 330.0, 294.0, 262.0)
        "future" -> listOf(330.0, 440.0, 494.0, 659.0, 587.0, 494.0, 440.0, 392.0)
        else -> listOf(247.0, 370.0, 440.0, 587.0, 494.0, 440.0, 370.0, 330.0)
      }

    musicJob =
      scope.launch {
        var step = 0
        while (isActive && musicEnabled) {
          playSoftNote(notes[step % notes.size], 220)
          step++
          delay(420)
        }
      }
  }

  fun stopMusic() {
    musicJob?.cancel()
    musicJob = null
  }

  private fun playSoftNote(freqHz: Double, durationMs: Int) {
    try {
      val sampleRate = 22050
      val numSamples = (sampleRate * durationMs) / 1000
      val buffer = ShortArray(numSamples)
      for (i in 0 until numSamples) {
        val env = 1.0 - (i.toDouble() / numSamples)
        val sample = sin(2.0 * PI * i * freqHz / sampleRate) * env * 0.10
        buffer[i] = (sample * Short.MAX_VALUE).toInt().toShort()
      }
      val track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setTransferMode(AudioTrack.MODE_STATIC)
          .setBufferSizeInBytes(buffer.size * 2)
          .build()
      track.write(buffer, 0, buffer.size)
      track.play()
      Thread.sleep(durationMs.toLong())
      track.stop()
      track.release()
    } catch (_: Throwable) {
      // Ignore audio failures safely
    }
  }

  fun release() {
    stopMusic()
    try {
      toneGenerator?.release()
    } catch (_: Throwable) {
    }
    toneGenerator = null
  }
}
