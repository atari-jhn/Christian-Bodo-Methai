package heh.atarijhn.cbm.domain

import kotlinx.coroutines.flow.StateFlow

/** Reader settings that should survive between songs and app launches. */
interface LyricsSettings {
    val textSizeSp: StateFlow<Float>
    fun setTextSize(sp: Float)
    /** Stops the screen from dimming while a lyrics screen is open. On by default. */
    val keepScreenOn: StateFlow<Boolean>
    fun setKeepScreenOn(enabled: Boolean)

    /** Whether a song's chords are visible when it opens. On by default. */
    val showChordsByDefault: StateFlow<Boolean>
    fun setShowChordsByDefault(enabled: Boolean)

    companion object {
        const val DEFAULT_TEXT_SP = 16f
        const val MIN_TEXT_SP = 12f
        const val MAX_TEXT_SP = 36f
        const val STEP_SP = 2f
    }
}