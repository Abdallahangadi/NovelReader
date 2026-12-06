# NovelReader — Stage 1: UI design

Android app (Kotlin + Jetpack Compose, Material 3). Stage 1 covers the library,
chapter list, and reader screens with mock data. No network, storage, or
notifications yet.

## Structure

- `app/src/main/java/com/novelreader/MainActivity.kt` — minimal navigation (library → chapters → reader)
- `ui/theme/` — paper, night, and sepia palettes; typography
- `ui/screens/LibraryScreen.kt` — novels with progress and unread counts
- `ui/screens/ChapterListScreen.kt` — chapters, resume point, read and offline markers
- `ui/screens/ReaderScreen.kt` — tap to toggle controls; font size, line height, serif/sans, theme
- `model/Models.kt` — data models and mock data

## Build

Open the `NovelReader` folder in Android Studio (Ladybug or newer), let Gradle sync, and run on a device or emulator (API 26+).

## Notes and open items

- UI strings are inline Arabic literals. Move them to `res/values/strings.xml` before localisation.
- Reading serif is `FontFamily.Serif` for now. To use Noto Naskh Arabic, add the `.ttf` under `app/src/main/res/font/` and set it in `ui/theme/Type.kt` and `ReaderScreen.kt`.
- Restoring the scroll position inside a chapter is approximate (paragraph-based). It becomes exact in the storage stage.
- This stage has not been compiled in this environment, because no Android SDK is available here. Expect minor fixes on first build.
- Next stages: fetch engine (web chapter extraction), local storage and bookmarks, new-chapter notifications.
