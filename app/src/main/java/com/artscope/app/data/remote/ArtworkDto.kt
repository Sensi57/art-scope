package com.artscope.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Root response of `GET /artworks` and `GET /artworks/search`. */
@Serializable
data class ArtworksResponse(
    val pagination: PaginationDto = PaginationDto(),
    val data: List<ArtworkDto> = emptyList(),
    val config: ConfigDto? = null,
)

@Serializable
data class PaginationDto(
    val total: Int = 0,
    @SerialName("total_pages") val totalPages: Int = 0,
    @SerialName("current_page") val currentPage: Int = 1,
)

@Serializable
data class ConfigDto(
    @SerialName("iiif_url") val iiifUrl: String? = null,
)

@Serializable
data class ArtworkDto(
    val id: Int,
    val title: String? = null,
    @SerialName("artist_display") val artistDisplay: String? = null,
    @SerialName("date_display") val dateDisplay: String? = null,
    @SerialName("place_of_origin") val placeOfOrigin: String? = null,
    @SerialName("medium_display") val mediumDisplay: String? = null,
    @SerialName("style_title") val styleTitle: String? = null,
    @SerialName("department_title") val departmentTitle: String? = null,
    val dimensions: String? = null,
    @SerialName("credit_line") val creditLine: String? = null,
    val description: String? = null,
    @SerialName("image_id") val imageId: String? = null,
    val thumbnail: ThumbnailDto? = null,
)

@Serializable
data class ThumbnailDto(
    @SerialName("alt_text") val altText: String? = null,
    val width: Int? = null,
    val height: Int? = null,
)
