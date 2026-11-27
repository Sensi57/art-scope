package com.artscope.app.domain.model

/** UI-friendly model: the rest of the app never sees raw DTOs. */
data class Artwork(
    val id: Int,
    val title: String,
    val artist: String?,
    val artistInfo: String?,
    val date: String?,
    val origin: String?,
    val medium: String?,
    val style: String?,
    val department: String?,
    val dimensions: String?,
    val creditLine: String?,
    val description: String?,
    val altText: String?,
    val thumbUrl: String,
    val fullUrl: String,
    val aspectRatio: Float,
)

data class ArtPage(
    val items: List<Artwork>,
    val page: Int,
    val totalPages: Int,
) {
    val hasMore: Boolean get() = page < totalPages
}
