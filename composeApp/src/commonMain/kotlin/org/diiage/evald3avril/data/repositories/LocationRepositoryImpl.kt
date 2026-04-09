package org.diiage.evald3avril.data.repositories

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.diiage.evald3avril.data.local.LocationLocalCache
import org.diiage.evald3avril.data.remote.LocationApi
import org.diiage.evald3avril.data.remote.responses.toDomain
import org.diiage.evald3avril.domain.location.LocationRepository
import org.diiage.evald3avril.domain.location.models.RMLocation

internal class LocationRepositoryImpl(
    private val api: LocationApi,
    private val cache: LocationLocalCache,
) : LocationRepository {

    private val locationsState = MutableStateFlow<List<RMLocation>>(emptyList())
    private var nextPageToLoad: Int? = null
    private var initialized = false

    override suspend fun getLocations(): Flow<List<RMLocation>> {
        if (!initialized) {
            fetchPage(page = null, append = false)
            initialized = true
        }
        return locationsState.asStateFlow()
    }

    override suspend fun loadMore() {
        if (!initialized) {
            fetchPage(page = null, append = false)
            initialized = true
            return
        }

        val page = nextPageToLoad ?: return
        fetchPage(page = page, append = true)
    }

    /**
     * Stratégie de fetch pour le détail d'une location :
     * 1. Lecture dans le cache local (O(1), sans appel réseau).
     * 2. Si absent du cache (accès direct sans chargement de la liste préalable),
     *    appel distant en fallback et stockage immédiat dans le cache.
     */
    override suspend fun getLocation(id: Int): RMLocation? =
        cache.getById(id)
            ?: api.getLocation(id = id)?.toDomain()?.also { cache.saveAll(listOf(it)) }

    /**
     * Stratégie de fetch pour les pages de la liste :
     * 1. Appel distant pour obtenir les données fraîches.
     * 2. Mapping vers le modèle métier.
     * 3. Stockage dans le cache local (pour les accès détail ultérieurs).
     * 4. Émission via le Flow (append ou remplacement selon le paramètre).
     */
    private suspend fun fetchPage(page: Int?, append: Boolean) {
        val response = api.getLocations(page = page)
        val mapped = response.results.map { it.toDomain() }

        cache.saveAll(mapped)

        locationsState.value =
            if (append) {
                (locationsState.value + mapped).distinctBy(RMLocation::id)
            } else {
                mapped
            }

        nextPageToLoad = parseNextPage(response.info.next)
    }

    private fun parseNextPage(nextUrl: String?): Int? =
        nextUrl
            ?.substringAfter("page=", missingDelimiterValue = "")
            ?.substringBefore("&")
            ?.toIntOrNull()
}
