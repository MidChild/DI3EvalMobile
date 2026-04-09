package org.diiage.evald3avril

import org.diiage.evald3avril.data.localModule
import org.diiage.evald3avril.data.remoteModule
import org.diiage.evald3avril.data.repositoriesModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) =
    startKoin {
        config?.invoke(this)
        modules(remoteModule, localModule, repositoriesModule)
    }
