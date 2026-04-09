package org.diiage.evald3avril.audio

/**
 * Gestionnaire audio cross-platform.
 *
 * Ce contrat est implémenté nativement sur chaque plateforme via le mécanisme expect/actual :
 * - Android : [MediaPlayer] avec le son de notification système.
 * - Desktop : génération d'un bip via [javax.sound.sampled.AudioSystem].
 *
 * L'instance est injectée en tant que singleton Koin et utilisée dans
 * [LocationDetailScreen] à chaque ouverture d'un détail de location.
 */
expect class AudioManager {
    fun playDetailSound()
    fun release()
}
