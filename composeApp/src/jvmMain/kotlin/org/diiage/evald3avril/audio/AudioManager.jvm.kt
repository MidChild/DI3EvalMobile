package org.diiage.evald3avril.audio

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.DataLine
import javax.sound.sampled.SourceDataLine
import org.diiage.evald3avril.common.tryOrNull
import kotlin.math.sin

/**
 * Implémentation Desktop (JVM) de [AudioManager].
 *
 * Utilise [javax.sound.sampled.AudioSystem] (stdlib JVM, aucune dépendance externe)
 * pour générer un bip sinusoïdal de 440 Hz pendant 200 ms.
 * La ligne audio est ouverte, utilisée, puis immédiatement fermée après chaque lecture.
 */
actual class AudioManager {

    actual fun playDetailSound() {
        tryOrNull {
            val format = AudioFormat(44100f, 16, 1, true, false)
            val info = DataLine.Info(SourceDataLine::class.java, format)
            val line = AudioSystem.getLine(info) as SourceDataLine
            line.open(format)
            line.start()

            val buffer = generateSineWave(durationMs = 200, frequencyHz = 440.0, format)
            line.write(buffer, 0, buffer.size)
            line.drain()
            line.close()
        }
    }

    actual fun release() {
        // Aucune ressource persistante à libérer : la ligne audio est fermée après chaque lecture.
    }

    /**
     * Génère un tampon PCM représentant une onde sinusoïdale.
     *
     * @param durationMs Durée du son en millisecondes.
     * @param frequencyHz Fréquence de la tonalité en Hz.
     * @param format Format audio cible pour calculer le nombre d'échantillons.
     */
    private fun generateSineWave(durationMs: Int, frequencyHz: Double, format: AudioFormat): ByteArray {
        val sampleRate = format.sampleRate.toInt()
        val totalSamples = sampleRate * durationMs / 1000
        val buffer = ByteArray(totalSamples * 2)

        for (i in 0 until totalSamples) {
            val angle = 2.0 * Math.PI * i * frequencyHz / sampleRate
            val sample = (sin(angle) * Short.MAX_VALUE).toInt().toShort()
            buffer[i * 2] = (sample.toInt() and 0xFF).toByte()
            buffer[i * 2 + 1] = (sample.toInt() shr 8 and 0xFF).toByte()
        }

        return buffer
    }
}
