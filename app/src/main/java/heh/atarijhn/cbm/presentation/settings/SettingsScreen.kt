package heh.atarijhn.cbm.presentation.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import heh.atarijhn.cbm.domain.LyricsSettings
import heh.atarijhn.cbm.presentation.components.AppBottomBar
import heh.atarijhn.cbm.presentation.components.BottomDestination
import heh.atarijhn.cbm.ui.theme.SongbookColors
import heh.atarijhn.cbm.ui.theme.SongbookTypography

private val Grey = SongbookColors.Charcoal.copy(alpha = 0.6f)

// ───────────────────────── Route (stateful) ─────────────────────────

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    onNavigate: (BottomDestination) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val versionName = remember {
        context.appVersionName()
    }

    SettingsScreen(
        state = state,
        versionName = versionName,
        onTextSizeChange = viewModel::onTextSizeChange,
        onResetTextSize = viewModel::onResetTextSize,
        onKeepScreenOnChange = viewModel::onKeepScreenOnChange,
        onShowChordsByDefaultChange = viewModel::onShowChordsByDefaultChange,
        onNavigate = onNavigate,
        onOpenDeveloper = {
            context.openUrl(DEVELOPER_URL)
        },
    )
}

// ───────────────────────── Screen (stateless) ─────────────────────────

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onTextSizeChange: (Float) -> Unit,
    onResetTextSize: () -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onShowChordsByDefaultChange: (Boolean) -> Unit,
    onNavigate: (BottomDestination) -> Unit,
    versionName: String,
    onOpenDeveloper: () -> Unit,
) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar(selected = BottomDestination.Settings, onSelect = onNavigate) },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                // Room for the floating bottom bar so the last row can scroll above it.
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            Text(
                text = "Settings",
                modifier = Modifier.padding(start = 16.dp, end = 30.dp, top = 12.dp, bottom = 18.dp),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = SongbookColors.Charcoal,
            )

            SectionHeader("Reading")
            SwitchRow(
                title = "Keep screen on",
                subtitle = "Stops the screen dimming while you read lyrics",
                checked = state.keepScreenOn,
                onCheckedChange = onKeepScreenOnChange,
            )
            SwitchRow(
                title = "Show chords by default",
                subtitle = "Songs with chords open with them visible",
                checked = state.showChordsByDefault,
                onCheckedChange = onShowChordsByDefaultChange,
            )
            TextSizeSetting(
                textSizeSp = state.textSizeSp,
                onChange = onTextSizeChange,
                onReset = onResetTextSize,
            )

            AboutSection(
                versionName = versionName,
                songCount = state.songCount,
                onOpenDeveloper = onOpenDeveloper,
            )
        }
    }
}

// ───────────────────────── Pieces ─────────────────────────

@Composable
internal fun SectionHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp),
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = SongbookColors.Charcoal,
    )
}

/** The whole row toggles; the switch is only the visual. */
@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(text = title, fontSize = 17.sp, color = SongbookColors.Charcoal)
            Text(text = subtitle, fontSize = 14.sp, color = Grey)
        }
        Spacer(Modifier.width(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SongbookColors.White,
                checkedTrackColor = SongbookColors.PeriwinkleBlue,
                checkedBorderColor = SongbookColors.PeriwinkleBlue,
                uncheckedThumbColor = SongbookColors.PeriwinkleBlue,
                uncheckedTrackColor = SongbookColors.White,
                uncheckedBorderColor = SongbookColors.PeriwinkleBlue,
            ),
        )
    }
}

/** Slider with a live preview. Shares its value with the + and − buttons on the lyrics screen. */
@Composable
private fun TextSizeSetting(
    textSizeSp: Float,
    onChange: (Float) -> Unit,
    onReset: () -> Unit,
) {
    val steps = ((LyricsSettings.MAX_TEXT_SP - LyricsSettings.MIN_TEXT_SP) / LyricsSettings.STEP_SP).toInt() - 1

    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(text = "Text size", fontSize = 17.sp, color = SongbookColors.Charcoal)
                Text(text = "Also set with + and − on a lyrics screen", fontSize = 14.sp, color = Grey)
            }
            if (textSizeSp != LyricsSettings.DEFAULT_TEXT_SP) {
                Text(
                    text = "Reset",
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onReset)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SongbookColors.PeriwinkleBlue,
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "A", fontSize = 14.sp, color = Grey)
            Slider(
                value = textSizeSp,
                onValueChange = onChange,
                valueRange = LyricsSettings.MIN_TEXT_SP..LyricsSettings.MAX_TEXT_SP,
                steps = steps,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                colors = SliderDefaults.colors(
                    thumbColor = SongbookColors.PeriwinkleBlue,
                    activeTrackColor = SongbookColors.PeriwinkleBlue,
                    inactiveTrackColor = SongbookColors.PeriwinkleBlue.copy(alpha = 0.25f),
                    activeTickColor = SongbookColors.White,
                    inactiveTickColor = SongbookColors.PeriwinkleBlue.copy(alpha = 0.5f),
                ),
            )
            Text(text = "A", fontSize = 26.sp, color = Grey)
        }

        Spacer(Modifier.height(8.dp))

        // Live preview, laid out the same way as the lyrics screen.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, SongbookColors.PeriwinkleBlue, RoundedCornerShape(20.dp))
                .padding(16.dp),
        ) {
            val lineHeight = (textSizeSp * 1.2f).sp
            Text(
                text = "Verse 1",
                fontSize = textSizeSp.sp,
                lineHeight = lineHeight,
                fontWeight = FontWeight.Bold,
                color = SongbookColors.Charcoal,
            )
            Text(
                text = "This is how your lyrics will look\nDrag the slider to change the size",
                fontSize = textSizeSp.sp,
                lineHeight = lineHeight,
                color = SongbookColors.Charcoal,
            )
        }
    }
}

// ───────────────────────── Preview ─────────────────────────

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun SettingsScreenPreview() {
    MaterialTheme(typography = SongbookTypography) {
        SettingsScreen(
            state = SettingsUiState(textSizeSp = 20f),
            onTextSizeChange = {},
            onResetTextSize = {},
            onKeepScreenOnChange = {},
            onShowChordsByDefaultChange = {},
            onNavigate = {},
            versionName = "1.0.0",
            onOpenDeveloper = {},
        )
    }
}