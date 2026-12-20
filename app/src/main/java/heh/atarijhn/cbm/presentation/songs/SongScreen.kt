package heh.atarijhn.cbm.presentation.songs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import heh.atarijhn.cbm.domain.FakeSongRepository
import heh.atarijhn.cbm.domain.Song
import heh.atarijhn.cbm.presentation.components.AppBottomBar
import heh.atarijhn.cbm.presentation.components.BottomDestination
import heh.atarijhn.cbm.ui.theme.SongbookColors
import heh.atarijhn.cbm.ui.theme.SongbookTypography
import kotlinx.coroutines.launch
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import heh.atarijhn.cbm.R
import heh.atarijhn.cbm.presentation.components.SongRow

// ───────────────────────── Route (stateful) ─────────────────────────

@Composable
fun SongsRoute(
    viewModel: SongsViewModel,
    onSongClick: (Long) -> Unit,
    onNavigate: (BottomDestination) -> Unit,
    title: String = "Songs",
    selectedTab: BottomDestination = BottomDestination.Songs,
    emptyMessage: String = "No songs yet."
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SongsScreen(
        state = state,
        title = title,
        selectedTab = selectedTab,
        emptyMessage = emptyMessage,
        onSortModeChange = viewModel::onSortModeChange,
        onSongClick = { id ->
            viewModel.onSongSelected(id)
            onSongClick(id)
        },
        onNavigate = onNavigate,
    )
}

// ───────────────────────── Screen (stateless) ─────────────────────────

@Composable
fun SongsScreen(
    state: SongsUiState,
    onSortModeChange: (SortMode) -> Unit,
    onSongClick: (Long) -> Unit,
    onNavigate: (BottomDestination) -> Unit,
    title: String = "Songs",
    selectedTab: BottomDestination = BottomDestination.Songs,
    emptyMessage: String = "No songs yet.",
) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            AppBottomBar(selected = selectedTab, onSelect = onNavigate)
        },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                // The list runs underneath the floating bottom bar, so only the top inset is applied here.
                .padding(top = innerPadding.calculateTopPadding()),
        ) {
            SongsTopBar(title, state.sortMode, onSortModeChange)
            if (!state.isLoading && state.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 32.dp, end = 32.dp, bottom = innerPadding.calculateBottomPadding()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = emptyMessage,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        color = SongbookColors.Charcoal,
                    )
                }
            } else {
                SongsContent(
                    state = state,
                    onSongClick = onSongClick,
                    bottomInset = innerPadding.calculateBottomPadding(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SongsTopBar(title: String, sortMode: SortMode, onSortModeChange: (SortMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 30.dp, top = 12.dp, bottom = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = SongbookColors.Charcoal,
        )
        SortToggle(selected = sortMode, onSelect = onSortModeChange)
    }
}


@Composable
private fun SortToggle(selected: SortMode, onSelect: (SortMode) -> Unit) {
    Row(
        modifier = Modifier
            .size(width = 120.dp, height = 40.dp)
            .clip(CircleShape)
            .background(SongbookColors.PeriwinkleBlue)
            .padding(4.dp)
            .selectableGroup(),
    ) {
        ToggleSegment(
            label = "ABC",
            selected = selected == SortMode.ALPHABETICAL,
            onClick = { onSelect(SortMode.ALPHABETICAL) },
            modifier = Modifier.weight(1f),
        )
        ToggleSegment(
            label = "123",
            selected = selected == SortMode.NUMERIC,
            onClick = { onSelect(SortMode.NUMERIC) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ToggleSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier
                        .background(SongbookColors.White)
                } else {
                    Modifier
                },
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 17.sp,
            color = if (selected) SongbookColors.Charcoal else SongbookColors.White,
        )
    }
}


// ───────────────────────── List + alphabet rail ─────────────────────────

@Composable
private fun SongsContent(
    state: SongsUiState,
    onSongClick: (Long) -> Unit,
    bottomInset: Dp,
    modifier: Modifier = Modifier,
) {
    val listItems = state.items
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showRail = state.sortMode == SortMode.ALPHABETICAL

    // Section the user last jumped to from the rail. The last sections are too short to reach the top
    // of the screen, so the scroll position alone would highlight the wrong letter after a jump.
    var railLetter by remember { mutableStateOf<Char?>(null) }

    // Letter of the section currently at the top of the list.
    val scrollLetter by remember(listItems) {
        derivedStateOf {
            val first = listState.firstVisibleItemIndex.coerceAtMost(listItems.lastIndex)
            (first downTo 0).firstNotNullOfOrNull { (listItems[it] as? SongListItem.Header)?.letter }
        }
    }
    val highlightedLetter = railLetter ?: scrollLetter

    LaunchedEffect(state.sortMode) {
        railLetter = null
        listState.scrollToItem(0)
    }

    // As soon as the user drags the list itself, the scroll position takes over the highlight again.
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) railLetter = null
        }
    }

    // The rail's gesture handler lives across recompositions, so it must read the *latest* list when a
    // letter is tapped. Capturing `listItems` directly would keep the empty list from the first frame
    // (before songs finish loading), and the rail would do nothing until the screen was rebuilt.
    val latestItems by rememberUpdatedState(listItems)

    /** Jumps to the section for a letter. A letter with no songs lands on the next section that has some. */
    val jumpToLetter: (Char) -> Unit = remember(listState, scope) {
        { letter ->
            val items = latestItems
            val headers = items.filterIsInstance<SongListItem.Header>()
            val header = headers.firstOrNull { it.letter >= letter } ?: headers.lastOrNull()
            if (header != null) {
                railLetter = header.letter
                scope.launch { listState.scrollToItem(items.indexOf(header)) }
            }
        }
    }

    Row(modifier = modifier.padding(start = 11.dp, end = 11.dp)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            // Leaves room for the floating bottom bar so the last song can scroll above it.
            contentPadding = PaddingValues(bottom = bottomInset),
        ) {
            items(listItems, key = { it.key }) { item ->
                when (item) {
                    is SongListItem.Header -> SectionHeader(item.letter)
                    is SongListItem.Entry -> SongRow(
                        song = item.song,
                        onClick = { onSongClick(item.song.id) },
                    )
                }
            }
        }

        if (showRail) {
            Spacer(Modifier.width(3.dp))
            AlphabetRail(
                letters = ('A'..'Z').toList(),
                current = highlightedLetter,
                onLetterSelected = jumpToLetter,
                modifier = Modifier
                    .width(30.dp)
                    .fillMaxHeight()
                    .padding(top = 40.dp, bottom = bottomInset + 20.dp),
            )
        }
    }
}

@Composable
private fun SectionHeader(letter: Char) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(45.dp)
            .padding(start = 5.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = letter.toString(),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = SongbookColors.Charcoal,
        )
    }
}


/** Tap a letter, or drag along the rail, to jump between sections. */
@Composable
private fun AlphabetRail(
    letters: List<Char>,
    current: Char?,
    onLetterSelected: (Char) -> Unit,
    modifier: Modifier = Modifier,
) {
    var heightPx by remember { mutableIntStateOf(0) }
    val onSelect by rememberUpdatedState(onLetterSelected)
    val haptics = LocalHapticFeedback.current

    fun letterAt(y: Float): Char? {
        if (heightPx == 0) return null
        val index = (y / heightPx * letters.size).toInt().coerceIn(0, letters.lastIndex)
        return letters[index]
    }

    Column(
        modifier = modifier
            .onSizeChanged { heightPx = it.height }
            .pointerInput(letters) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var lastLetter: Char? = null

                    // Only fires when the finger moves onto a different letter.
                    fun select(y: Float) {
                        val letter = letterAt(y) ?: return
                        if (letter == lastLetter) return
                        lastLetter = letter
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(letter)
                    }

                    select(down.position.y)
                    do {
                        val event = awaitPointerEvent()
                        event.changes.firstOrNull()?.let { change ->
                            select(change.position.y)
                            change.consume()
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
    ) {
        letters.forEach { letter ->
            val isCurrent = letter == current
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter.toString(),
                    fontSize = 16.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrent) SongbookColors.Charcoal else SongbookColors.PeriwinkleBlue,
                )
            }
        }
    }
}

// ───────────────────────── Preview ─────────────────────────

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun SongsScreenPreview() {
    MaterialTheme(typography = SongbookTypography) {
        SongsScreen(
            state = SongsUiState(
                items = FakeSongRepository.sample.toListItems(SortMode.ALPHABETICAL),
                selectedSongId = 1L,
            ),
            onSortModeChange = {},
            onSongClick = {},
            onNavigate = {},
        )
    }
}