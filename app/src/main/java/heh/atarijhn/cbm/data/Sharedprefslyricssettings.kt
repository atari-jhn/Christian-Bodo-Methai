package heh.atarijhn.cbm.data

import android.content.Context
import heh.atarijhn.cbm.domain.LyricsSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPrefsLyricsSettings(context: Context) : LyricsSettings {

    private val prefs = context.getSharedPreferences("lyrics_settings", Context.MODE_PRIVATE)

    private val _textSizeSp = MutableStateFlow(
        prefs.getFloat(KEY_TEXT_SIZE, LyricsSettings.DEFAULT_TEXT_SP)
            .coerceIn(LyricsSettings.MIN_TEXT_SP, LyricsSettings.MAX_TEXT_SP),
    )
    override val textSizeSp: StateFlow<Float> = _textSizeSp.asStateFlow()

    override fun setTextSize(sp: Float) {
        _textSizeSp.value = sp
        prefs.edit().putFloat(KEY_TEXT_SIZE, sp).apply()
    }

    private val _keepScreenOn = MutableStateFlow(prefs.getBoolean(KEY_KEEP_SCREEN_ON, true))
    override val keepScreenOn: StateFlow<Boolean> = _keepScreenOn.asStateFlow()

    override fun setKeepScreenOn(enabled: Boolean) {
        _keepScreenOn.value = enabled
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
    }

    private val _showChordsByDefault = MutableStateFlow(prefs.getBoolean(KEY_SHOW_CHORDS_DEFAULT, true))
    override val showChordsByDefault: StateFlow<Boolean> = _showChordsByDefault.asStateFlow()

    override fun setShowChordsByDefault(enabled: Boolean) {
        _showChordsByDefault.value = enabled
        prefs.edit().putBoolean(KEY_SHOW_CHORDS_DEFAULT, enabled).apply()
    }

    private companion object {
        const val KEY_TEXT_SIZE = "text_size_sp"
        const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        const val KEY_SHOW_CHORDS_DEFAULT = "show_chords_default"
    }
}


