package com.artscope.app.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.artscope.app.ui.components.ArtCard
import com.artscope.app.ui.components.EmptyState
import com.artscope.app.ui.components.ErrorState
import com.artscope.app.ui.components.GallerySkeleton
import com.artscope.app.ui.theme.ArtColors

@Composable
fun GalleryScreen(viewModel: GalleryViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtColors.Ink)
    ) {
        Column(Modifier.fillMaxSize()) {
            Header()
            SearchField(
                query = state.query,
                onQueryChange = viewModel::onQueryChange,
            )
            CategoryRow(
                selected = state.category,
                onSelect = viewModel::onCategorySelected,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (val feed = state.feed) {
                    FeedState.Loading -> GallerySkeleton(Modifier.fillMaxSize())

                    is FeedState.Error -> ErrorState(
                        message = feed.message,
                        onRetry = viewModel::retry,
                    )

                    is FeedState.Success -> {
                        if (feed.items.isEmpty() && feed.endReached) {
                            EmptyState(query = state.query.ifBlank { state.category?.label.orEmpty() })
                        } else {
                            ArtGrid(
                                feed = feed,
                                onLoadMore = viewModel::loadMore,
                                onRetryMore = viewModel::retryLoadMore,
                                onArtworkClick = viewModel::onArtworkClick,
                            )
                        }
                    }
                }
            }
        }
    }

    state.selected?.let { artwork ->
        ArtworkDetailSheet(artwork = artwork, onDismiss = viewModel::onDismissDetail)
    }
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = ArtColors.Ivory)) { append("Art") }
                withStyle(SpanStyle(color = ArtColors.Gold, fontStyle = FontStyle.Italic)) {
                    append("Scope")
                }
            },
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = "Masterpieces from the Art Institute of Chicago",
            style = MaterialTheme.typography.bodyMedium,
            color = ArtColors.Muted,
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text("Search artists, styles, subjects…", color = ArtColors.Muted) },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = null, tint = ArtColors.Muted)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = ArtColors.Muted,
                    )
                }
            }
        },
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = ArtColors.Surface,
            unfocusedContainerColor = ArtColors.Surface,
            focusedTextColor = ArtColors.Ivory,
            unfocusedTextColor = ArtColors.Ivory,
            cursorColor = ArtColors.Gold,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    )
}

@Composable
private fun CategoryRow(
    selected: Category?,
    onSelect: (Category) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(Category.entries) { category ->
            CategoryChip(
                label = category.label,
                selected = category == selected,
                onClick = { onSelect(category) },
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) ArtColors.Gold else ArtColors.Surface)
            .border(1.dp, if (selected) ArtColors.Gold else ArtColors.Outline, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) ArtColors.Ink else ArtColors.Ivory,
        )
    }
}

@Composable
private fun ArtGrid(
    feed: FeedState.Success,
    onLoadMore: () -> Unit,
    onRetryMore: () -> Unit,
    onArtworkClick: (com.artscope.app.domain.model.Artwork) -> Unit,
) {
    val gridState = rememberLazyStaggeredGridState()

    // Infinite scroll: ask for the next page when the user is close to the end.
    val nearEnd by remember {
        derivedStateOf {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && lastVisible >= info.totalItemsCount - 8
        }
    }
    LaunchedEffect(nearEnd, feed.items.size, feed.isLoadingMore) {
        if (nearEnd) onLoadMore()
    }

    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyVerticalStaggeredGrid(
        state = gridState,
        columns = StaggeredGridCells.Adaptive(160.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = 16.dp + navBottom,
        ),
        verticalItemSpacing = 12.dp,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = StaggeredGridItemSpan.FullLine, key = "count") {
            Text(
                text = "${feed.items.size} works on view",
                style = MaterialTheme.typography.labelSmall,
                color = ArtColors.Muted,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        items(items = feed.items, key = { it.id }) { artwork ->
            ArtCard(
                artwork = artwork,
                onClick = { onArtworkClick(artwork) },
            )
        }

        item(span = StaggeredGridItemSpan.FullLine, key = "footer") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    feed.loadMoreFailed -> TextButton(onClick = onRetryMore) {
                        Text("Couldn't load more · Tap to retry", color = ArtColors.Gold)
                    }

                    feed.isLoadingMore -> CircularProgressIndicator(
                        color = ArtColors.Gold,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(24.dp),
                    )

                    feed.endReached -> Text(
                        text = "You've reached the end of the collection",
                        style = MaterialTheme.typography.labelMedium,
                        color = ArtColors.Muted,
                    )
                }
            }
        }
    }
}
