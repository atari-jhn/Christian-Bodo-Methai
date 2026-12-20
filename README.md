# Christian Bodo Methai

A digital songbook application for the Bodo Evangelical Lutheran Church (BELC) community, featuring a collection of hymns and songs to make worship music easily accessible. Browse every song, search by title, number or lyrics, keep favorites, and read lyrics at the size that suits you, with no internet connection needed.


<p>
  <img src="docs/screenshots/songs.png" width="240" alt="Songs" />
  <img src="docs/screenshots/lyrics.png" width="240" alt="Lyrics" />
  <img src="docs/screenshots/search.png" width="240" alt="Search" />
</p>

## Features

- **Songs list** with A–Z sections or numeric order (ABC / 123 toggle), plus an alphabet rail you can tap or drag to jump between sections
- **Lyrics reader** with adjustable text size that is remembered across songs, and verses, choruses and pre-choruses shown in the order the book prints them
- **Favorites**: tap the heart on a song, then find it again in the Favorites tab
- **Search** by title, song number or any line of the lyrics, with the matching line shown for lyric matches
- **Recent searches**: the last 50 songs opened from search, one tap away
- **Share lyrics** as plain text through WhatsApp, SMS or any other app
- **Chords**: add chords above the words, show or hide them per song
- Fully offline

The Settings tab is still under construction.

## Tech stack

- Kotlin and Jetpack Compose (Material 3)
- Navigation Compose
- Room (with KSP) for songs, favorites, chords and search history
- Kotlin Coroutines and Flow
- MVVM with a repository layer
- Outfit typeface and Ionicons

## Project structure

```
app/src/main/java/heh/atarijhn/cbm/
├── MainActivity.kt
├── SongbookApp.kt          # database, repository and settings wiring
├── domain/                 # models and the SongRepository interface
├── data/                   # Room database, songs.json importer, repository implementation
│   └── local/
├── navigation/             # NavHost and bottom-tab navigation
├── presentation/
│   ├── components/         # bottom bar, song row
│   ├── songs/              # Songs and Favorites screens
│   ├── lyrics/             # lyrics reader and chord editor
│   ├── search/             # search screen
│   └── placeholder/        # "Under Construction!" screen
└── ui/theme/               # colors, typography, theme
```

## Getting started

1. Clone the repository:
   ```
   git clone https://github.com/atari-jhn/Christian-Bodo-Methai.git
   ```
2. Open the folder in a recent version of Android Studio and let Gradle sync.
3. Make sure `app/src/main/assets/songs.json` exists. See [Song data](#song-data) below.
4. Choose a device or emulator and press **Run**.

## Song data

The hymns live in `app/src/main/assets/songs.json`. The app imports the file into its database the first time it runs, and again whenever the file's contents change. Adding more songs is just a matter of editing the file and rebuilding.

Each entry looks like this (see [`docs/songs.sample.json`](docs/songs.sample.json) for a full example):

| Field | Required | Meaning |
|---|---|---|
| `id` | yes | The song's number in the hymnal. Must be unique. |
| `title` | yes | The song title. |
| `genre` | no | The category the book files the song under. |
| `author` | no | Shown in bold after the last verse when present. |
| `parts` | yes | A list of `{ "type", "text" }`. `type` is `verse1`, `verse2`, … or `chorus` (`prechorus1` etc. also work). Use `\n` for line breaks and a blank line for a break inside a verse. |

Entries with an empty title or no lyrics are skipped, so you can reserve numbers for songs you haven't typed in yet.

## License

The source code is released under the [MIT License](LICENSE).

The hymn lyrics and the hymnal's content belong to their respective authors and publishers and are **not** covered by this license. Third-party assets are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
