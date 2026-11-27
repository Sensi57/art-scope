package com.artscope.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/** Retrofit description of the public Art Institute of Chicago API (no API key needed). */
interface ArtApi {

    @GET("artworks")
    suspend fun getArtworks(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("fields") fields: String,
    ): ArtworksResponse

    @GET("artworks/search")
    suspend fun searchArtworks(
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("fields") fields: String,
    ): ArtworksResponse

    companion object {
        const val BASE_URL = "https://api.artic.edu/api/v1/"
        const val DEFAULT_IIIF_URL = "https://www.artic.edu/iiif/2"

        const val FIELDS = "id,title,artist_display,date_display,place_of_origin," +
            "medium_display,style_title,department_title,dimensions,credit_line," +
            "description,image_id,thumbnail"
    }
}
