# HN Pulse

A native Android app (Kotlin + Jetpack Compose) that reads Hacker News top stories, with instant title search and offline-persisted bookmarks.

[![Android CI](../../actions/workflows/android.yml/badge.svg)](../../actions/workflows/android.yml)

## Features
- Top 30 stories from the public Hacker News API (no key needed)
- Instant multi-word prefix search (own Trie implementation)
- Bookmarks that survive app restarts (DataStore), "Saved" filter
- Detail screen, open article / discussion in browser
- Loading, error + retry, and empty states; light/dark + Material You dynamic colour

## Architecture (MVVM, unidirectional data flow)
```
UI (Compose screens)  --events-->  HomeViewModel  --suspend calls-->  StoryRepository --> Retrofit HnApi
        ^                              |                                   |
        +------ StateFlow<HomeUiState> +                                   +--> LruCache (own implementation)
                                       +--> BookmarkStore (DataStore)
```
- `ui/` Compose screens, theme, ViewModel with a single immutable `HomeUiState`
- `data/` Retrofit + kotlinx.serialization, repository, DataStore bookmarks
- `dsa/` pure-Kotlin `LruCache` (HashMap + doubly linked list, O(1)) and `Trie`/`TitleIndex` (no Android imports, so portable to KMP)
- Manual DI in `AppContainer`; interfaces (`StoryRepository`, `BookmarkStore`) make the ViewModel unit-testable with fakes

## Requirement map
| Requirement | Where |
|---|---|
| Android + Kotlin | whole app |
| Jetpack Compose | `ui/Screens.kt`, Navigation Compose |
| MVVM, lifecycle, state mgmt | `HomeViewModel`, `collectAsStateWithLifecycle`, `StateFlow` |
| REST/JSON + async | `HnApi`, parallel `async/awaitAll` in `HnStoryRepository`, cancellation handled |
| DSA | `dsa/LruCache.kt`, `dsa/Trie.kt` (both used in the real data path) + tests |
| Git | feature-branch commits, CI on every push |
| AI-tool judgement | see `AI_LOG.md` |
| UI detail | states, a11y content descriptions, dark mode, edge-to-edge |

## Build
Android Studio: open the folder, Run.
No laptop? Push to GitHub; the **Android CI** workflow runs tests and uploads `app-debug.apk` as an artifact.

## Known limitations / next steps
- Cached items are never expired (LRU only bounds size); add a TTL
- Only first 30 stories; add paging
- Move `dsa/` + data layer to a KMP shared module and add an iOS SwiftUI front end
