package com.artscope.app.data.repository

import androidx.core.text.HtmlCompat
import com.artscope.app.data.remote.ArtworkDto
import com.artscope.app.domain.model.Artwork

/** Maps a network DTO to a domain model. Returns null for works without an image. */
internal fun ArtworkDto.toDomain(iiifUrl: String): Artwork? {
    val image = imageId?.takeIf { it.isNotBlank() } ?: return null

    val artistLines = artistDisplay.orEmpty()
        .lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    val w = thumbnail?.width
    val h = thumbnail?.height
    val ratio = if (w != null && h != null && w > 0 && h > 0) {
        (w.toFloat() / h.toFloat()).coerceIn(0.55f, 1.8f)
    } else {
        1f
    }

    val cleanDescription = description
        ?.let { HtmlCompat.fromHtml(it, HtmlCompat.FROM_HTML_MODE_COMPACT).toString() }
        ?.replace('￼', ' ')
        ?.trim()
        ?.takeIf { it.isNotBlank() }

    return Artwork(
        id = id,
        title = title?.takeIf { it.isNotBlank() } ?: "Untitled",
        artist = artistLines.firstOrNull(),
        artistInfo = artistLines.drop(1).joinToString(" · ").ifBlank { null },
        date = dateDisplay?.takeIf { it.isNotBlank() },
        origin = placeOfOrigin?.takeIf { it.isNotBlank() },
        medium = mediumDisplay?.takeIf { it.isNotBlank() },
        style = styleTitle?.takeIf { it.isNotBlank() },
        department = departmentTitle?.takeIf { it.isNotBlank() },
        dimensions = dimensions?.takeIf { it.isNotBlank() },
        creditLine = creditLine?.takeIf { it.isNotBlank() },
        description = cleanDescription,
        altText = thumbnail?.altText?.takeIf { it.isNotBlank() },
        thumbUrl = "$iiifUrl/$image/full/600,/0/default.jpg",
        fullUrl = "$iiifUrl/$image/full/843,/0/default.jpg",
        aspectRatio = ratio,
    )
}
