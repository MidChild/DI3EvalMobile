package org.diiage.evald3avril.extensions

import android.content.Context
import org.diiage.evald3avril.audio.AudioManager

/**
 * Crée un [AudioManager] lié à ce [Context].
 *
 * Cette extension garantit que l'[AudioManager] est toujours instancié avec
 * le Context applicatif, évitant les fuites mémoire liées à un Context d'Activity
 * capturé dans un singleton long-lived injecté par Koin.
 */
fun Context.createAudioManager(): AudioManager = AudioManager(this)
