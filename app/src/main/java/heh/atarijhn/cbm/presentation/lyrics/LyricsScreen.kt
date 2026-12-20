package heh.atarijhn.cbm.presentation.lyrics

import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import heh.atarijhn.cbm.R
import heh.atarijhn.cbm.domain.ChordPro
import heh.atarijhn.cbm.domain.SongDetail
import heh.atarijhn.cbm.domain.SongPart
import heh.atarijhn.cbm.domain.toShareText
import heh.atarijhn.cbm.ui.theme.SongbookColors
import heh.atarijhn.cbm.ui.theme.SongbookTypography

private const val LINE_HEIGHT_FACTOR = 1.2f
private const val CHORD_SIZE_FACTOR = 0.75f

// Dimensions from the Figma frame (1dp = 3px in the export).
private val ButtonSize = 60.dp // height of every white button inside the bottom bar

// ───────────────────────── Route (stateful) ─────────────────────────

@Composable
fun LyricsRoute(viewModel: LyricsViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LyricsScreen(
        state = state,
        onBack = onBack,
        onZoomIn = viewModel::onZoomIn,
        onZoomOut = viewModel::onZoomOut,
        onToggleChords = viewModel::onToggleChords,
        onToggleFavorite = viewModel::onToggleFavorite,
        onSaveChords = viewModel::onSaveChords,
    )
}

// ───────────────────────── Screen (stateless) ─────────────────────────

@Composable
fun LyricsScreen(
    state: LyricsUiState,
    onBack: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onToggleChords: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSaveChords: (Map<Int, String>) -> Unit,
) {
    val context = LocalContext.current
    var showEditor by rememberSaveable { mutableStateOf(false) }
    val song = state.song
    KeepScreenOn(state.keepScreenOn)

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            LyricsBottomBar(
                canZoomIn = state.canZoomIn,
                canZoomOut = state.canZoomOut,
                menuEnabled = song != null,
                hasChords = song?.hasChords == true,
                showChords = state.showChords,
                isFavorite = state.isFavorite,
                onToggleFavorite = onToggleFavorite,
                onZoomIn = onZoomIn,
                onZoomOut = onZoomOut,
                onShare = { song?.let { shareLyrics(context, it) } },
                onEditChords = { showEditor = true },
                onToggleChords = onToggleChords,
            )
        },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LyricsTopBar(
                title = song?.let { "${it.number}. ${it.title}" }.orEmpty(),
                onBack = onBack,
            )
            if (song != null) {
                LyricsBody(
                    song = song,
                    textSizeSp = state.textSizeSp,
                    showChords = state.showChords,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (!state.isLoading) Text("Song not found", color = SongbookColors.Charcoal)
                }
            }
        }
    }

    if (showEditor && song != null) {
        ChordEditorDialog(
            parts = song.parts,
            onSave = { texts ->
                onSaveChords(texts)
                showEditor = false
            },
            onDismiss = { showEditor = false },
        )
    }
}

/** Keeps the display awake while this screen is showing, then lets it sleep normally again. */
@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

private fun shareLyrics(context: Context, song: SongDetail) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${song.number}. ${song.title}")
        putExtra(Intent.EXTRA_TEXT, song.toShareText())
    }
    context.startActivity(Intent.createChooser(intent, null))
}

// ───────────────────────── Top bar ─────────────────────────

@Composable
private fun LyricsTopBar(title: String, onBack: () -> Unit) {
    // Some Bodo titles run past 100 characters, so longer ones step down in size and wrap.
    val titleSize = when {
        title.length <= 40 -> 30.sp
        title.length <= 80 -> 24.sp
        else -> 20.sp
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 15.dp, end = 16.dp, top = 12.dp, bottom = 18.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(37.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp, bottomStart = 18.dp, topEnd = 4.dp, bottomEnd = 4.dp,
                    ),
                )
                .background(SongbookColors.PeriwinkleBlue)
                .clickable(role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ion_chevron_back_outline),
                contentDescription = "Back",
                tint = SongbookColors.White,
                modifier = Modifier.size(26.dp),
            )
        }
        Text(
            text = title,
            fontSize = titleSize,
            lineHeight = titleSize * 1.2f,
            fontWeight = FontWeight.Bold,
            color = SongbookColors.Charcoal,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ───────────────────────── Lyrics ─────────────────────────

@Composable
private fun LyricsBody(
    song: SongDetail,
    textSizeSp: Float,
    showChords: Boolean,
    modifier: Modifier = Modifier,
) {
    val lineHeight = (textSizeSp * LINE_HEIGHT_FACTOR).sp
    val lineGap = with(LocalDensity.current) { lineHeight.toDp() }

    val lyricStyle = TextStyle(fontSize = textSizeSp.sp, lineHeight = lineHeight, color = SongbookColors.Charcoal)
    val chordStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = (textSizeSp * CHORD_SIZE_FACTOR).sp,
        color = SongbookColors.PeriwinkleBlue,
    )

    LazyColumn(
        // The gap above the bottom bar clips the scrolling text, like the mockup.
        modifier = modifier.padding(start = 16.dp, end = 16.dp, bottom = 11.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
        // One blank line between sections.
        verticalArrangement = Arrangement.spacedBy(lineGap),
    ) {
        items(song.parts, key = { it.position }) { part ->
            PartBlock(part, showChords, lyricStyle, chordStyle, lineGap)
        }
        // The author's name, in bold, after the last section (nothing for songs without an author).
        val author = song.author
        if (!author.isNullOrBlank()) {
            item {
                Text(text = author, style = lyricStyle.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun PartBlock(
    part: SongPart,
    showChords: Boolean,
    lyricStyle: TextStyle,
    chordStyle: TextStyle,
    lineGap: androidx.compose.ui.unit.Dp,
) {
    Column {
        Text(text = part.label, style = lyricStyle.copy(fontWeight = FontWeight.Bold))

        if (showChords && part.hasChords) {
            part.text.lines().forEach { line ->
                if (line.isBlank()) {
                    Spacer(Modifier.height(lineGap))
                } else {
                    ChordLine(line, lyricStyle, chordStyle)
                }
            }
        } else {
            // Blank lines inside the text become the gap between stanzas.
            Text(text = ChordPro.strip(part.text), style = lyricStyle)
        }
    }
}

/** Draws each chord above the first letter of the lyric chunk that follows it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChordLine(line: String, lyricStyle: TextStyle, chordStyle: TextStyle) {
    FlowRow(Modifier.fillMaxWidth()) {
        ChordPro.parseLine(line).forEach { segment ->
            Column {
                Text(
                    text = segment.chord ?: " ",
                    style = chordStyle,
                    modifier = Modifier.padding(end = 4.dp),
                )
                Text(text = segment.lyric, style = lyricStyle)
            }
        }
    }
}

// ───────────────────────── Bottom bar ─────────────────────────

@Composable
private fun LyricsBottomBar(
    canZoomIn: Boolean,
    canZoomOut: Boolean,
    menuEnabled: Boolean,
    hasChords: Boolean,
    showChords: Boolean,
    isFavorite: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onShare: () -> Unit,
    onEditChords: () -> Unit,
    onToggleChords: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }

    // One periwinkle pill, centred at the bottom, holding three white buttons.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(color = SongbookColors.PeriwinkleBlue, shape = CircleShape) {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextSizeControl(canZoomIn, canZoomOut, onZoomIn, onZoomOut)

                CircleButton(
                    icon = if (isFavorite) R.drawable.ion_heart else R.drawable.ion_heart_outline,
                    description = if (isFavorite) "Remove from favorites" else "Add to favorites",
                    tint = if (isFavorite) SongbookColors.Pink else SongbookColors.Charcoal,
                    enabled = menuEnabled,
                    onClick = onToggleFavorite,
                )

                Box {
                    CircleButton(R.drawable.ion_menu_outline, "Menu", SongbookColors.Charcoal, menuEnabled) {
                        menuOpen = true
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        containerColor = SongbookColors.PeriwinkleBlue,
                        shape = RoundedCornerShape(24.dp),
                    ) {
                        MenuButtonItem("Share lyrics", R.drawable.ion_share_social_outline) {
                            menuOpen = false
                            onShare()
                        }
                        MenuButtonItem(
                            if (hasChords) "Edit chords" else "Add chords",
                            R.drawable.ion_musical_note_outline,
                        ) {
                            menuOpen = false
                            onEditChords()
                        }
                        if (hasChords) {
                            MenuButtonItem(
                                text = if (showChords) "Hide chords" else "Show chords",
                                icon = if (showChords) R.drawable.ion_eye_off_outline else R.drawable.ion_eye_outline,
                            ) {
                                menuOpen = false
                                onToggleChords()
                            }
                        }
                    }
                }
            }
        }
    }
}

/** One white pill: "+"  Text Size  "−". */
@Composable
private fun TextSizeControl(
    canZoomIn: Boolean,
    canZoomOut: Boolean,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
) {
    Row(
        modifier = Modifier
            .size(width = 153.dp, height = ButtonSize)
            .clip(CircleShape)
            .background(SongbookColors.White),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ZoomButton(R.drawable.ion_add_outline, "Increase text size", canZoomIn, onZoomIn)
        Text(
            text = "Text\nSize",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontSize = 15.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = SongbookColors.Charcoal,
        )
        ZoomButton(R.drawable.ion_remove_outline, "Decrease text size", canZoomOut, onZoomOut)
    }
}

@Composable
private fun ZoomButton(@DrawableRes icon: Int, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            tint = SongbookColors.Charcoal.copy(alpha = if (enabled) 1f else 0.3f),
            modifier = Modifier.size(28.dp),
        )
    }
}

/** White circle (heart and menu buttons). */
@Composable
private fun CircleButton(
    @DrawableRes icon: Int,
    description: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(ButtonSize)
            .clip(CircleShape)
            .background(SongbookColors.White)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun MenuButtonItem(text: String, @DrawableRes icon: Int, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(text, fontWeight = FontWeight.Medium) },
        leadingIcon = { Icon(painterResource(icon), contentDescription = null) },
        onClick = onClick,
        colors = MenuDefaults.itemColors(textColor = SongbookColors.Charcoal, leadingIconColor = SongbookColors.Charcoal),
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 3.dp)
            .clip(CircleShape)
            .background(SongbookColors.White),
    )
}

// ───────────────────────── Preview ─────────────────────────

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun LyricsScreenPreview() {
    val song = SongDetail(
        id = 101, number = 1, title = "Example Lyrics", author = null, genre = null,
        parts = listOf(
            SongPart(
                0, "Verse 1",
                "First line of the verse\nSecond line of the verse\n\nFirst line of the next stanza\nSecond line of next stanza",
                "",
            ),
            SongPart(
                1, "Chorus",
                "First line of the chorus\nSecond line of the chorus",
                "",
            ),
            SongPart(2, "Verse 2", "Another line here\nAnd another line", ""),
        ),
    )
    MaterialTheme(typography = SongbookTypography) {
        LyricsScreen(
            state = LyricsUiState(isLoading = false, song = song),
            onBack = {}, onZoomIn = {}, onZoomOut = {}, onToggleChords = {}, onToggleFavorite = {}, onSaveChords = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MenuButtonItemPreview() {
    MaterialTheme(typography = SongbookTypography) {
        // Mimics the popup: a rounded periwinkle surface holding the items.
        Surface(
            color = SongbookColors.PeriwinkleBlue,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            Column(Modifier.width(220.dp).padding(vertical = 8.dp)) {
                MenuButtonItem("Share lyrics", R.drawable.ion_share_social_outline) {}
                MenuButtonItem("Add chords", R.drawable.ion_musical_note_outline) {}
                MenuButtonItem("Hide chords", R.drawable.ion_eye_off_outline) {}
            }
        }
    }
}