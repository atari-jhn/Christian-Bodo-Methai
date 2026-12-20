package heh.atarijhn.cbm.presentation.lyrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import heh.atarijhn.cbm.domain.LyricsSettings
import heh.atarijhn.cbm.domain.SongDetail
import heh.atarijhn.cbm.domain.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LyricsUiState(
    val isLoading: Boolean = true,
    val song: SongDetail? = null,
    val textSizeSp: Float = LyricsSettings.DEFAULT_TEXT_SP,
    val showChords: Boolean = true,
    val isFavorite: Boolean = false,
    val keepScreenOn: Boolean = true,
) {
    val canZoomIn: Boolean get() = textSizeSp < LyricsSettings.MAX_TEXT_SP
    val canZoomOut: Boolean get() = textSizeSp > LyricsSettings.MIN_TEXT_SP
}

class LyricsViewModel(
    private val songId: Long,
    private val repository: SongRepository,
    private val settings: LyricsSettings,
) : ViewModel() {

    // Starts from the "Show chords by default" setting; the menu toggle then changes it for this song only.
    private val showChords = MutableStateFlow(settings.showChordsByDefault.value)

    val uiState: StateFlow<LyricsUiState> = combine(
        repository.observeSongDetail(songId),
        settings.textSizeSp,
        showChords,
        repository.observeIsFavorite(songId),
        settings.keepScreenOn,
    ) { song, size, chords, favorite, keepOn ->
        LyricsUiState(
            isLoading = false,
            song = song,
            textSizeSp = size,
            showChords = chords,
            isFavorite = favorite,
            keepScreenOn = keepOn,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        // Start from the saved size so the first frame doesn't flash the default.
        LyricsUiState(
            textSizeSp = settings.textSizeSp.value,
            showChords = settings.showChordsByDefault.value,
            keepScreenOn = settings.keepScreenOn.value,
        ),
    )

    fun onZoomIn() = settings.setTextSize(
        (settings.textSizeSp.value + LyricsSettings.STEP_SP).coerceAtMost(LyricsSettings.MAX_TEXT_SP),
    )

    fun onZoomOut() = settings.setTextSize(
        (settings.textSizeSp.value - LyricsSettings.STEP_SP).coerceAtLeast(LyricsSettings.MIN_TEXT_SP),
    )

    fun onToggleChords() = showChords.update { !it }

    fun onToggleFavorite() {
        val liked = uiState.value.isFavorite
        viewModelScope.launch { repository.setFavorite(songId, !liked) }
    }

    fun onSaveChords(texts: Map<Int, String>) {
        viewModelScope.launch { repository.saveChordedText(songId, texts) }
    }

    companion object {
        fun factory(songId: Long, repository: SongRepository, settings: LyricsSettings) = viewModelFactory {
            initializer { LyricsViewModel(songId, repository, settings) }
        }
    }
}