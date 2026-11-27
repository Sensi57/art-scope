package com.artscope.app.ui.gallery

import com.artscope.app.domain.model.Artwork

/** Quick-filter chips shown under the search field. */
enum class Category(val label: String, val term: String?) {
    Featured("Featured", null),
    Impressionism("Impressionism", "impressionism"),
    Surrealism("Surrealism", "surrealism"),
    Ukiyoe("Japanese prints", "ukiyo-e woodblock print"),
    Sculpture("Sculpture", "sculpture"),
    Photography("Photography", "photography"),
    Landscapes("Landscapes", "landscape painting"),
    Portraits("Portraits", "portrait painting"),
}

/** Loading / success / error states of the artwork feed. */
sealed interface FeedState {
    data object Loading : FeedState

    data class Success(
        val items: List<Artwork>,
        val isLoadingMore: Boolean = false,
        val loadMoreFailed: Boolean = false,
        val endReached: Boolean = false,
    ) : FeedState

    data class Error(val message: String) : FeedState
}

data class GalleryUiState(
    val query: String = "",
    val category: Category? = Category.Featured,
    val feed: FeedState = FeedState.Loading,
    val selected: Artwork? = null,
)
