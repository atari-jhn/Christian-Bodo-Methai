package heh.atarijhn.cbm.presentation.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import heh.atarijhn.cbm.domain.SearchResult
import heh.atarijhn.cbm.domain.Song
import heh.atarijhn.cbm.domain.SongRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SearchViewModel(private val repository: SongRepository) : ViewModel() {

    // Compose state, so the text field updates instantly with no round trip through a flow.
    var query by mutableStateOf("")
        private set

    /** Results for the current query. Waits briefly after each keystroke so Room isn't hit for every letter. */
    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val results: StateFlow<List<SearchResult>> = snapshotFlow { query }
        .debounce(150)
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { repository.search(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Songs the user opened from search, newest first. */
    val history: StateFlow<List<Song>> = repository.observeSearchHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onQueryChange(value: String) {
        android.util.Log.d("SearchDebug", "1 query changed: '$value'")
        query = value
    }

    /** Call when a search result or a history entry is opened. */
    fun onSongOpened(songId: Long) {
        viewModelScope.launch { repository.addToSearchHistory(songId) }
    }

    fun onClearHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    companion object {
        fun factory(repository: SongRepository) = viewModelFactory {
            initializer { SearchViewModel(repository) }
        }
    }
}