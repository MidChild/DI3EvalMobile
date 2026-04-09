package org.diiage.evald3avril.data.local

import org.diiage.evald3avril.domain.location.models.RMLocation

/**
 * Cache in-memory pour les objets [RMLocation].
 *
 * Constitue la source de données locale dans la stratégie cache-first :
 * les données chargées depuis l'API distante y sont stockées pour permettre
 * un accès immédiat lors des consultations ultérieures, sans appel réseau.
 *
 * Le cache est indexé par [RMLocation.id] pour une recherche en O(1).
 */
internal class LocationLocalCache {
    private val cache = mutableMapOf<Int, RMLocation>()

    fun saveAll(locations: List<RMLocation>) {
        locations.forEach { cache[it.id] = it }
    }

    fun getAll(): List<RMLocation> = cache.values.toList()

    fun getById(id: Int): RMLocation? = cache[id]

    fun isEmpty(): Boolean = cache.isEmpty()
}
