package org.diiage.evald3avril

import android.app.Application
import org.diiage.evald3avril.extensions.createAudioManager
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

class EvalD3AvrilApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@EvalD3AvrilApplication)
            modules(
                module {
                    // AudioManager instancié via l'extension Context pour garantir
                    // l'usage du Context applicatif dans ce singleton long-lived.
                    single { androidContext().createAudioManager() }
                }
            )
        }
    }
}
