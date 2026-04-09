package org.diiage.evald3avril.domain.location.models

import kotlinx.serialization.Serializable

@Serializable
data class RMLocation(
    val id: Int,
    val name: String,
    val type: String,
    val dimension: String,
    val residents: Int,
    val url: String,
    val created: String
)
