package org.diiage.evald3avril.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import org.diiage.evald3avril.data.remote.responses.LocationResponse
import org.diiage.evald3avril.data.remote.responses.PaginatedResponse

internal class LocationApi(private val client: HttpClient) {

    /**
     * Retrieves a list of locations from the Rick and Morty API.
     *
     * @param page The page number of the locations to retrieve. If null, the first page will be retrieved.
     * @return A [PaginatedResponse] containing the list of [LocationResponse] and pagination information.
     * @throws HttpException if the response status is not [HttpStatusCode.OK] or if the request fails.
     */
    suspend fun getLocations(page: Int?): PaginatedResponse<LocationResponse> =
        client
            .get("location/") {
                if (page != null) {
                    parameter("page", page)
                }
            }
            .accept(HttpStatusCode.OK)
            .body()

    /**
     * Retrieves a specific location by its ID from the Rick and Morty API.
     *
     * @param id The ID of the location to retrieve.
     * @return The [LocationResponse] representing the specified location, or null if not found.
     * @throws HttpException if the response status is not [HttpStatusCode.OK] or if the request fails.xs
     */
    suspend fun getLocation(id: Int): LocationResponse? =
        client
            .get("location/$id")
            .accept(HttpStatusCode.OK)
            .body()
}
