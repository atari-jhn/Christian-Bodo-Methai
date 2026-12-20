package heh.atarijhn.cbm.presentation.songs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import heh.atarijhn.cbm.domain.Song
import heh.atarijhn.cbm.domain.SongRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

enum class SortMode { ALPHABETICAL, NUMERIC }

sealed interface SongListItem {
    val key: String

    data class Header(val letter: Char) : SongListItem {
        override val key: String get() = "header_$letter"
    }

    data class Entry(val song: Song) : SongListItem {
        override val key: String get() = "song_${song.id}"
    }
}

data class SongsUiState(
    val sortMode: SortMode = SortMode.ALPHABETICAL,
    val items: List<SongListItem> = emptyList(),
    val selectedSongId: Long? = null,
    val isLoading: Boolean = true,
)

class SongsViewModel(
    repository: SongRepository,
    favoritesOnly: Boolean = false,
) : ViewModel() {

    private val sortMode = MutableStateFlow(SortMode.ALPHABETICAL)
    private val selectedSongId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<SongsUiState> = combine(
        repository.observeSongs(),
        sortMode,
        selectedSongId,
    ) { songs, mode, selectedId ->
        val visible = if (favoritesOnly) songs.filter { it.isFavorite } else songs
        SongsUiState(
            isLoading = false,
            sortMode = mode,
            items = visible.toListItems(mode),
            selectedSongId = selectedId,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SongsUiState())

    fun onSortModeChange(mode: SortMode) {
        sortMode.value = mode
    }

    fun onSongSelected(id: Long) {
        selectedSongId.value = id
    }

    companion object {
        fun factory(repository: SongRepository, favoritesOnly: Boolean = false) = viewModelFactory {
            initializer { SongsViewModel(repository, favoritesOnly) }
        }
    }
}

internal fun List<Song>.toListItems(mode: SortMode): List<SongListItem> = when (mode) {
    SortMode.NUMERIC -> sortedBy { it.number }.map { SongListItem.Entry(it) }

    SortMode.ALPHABETICAL -> sortedBy { it.title.lowercase() }
        .groupBy { it.sectionLetter() }
        .flatMap { (letter, songs) ->
            listOf<SongListItem>(SongListItem.Header(letter)) + songs.map { SongListItem.Entry(it) }
        }
}

private fun Song.sectionLetter(): Char =
    title.firstOrNull { it.isLetter() }?.uppercaseChar() ?: '#'