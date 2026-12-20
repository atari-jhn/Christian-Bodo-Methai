package heh.atarijhn.cbm.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import heh.atarijhn.cbm.R

/** Bundled in res/font so it works offline. */
val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold),
)

private val Base = Typography()

val SongbookTypography = Typography(
    displayLarge = Base.displayLarge.copy(fontFamily = Outfit),
    displayMedium = Base.displayMedium.copy(fontFamily = Outfit),
    displaySmall = Base.displaySmall.copy(fontFamily = Outfit),
    headlineLarge = Base.headlineLarge.copy(fontFamily = Outfit),
    headlineMedium = Base.headlineMedium.copy(fontFamily = Outfit),
    headlineSmall = Base.headlineSmall.copy(fontFamily = Outfit),
    titleLarge = Base.titleLarge.copy(fontFamily = Outfit),
    titleMedium = Base.titleMedium.copy(fontFamily = Outfit),
    titleSmall = Base.titleSmall.copy(fontFamily = Outfit),
    bodyLarge = Base.bodyLarge.copy(fontFamily = Outfit),
    bodyMedium = Base.bodyMedium.copy(fontFamily = Outfit),
    bodySmall = Base.bodySmall.copy(fontFamily = Outfit),
    labelLarge = Base.labelLarge.copy(fontFamily = Outfit),
    labelMedium = Base.labelMedium.copy(fontFamily = Outfit),
    labelSmall = Base.labelSmall.copy(fontFamily = Outfit),
)