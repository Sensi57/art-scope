# ArtScope

A dark, museum-style gallery app for Android. It browses and searches the public
**[Art Institute of Chicago API](https://api.artic.edu/docs/)** (no API key required) and shows
paintings, prints, sculptures and photographs in a staggered grid.

Built for **Task 4 — Connect the application to a REST API using Retrofit**.

## Features

- Staggered `LazyVerticalStaggeredGrid` of artworks; every card keeps the painting's real aspect ratio
- Full-text search with debounce (450 ms) and quick-filter category chips
- Infinite scroll (pagination) with a "load more" footer and an inline retry
- Artwork detail bottom sheet: large image, artist, description, medium, dimensions, credit line
- Shimmer skeleton while loading, friendly error screen with **Try again**, empty-state for no results
- Custom dark theme: warm black, gold accents, serif headlines

## Requirements checklist

| Requirement | Where |
|---|---|
| Kotlin data classes for the API response | `data/remote/ArtworkDto.kt` (`@Serializable`) + domain model `domain/model/Artwork.kt` |
| Retrofit | `data/remote/ArtApi.kt`, built in `AppContainer.kt` |
| Kotlin coroutines | `suspend` API functions, `withContext(Dispatchers.IO)` in the repository, `viewModelScope.launch` in the ViewModel |
| Loading / success / error states | `FeedState` sealed interface in `ui/gallery/GalleryUiState.kt` |
| LazyColumn / LazyGrid | `LazyVerticalStaggeredGrid` in `ui/gallery/GalleryScreen.kt` |
| Repository + ViewModel (no Retrofit in UI) | `ArtRepository` → `GalleryViewModel` → `GalleryScreen` |

## Architecture

```
GalleryScreen (Compose)  ──observes StateFlow──►  GalleryViewModel
                                                        │  suspend calls
                                                        ▼
                                                  ArtRepository  ──►  ArtApi (Retrofit) ──► api.artic.edu
                                                        │
                                              DTO ──mapper──► domain Artwork
```

- **data/remote** – Retrofit interface and `@Serializable` DTOs
- **data/repository** – repository returning `Result<ArtPage>`, DTO → domain mapping
- **domain/model** – `Artwork`, `ArtPage`, error → user-message mapping
- **ui** – theme, reusable components, gallery screen, ViewModel and UI state

## Tech stack

Kotlin · Jetpack Compose (Material 3) · Retrofit 2 · OkHttp · kotlinx.serialization · Coroutines ·
StateFlow · Coil

## Run

1. Open the project in Android Studio (Ladybug or newer, JDK 17).
2. Let Gradle sync, then run the `app` configuration on an emulator or device (API 26+).
3. An internet connection is required.

## Data

Artwork data and images are provided by the Art Institute of Chicago via its public API.
