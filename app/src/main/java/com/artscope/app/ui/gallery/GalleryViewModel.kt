package com.artscope.app.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.artscope.app.data.repository.ArtRepository
import com.artscope.app.domain.model.Artwork
import com.artscope.app.domain.model.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GalleryViewModel(
    private val repository: ArtRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(GalleryUiState())
    val state: StateFlow<GalleryUiState> = _state.asStateFlow()

    private var currentPage = 0
    private var loadJob: Job? = null
    private var searchJob: Job? = null

    init {
        reload()
    }

    fun onQueryChange(text: String) {
        _state.update {
            it.copy(query = text, category = if (text.isBlank()) Category.Featured else null)
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS) // wait until the user stops typing
            reload()
        }
    }

    fun onCategorySelected(category: Category) {
        if (_state.value.category == category && _state.value.query.isBlank()) return
        searchJob?.cancel()
        _state.update { it.copy(category = category, query = "") }
        reload()
    }

    /** Retry after a full-screen error. */
    fun retry() = reload()

    fun retryLoadMore() {
        _state.update { s ->
            val feed = s.feed
            if (feed is FeedState.Success) s.copy(feed = feed.copy(loadMoreFailed = false)) else s
        }
        loadMore()
    }

    fun onArtworkClick(artwork: Artwork) = _state.update { it.copy(selected = artwork) }

    fun onDismissDetail() = _state.update { it.copy(selected = null) }

    fun loadMore() {
        val feed = _state.value.feed as? FeedState.Success ?: return
        if (feed.isLoadingMore || feed.endReached || feed.loadMoreFailed) return

        _state.update { it.copy(feed = feed.copy(isLoadingMore = true)) }
        val term = activeTerm()
        loadJob = viewModelScope.launch {
            repository.getArtworks(term, currentPage + 1, PAGE_SIZE)
                .onSuccess { page ->
                    currentPage = page.page
                    _state.update { s ->
                        val f = s.feed
                        if (f is FeedState.Success) {
                            s.copy(
                                feed = f.copy(
                                    items = (f.items + page.items).distinctBy { it.id },
                                    isLoadingMore = false,
                                    endReached = !page.hasMore,
                                )
                            )
                        } else s
                    }
                }
                .onFailure {
                    _state.update { s ->
                        val f = s.feed
                        if (f is FeedState.Success) {
                            s.copy(feed = f.copy(isLoadingMore = false, loadMoreFailed = true))
                        } else s
                    }
                }
        }
    }

    private fun reload() {
        loadJob?.cancel() // drop any in-flight request for the previous query
        _state.update { it.copy(feed = FeedState.Loading) }
        val term = activeTerm()
        loadJob = viewModelScope.launch {
            repository.getArtworks(term, 1, PAGE_SIZE)
                .onSuccess { page ->
                    currentPage = page.page
                    _state.update {
                        it.copy(
                            feed = FeedState.Success(
                                items = page.items.distinctBy { a -> a.id },
                                endReached = !page.hasMore,
                            )
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(feed = FeedState.Error(e.toUserMessage())) }
                }
        }
    }

    private fun activeTerm(): String? {
        val s = _state.value
        return s.query.trim().ifBlank { s.category?.term }
    }

    companion object {
        private const val PAGE_SIZE = 24
        private const val SEARCH_DEBOUNCE_MS = 450L

        fun factory(repository: ArtRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { GalleryViewModel(repository) }
        }
    }
}
