package org.diiage.evald3avril.audio

import android.content.Context
import android.media.MediaPlayer
import org.diiage.evald3avril.R

/**
 * Implémentation Android de [AudioManager].
 *
 * Utilise [MediaPlayer] avec l'URI du son de notification système par défaut,
 * ce qui évite d'embarquer un asset audio dans l'application.
 * Le player est recréé à chaque appel pour permettre la reprise sans état résiduel.
 */
actual class AudioManager(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    actual fun playDetailSound() {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer.create(context, R.raw.compowder)
        mediaPlayer?.start()
    }

    actual fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
