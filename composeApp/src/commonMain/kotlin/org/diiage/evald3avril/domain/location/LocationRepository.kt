package org.diiage.evald3avril.domain.location

import kotlinx.coroutines.flow.Flow
import org.diiage.evald3avril.domain.location.models.RMLocation

interface LocationRepository {
    /**
     * Retrieves a list of locations from the Rick and Morty API.
     *
     * @return A [Flow] emitting a list of [RMLocation] objects.
     */
    suspend fun getLocations(): Flow<List<RMLocation>>

    /**
     * Loads the next page of locations and appends it to the current flow state.
     *
     * If there is no next page, this call is ignored.
     */
    suspend fun loadMore()

    /**
     * Retrieves a specific location by its ID from the Rick and Morty API.
     *
     * @param id The ID of the location to retrieve.
     * @return The [RMLocation] representing the specified location, or null if not found.
     */
    suspend fun getLocation(id: Int): RMLocation?

}