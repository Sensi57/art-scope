package com.artscope.app.data.repository

import com.artscope.app.data.remote.ArtApi
import com.artscope.app.domain.model.ArtPage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

/** Single source of truth for artworks. The UI/ViewModel never touches Retrofit directly. */
interface ArtRepository {
    /** @param query null/blank = browse the featured collection, otherwise full-text search. */
    suspend fun getArtworks(query: String?, page: Int, limit: Int): Result<ArtPage>
}

class ArtRepositoryImpl(
    private val api: ArtApi,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ArtRepository {

    override suspend fun getArtworks(query: String?, page: Int, limit: Int): Result<ArtPage> =
        withContext(dispatcher) {
            try {
                val response = if (query.isNullOrBlank()) {
                    api.getArtworks(page, limit, ArtApi.FIELDS)
                } else {
                    api.searchArtworks(query.trim(), page, limit, ArtApi.FIELDS)
                }
                val iiif = response.config?.iiifUrl ?: ArtApi.DEFAULT_IIIF_URL
                // The API only allows paging through the first 1000 results.
                val maxPages = (MAX_RESULTS / limit).coerceAtLeast(1)

                Result.success(
                    ArtPage(
                        items = response.data.mapNotNull { it.toDomain(iiif) },
                        page = response.pagination.currentPage,
                        totalPages = minOf(response.pagination.totalPages, maxPages),
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private companion object {
        const val MAX_RESULTS = 1000
    }
}
