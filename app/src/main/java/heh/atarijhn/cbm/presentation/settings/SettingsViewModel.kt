package heh.atarijhn.cbm.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import heh.atarijhn.cbm.domain.LyricsSettings
import heh.atarijhn.cbm.domain.SongRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SettingsUiState(
    val textSizeSp: Float = LyricsSettings.DEFAULT_TEXT_SP,
    val keepScreenOn: Boolean = true,
    val showChordsByDefault: Boolean = true,
    val songCount: Int = 0,
)

class SettingsViewModel(
    private val settings: LyricsSettings,
    repository: SongRepository,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        settings.textSizeSp,
        settings.keepScreenOn,
        settings.showChordsByDefault,
        repository.observeSongs().map { it.size },
    ) { size, keepOn, chords, count ->
        SettingsUiState(
            textSizeSp = size,
            keepScreenOn = keepOn,
            showChordsByDefault = chords,
            songCount = count,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SettingsUiState(
            textSizeSp = settings.textSizeSp.value,
            keepScreenOn = settings.keepScreenOn.value,
            showChordsByDefault = settings.showChordsByDefault.value,
        ),
    )

    fun onTextSizeChange(sp: Float) {
        settings.setTextSize(sp.coerceIn(LyricsSettings.MIN_TEXT_SP, LyricsSettings.MAX_TEXT_SP))
    }

    fun onResetTextSize() = settings.setTextSize(LyricsSettings.DEFAULT_TEXT_SP)

    fun onKeepScreenOnChange(enabled: Boolean) = settings.setKeepScreenOn(enabled)

    fun onShowChordsByDefaultChange(enabled: Boolean) = settings.setShowChordsByDefault(enabled)

    companion object {
        fun factory(
            settings: LyricsSettings,
            repository: SongRepository,
        ) = viewModelFactory {
            initializer { SettingsViewModel(settings, repository) }
        }
    }
}