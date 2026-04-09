package org.diiage.evald3avril.data

import io.ktor.client.HttpClient
import org.diiage.evald3avril.data.local.LocationLocalCache
import org.diiage.evald3avril.data.remote.LocationApi
import org.diiage.evald3avril.data.remote.createHttpClient
import org.diiage.evald3avril.data.repositories.LocationRepositoryImpl
import org.diiage.evald3avril.domain.location.LocationRepository
import org.koin.dsl.module

private const val RM_API_URL = "https://rickandmortyapi.com/api/"

val remoteModule = module {
    single<HttpClient> {
        createHttpClient(RM_API_URL)
    }

    single {
        LocationApi(client = get())
    }
}

val localModule = module {
    single { LocationLocalCache() }
}

val repositoriesModule = module {
    single<LocationRepository> {
        LocationRepositoryImpl(api = get(), cache = get())
    }
}

